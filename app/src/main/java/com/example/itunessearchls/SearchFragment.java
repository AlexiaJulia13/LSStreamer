package com.example.itunessearchls;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.itunessearchls.Model.APIManager;
import com.example.itunessearchls.Model.Album;
import com.example.itunessearchls.Model.FavSongsManager;
import com.example.itunessearchls.Model.ITunesResponseParser;
import com.example.itunessearchls.Model.Song;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment implements APIManager.OnSongResponseListener, APIManager.OnAlbumResponseListener {
    private static final String TAG = "SearchFragment";

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;
    private EditText searchBar;
    private RecyclerView rvSongCatalog;
    private RecyclerView rvAlbumCatalog;
    private AlbumAdapter albumAdapter;
    private SongAdapter songAdapter;
    private ArrayList<Song> songs;
    private ArrayList<Album> albums;
    private int offsetSongs = 0;
    private int offsetAlbums = 0;
    private final int limit = 15;
    private boolean isLoadingSongs = false;
    private boolean isLoadingAlbums = false;
    private int searchGeneration = 0;

    private boolean isTopChartsLoaded = false;

    private APIManager apiManager;

    private FavSongsManager favSongsManager;

    private TextView tvseeAllAlbums;
    private TextView tvseeAllSongs;
    private String lastSearchQuery = "";

    private LinearLayout APIResults;

    private LinearLayout noAPIResponse;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        songs = new ArrayList<>();
        albums = new ArrayList<>();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        if (getContext() != null) {
            favSongsManager = new FavSongsManager(getContext());
            apiManager = new APIManager(getContext());
            if (!isTopChartsLoaded) {
                requestSongs("top charts", 0, false);
                requestAlbums("top charts", 0, false);
                isTopChartsLoaded = true;
            }
        }

        View view = inflater.inflate(R.layout.fragment_search, container, false);
        rvSongCatalog = view.findViewById(R.id.catalog_recycler_view);
        rvAlbumCatalog = view.findViewById(R.id.catalog_album_recylcer_view);
        tvseeAllAlbums = view.findViewById(R.id.tvSeeAllAlbums);
        tvseeAllSongs = view.findViewById(R.id.tvSeeAllSongs);

        APIResults = view.findViewById(R.id.APIResults);
        noAPIResponse = view.findViewById(R.id.NoAPIResults);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        rvSongCatalog.setLayoutManager(layoutManager);
        LinearLayoutManager layoutManager2 = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        rvAlbumCatalog.setLayoutManager(layoutManager2);

        rvSongCatalog.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();

                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                if (!isLoadingSongs && (visibleItemCount + firstVisibleItemPosition) >= totalItemCount && firstVisibleItemPosition >= 0) {
                    loadMoreSongs();
                }
            }
        });

        rvAlbumCatalog.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();

                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                if (!isLoadingAlbums && (visibleItemCount + firstVisibleItemPosition) >= totalItemCount && firstVisibleItemPosition >= 0) {
                    loadMoreAlbums();
                }
            }
        });

        searchBar = view.findViewById(R.id.searchBar);
        searchBar.setText(lastSearchQuery);
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                String inputText = editable.toString();

                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                if (!inputText.equals(lastSearchQuery)) {
                    lastSearchQuery = inputText;
                    searchGeneration++;
                    songs.clear();
                    albums.clear();
                    offsetSongs = 0;
                    offsetAlbums = 0;
                    isLoadingSongs = false;
                    isLoadingAlbums = false;
                }
                if (songAdapter != null) {
                    songAdapter.updateData(songs);
                    songAdapter.notifyDataSetChanged();
                }

                if (albumAdapter != null) {
                    albumAdapter.updateData(albums);
                    albumAdapter.notifyDataSetChanged();
                }

                searchRunnable = () -> {
                    if (!inputText.isEmpty()) {
                        requestSongs(inputText, offsetSongs, false);
                        requestAlbums(inputText, offsetAlbums, false);
                    } else {
                        requestSongs("top charts", offsetSongs, false);
                        requestAlbums("top charts", offsetAlbums, false);
                    }
                };
                searchHandler.postDelayed(searchRunnable, 300);
            }
        });

        tvseeAllSongs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ListSongsVertical fragment = ListSongsVertical.newInstance(songs, lastSearchQuery);
                FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.replace(R.id.fragment_container, fragment);
                fragmentTransaction.addToBackStack(null);
                fragmentTransaction.commit();
            }
        });

        tvseeAllAlbums.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ListAlbumsVertical fragment = ListAlbumsVertical.newInstance(albums, lastSearchQuery);
                FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.replace(R.id.fragment_container, fragment);
                fragmentTransaction.addToBackStack(null);
                fragmentTransaction.commit();
            }
        });

        updateUI();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (apiManager == null && getContext() != null) {
            apiManager = new APIManager(getContext());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (searchRunnable != null) {
            searchHandler.removeCallbacks(searchRunnable);
        }
        if (favSongsManager != null) {
            favSongsManager.close();
        }
    }

    @Override
    public void onResponseAlbum(JSONObject response, boolean isPagination) {
        try {
            ArrayList<Album> newAlbums = ITunesResponseParser.parseAlbums(
                    response, isPagination ? albums : null);
            if (!isPagination) {
                albums.clear();
                updateAlbumList(newAlbums);
            } else {
                updateAlbumList(newAlbums);
                setLoading(false);
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing album response", e);
        }
    }

    @Override
    public void onResponseSong(JSONObject response, boolean isPagination) {
        try {
            ArrayList<Song> newSongs = ITunesResponseParser.parseSongs(
                    response, isPagination ? songs : null, false);
            if (!isPagination) {
                songs.clear();
                updateSongList(newSongs);
            } else {
                updateSongList(newSongs);
                setLoading(false);
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing song response", e);
        }
    }

    private void showNoAPIResponse() {
        noAPIResponse.setVisibility(View.VISIBLE);
        APIResults.setVisibility(View.GONE);
    }

    private void showAPIResponse() {
        noAPIResponse.setVisibility(View.GONE);
        APIResults.setVisibility(View.VISIBLE);
    }

    private void loadMoreSongs() {
        isLoadingSongs = true;
        offsetSongs += limit;
        String term = searchBar.getText().toString();
        if (term.isEmpty()) term = "top charts";
        requestSongs(term, offsetSongs, true);
    }

    private void loadMoreAlbums() {
        isLoadingAlbums = true;
        offsetAlbums += limit;
        String term = searchBar.getText().toString();
        if (term.isEmpty()) term = "top charts";
        requestAlbums(term, offsetAlbums, true);
    }

    private void requestSongs(String term, int offset, boolean isPagination) {
        int generation = searchGeneration;
        apiManager.makeSongRequest(term, limit, offset, isPagination, (response, pagination) -> {
            if (generation == searchGeneration) {
                onResponseSong(response, pagination);
            }
        });
    }

    private void requestAlbums(String term, int offset, boolean isPagination) {
        int generation = searchGeneration;
        apiManager.makeAlbumRequest(term, limit, offset, isPagination, (response, pagination) -> {
            if (generation == searchGeneration) {
                onResponseAlbum(response, pagination);
            }
        });
    }

    private void updateUI() {
        if (songs != null) {
            if (songAdapter == null) {
                songAdapter = new SongAdapter(songs, getActivity());
                rvSongCatalog.setAdapter(songAdapter);
            } else {
                songAdapter.updateData(songs);
                rvSongCatalog.setAdapter(songAdapter);
            }
        }
        if (albums != null) {
            if (albumAdapter == null) {
                albumAdapter = new AlbumAdapter(albums, getActivity());
                rvAlbumCatalog.setAdapter(albumAdapter);
            } else {
                albumAdapter.updateData(albums);
                rvAlbumCatalog.setAdapter(albumAdapter);
            }
        }
        updateResponseVisibility();
    }

    public void updateSongList(ArrayList<Song> listSongs) {
        if (listSongs != null && !listSongs.isEmpty()) {
            this.songs.addAll(listSongs);
            songAdapter.updateData(this.songs);
            songAdapter.notifyDataSetChanged();
        }
        updateResponseVisibility();
    }

    public void updateAlbumList(ArrayList<Album> listAlbums) {
        if (listAlbums != null && !listAlbums.isEmpty()) {
            this.albums.addAll(listAlbums);
            albumAdapter.updateData(this.albums);
            albumAdapter.notifyDataSetChanged();
        }
        updateResponseVisibility();
    }

    private void updateResponseVisibility() {
        if ((songs != null && !songs.isEmpty()) || (albums != null && !albums.isEmpty())) {
            showAPIResponse();
        } else {
            showNoAPIResponse();
        }
    }

    public void setLoading(boolean loading) {
        isLoadingSongs = loading;
        isLoadingAlbums = loading;
    }

    public class SongHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private Song song;
        private TextView tvName;
        private TextView tvArtist;
        private ImageView ivPicture;
        private Activity activity;
        private ImageView ivFavorit;

        public SongHolder(LayoutInflater inflater, ViewGroup parent, Activity activity) {
            super(inflater.inflate(R.layout.list_item_song, parent, false));
            tvName = itemView.findViewById(R.id.tvNameSong);
            tvArtist = itemView.findViewById(R.id.tvArtistSong);
            ivPicture = itemView.findViewById(R.id.ivPicture);
            ivFavorit = itemView.findViewById(R.id.ivFavorit);
            itemView.setOnClickListener(this);
            this.activity = activity;
        }

        public void bind(Song song) {
            this.song = song;
            tvName.setText(song.getTrackName());
            tvArtist.setText(song.getArtistName());
            if (favSongsManager.isSongAFavourite(song.getTrackId())) {
                ivFavorit.setImageResource(R.drawable.estrella_amarilla);
            } else {
                ivFavorit.setImageResource(R.drawable.estrella_transparente);
            }
            ivFavorit.setClipToOutline(true);
            Picasso.get().load(song.getArtworkUrl60()).into(ivPicture);
        }

        @Override
        public void onClick(View v) {
            SongDetailFragment fragment = SongDetailFragment.newInstance(song, songs);

            FragmentTransaction transaction = ((AppCompatActivity) activity).getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, fragment);
            transaction.addToBackStack(null);
            transaction.commit();
        }
    }

    public class SongAdapter extends RecyclerView.Adapter<SongHolder>{

        private List<Song> songList;
        private Activity activity;

        public SongAdapter(List<Song> songList, Activity activity) {
            this.songList = songList;
            this.activity = activity;
        }

        public void updateData(List<Song> newSongList) {
            this.songList = new ArrayList<>(newSongList);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public SongHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater layoutInflater = LayoutInflater.from(activity);
            return new SongHolder(layoutInflater, parent, activity);
        }

        @Override
        public void onBindViewHolder(@NonNull SongHolder holder, int position) {
            Song song = songList.get(position);
            setAnimation(holder.itemView);
            holder.bind(song);
        }

        private void setAnimation(View view) {
            Animation animation = AnimationUtils.loadAnimation(activity, R.anim.slide_in_right);
            view.startAnimation(animation);
        }

        @Override
        public int getItemCount() {
            return songList.size();
        }
    }

    public class AlbumHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private Album album;
        private TextView tvName;
        private TextView tvArtist;
        private TextView tvPrice;
        private ImageView ivPicture;
        private Activity activity;
        public AlbumHolder(LayoutInflater inflater, ViewGroup parent, Activity activity) {
            super(inflater.inflate(R.layout.list_item_album, parent, false));
            tvName = itemView.findViewById(R.id.tvNameAlbum);
            tvArtist = itemView.findViewById(R.id.tvArtistAlbum);
            tvPrice = itemView.findViewById(R.id.tvPriceAlbum);
            ivPicture = itemView.findViewById(R.id.ivPictureAlbum);
            itemView.setOnClickListener(this);
            this.activity = activity;
        }

        public void bind(Album album) {
            this.album = album;
            tvName.setText(album.getCollectionName());
            tvArtist.setText(album.getArtistName());
            Double price = album.getCollectionPrice();
            if (price == null || price < 0 || Double.isNaN(price)) {
                tvPrice.setText(R.string.price_album);
            } else {
                tvPrice.setText(price + getString(R.string.dolar));
            }
            Picasso.get().load(album.getArtworkUrl60()).into(ivPicture);
        }

        @Override
        public void onClick(View v) {
            AlbumDetailFragment fragment = AlbumDetailFragment.newInstance(album.getCollectionId(), album.getCollectionName());
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.replace(R.id.fragment_container, fragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commit();
        }
    }

    public class AlbumAdapter extends RecyclerView.Adapter<AlbumHolder>{

        private List<Album> albumList;
        private Activity activity;

        public AlbumAdapter(List<Album> albumList, Activity activity) {
            this.albumList = albumList;
            this.activity = activity;
        }

        public void updateData(List<Album> newAlbumList) {
            this.albumList = newAlbumList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public AlbumHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater layoutInflater = LayoutInflater.from(activity);
            return new AlbumHolder(layoutInflater, parent, activity);
        }

        @Override
        public void onBindViewHolder(@NonNull AlbumHolder holder, int position) {
            Album album = albumList.get(position);
            holder.bind(album);
        }

        @Override
        public int getItemCount() {
            return albumList.size();
        }
    }

}