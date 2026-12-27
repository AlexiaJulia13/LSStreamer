package com.example.itunessearchls;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.itunessearchls.Model.APIManager;
import com.example.itunessearchls.Model.FavSongsManager;
import com.example.itunessearchls.Model.ITunesResponseParser;
import com.example.itunessearchls.Model.Song;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ListSongsVertical extends Fragment implements APIManager.OnSongResponseListener {
    private static final String TAG = "ListSongsVertical";
    private RecyclerView rvSongCatalog;
    private SongAdapter songAdapter;
    private ArrayList<Song> songs;
    private int offsetSongs = 0;
    private final int limit = 14;
    private boolean isLoadingSongs = false;
    private String searchQuery = "";
    private ImageView ivBackVerticalSongs;
    private FavSongsManager favSongsManager;

    private APIManager apiManager;

    private static final String ARG_SEARCH_TERM = "search_term";
    private static final String ARG_SONG_LIST = "song_list";

    public static ListSongsVertical newInstance(ArrayList<Song> songList, String searchQuery) {
        ListSongsVertical fragment = new ListSongsVertical();
        Bundle args = new Bundle();
        args.putSerializable(ARG_SEARCH_TERM, searchQuery);
        args.putSerializable(ARG_SONG_LIST, songList);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        songs = new ArrayList<>();
        if (apiManager == null && getContext() != null) {
            apiManager = new APIManager(getContext());
        }

        if (getArguments() != null) {
            ArrayList<Song> passedSongs = (ArrayList<Song>) getArguments().getSerializable(ARG_SONG_LIST);
            searchQuery = (String) getArguments().getSerializable(ARG_SEARCH_TERM);
            if (searchQuery == null) {
                searchQuery = "";
            }
            if (passedSongs != null) {
                songs.addAll(passedSongs);
            } else if (apiManager != null) {
                String query = searchQuery.isEmpty() ? "top charts" : searchQuery;
                apiManager.makeSongRequest(query, limit, offsetSongs, false, this);
            }
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_song_catalog_vertical, container, false);
        if (getContext() != null) {
            favSongsManager = new FavSongsManager(getContext());
        }
        rvSongCatalog = view.findViewById(R.id.catalog_song_recylcer_view_vertical);
        rvSongCatalog.setLayoutManager(new LinearLayoutManager(getActivity()));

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

        ivBackVerticalSongs = view.findViewById(R.id.ivBackVerticalSongs);
        ivBackVerticalSongs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requireActivity().onBackPressed();
            }
        });

        updateUI();
        return view;
    }

    private void loadMoreSongs() {
        isLoadingSongs = true;
        offsetSongs += limit;
        if (searchQuery.isEmpty()) searchQuery = "top charts";
        apiManager.makeSongRequest(searchQuery, limit, offsetSongs, true, this);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (favSongsManager != null) {
            favSongsManager.close();
        }
    }

    private void updateUI() {
        if (songs != null) {
            if (songAdapter == null) {
                songAdapter = new SongAdapter(songs, getActivity());
                rvSongCatalog.setAdapter(songAdapter);
            } else {
                rvSongCatalog.setAdapter(songAdapter);
                songAdapter.updateData(songs);
            }
        }
    }



    public void updateSongList(List<Song> listSongs) {
        if (listSongs != null && !listSongs.isEmpty()) {
            this.songs.addAll(listSongs);
            songAdapter.updateData(this.songs);
            songAdapter.notifyDataSetChanged();
        }
    }


    public void setLoading(boolean loading) {
        isLoadingSongs = loading;
    }

    @Override
    public void onResponseSong(JSONObject response, boolean isPagination) {
        try {
            ArrayList<Song> newSongs = ITunesResponseParser.parseSongs(response, songs, false);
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

    public class SongHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private Song song;
        private TextView tvName;
        private TextView tvArtist;
        private ImageView ivPicture;
        private ImageView ivFavorit;
        private Activity activity;
        public SongHolder(LayoutInflater inflater, ViewGroup parent, Activity activity) {
            super(inflater.inflate(R.layout.list_item_song_vertical, parent, false));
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
            Picasso.get().load(song.getArtworkUrl60()).into(ivPicture);
        }

        @Override
        public void onClick(View v) {
            SongDetailFragment fragment = SongDetailFragment.newInstance(song, songs);
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.replace(R.id.fragment_container, fragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commit();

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
            this.songList = newSongList;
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
            Animation animation = AnimationUtils.loadAnimation(activity, R.anim.slide_in_button);
            view.startAnimation(animation);
        }

        @Override
        public int getItemCount() {
            return songList.size();
        }
    }

}