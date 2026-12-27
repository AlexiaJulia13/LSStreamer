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
import com.example.itunessearchls.Model.Album;
import com.example.itunessearchls.Model.ITunesResponseParser;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ListAlbumsVertical extends Fragment implements APIManager.OnAlbumResponseListener {
    private static final String TAG = "ListAlbumsVertical";
    private RecyclerView rvAlbumCatalog;
    private AlbumAdapter albumAdapter;
    private ArrayList<Album> albums;
    private int offsetAlbums = 0;
    private final int limit = 14;
    private boolean isLoadingAlbums = false;
    private String searchQuery = "";
    private ImageView ivBackVerticalAlbums;

    private APIManager apiManager;


    private static final String ARG_SEARCH_TERM = "search_term";
    private static final String ARG_ALBUM_LIST = "album_list";

    public static ListAlbumsVertical newInstance(ArrayList<Album> albumList, String searchQuery) {
        ListAlbumsVertical fragment = new ListAlbumsVertical();
        Bundle args = new Bundle();
        args.putSerializable(ARG_SEARCH_TERM, searchQuery);
        args.putSerializable(ARG_ALBUM_LIST, albumList);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        albums = new ArrayList<>();

        if (apiManager == null && getContext() != null) {
            apiManager = new APIManager(getContext());
        }

        if (getArguments() != null) {
            ArrayList<Album> passedAlbums = (ArrayList<Album>) getArguments().getSerializable(ARG_ALBUM_LIST);
            searchQuery = (String) getArguments().getSerializable(ARG_SEARCH_TERM);
            if (searchQuery == null) {
                searchQuery = "";
            }
            if (passedAlbums != null) {
                albums.addAll(passedAlbums);
            } else if (apiManager != null) {
                String query = searchQuery.isEmpty() ? "top charts" : searchQuery;
                apiManager.makeAlbumRequest(query, limit, offsetAlbums, false, this);
            }
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_album_catalog_vertical, container, false);

        rvAlbumCatalog = view.findViewById(R.id.catalog_album_recylcer_view_vertical);
        rvAlbumCatalog.setLayoutManager(new LinearLayoutManager(getActivity()));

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

        ivBackVerticalAlbums = view.findViewById(R.id.ivBackVerticalAlbums);
        ivBackVerticalAlbums.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requireActivity().onBackPressed();
            }
        });

        updateUI();
        return view;
    }

    private void loadMoreAlbums() {
        isLoadingAlbums = true;
        offsetAlbums += limit;
        if (searchQuery.isEmpty()) searchQuery = "top charts";
        apiManager.makeAlbumRequest(searchQuery, limit, offsetAlbums, true, this);
    }

    private void updateUI() {
        if (albums != null) {
            if (albumAdapter == null) {
                albumAdapter = new AlbumAdapter(albums, getActivity());
                rvAlbumCatalog.setAdapter(albumAdapter);
            } else {
                albumAdapter.updateData(albums);
                rvAlbumCatalog.setAdapter(albumAdapter);
            }
        }
    }



    public void updateAlbumList(List<Album> listAlbums) {
        if (listAlbums != null && !listAlbums.isEmpty()) {
            this.albums.addAll(listAlbums);
            albumAdapter.updateData(this.albums);
            albumAdapter.notifyDataSetChanged();
        }
    }


    public void setLoading(boolean loading) {
        isLoadingAlbums = loading;
    }

    @Override
    public void onResponseAlbum(JSONObject response, boolean isPagination) {
        try {
            ArrayList<Album> newAlbums = ITunesResponseParser.parseAlbums(response, albums);
            if (!isPagination) {
                albums.clear();
                updateAlbumList(newAlbums);
            } else {
                setLoading(false);
                updateAlbumList(newAlbums);
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing album response", e);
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
            super(inflater.inflate(R.layout.list_item_album_vertical, parent, false));
            tvName = itemView.findViewById(R.id.tvNameAlbumVertical);
            tvArtist = itemView.findViewById(R.id.tvArtistAlbumVertical);
            tvPrice = itemView.findViewById(R.id.tvPriceAlbumVertical);
            ivPicture = itemView.findViewById(R.id.ivPictureAlbumVertical);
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
            setAnimation(holder.itemView);
            holder.bind(album);
        }

        private void setAnimation(View view) {
            Animation animation = AnimationUtils.loadAnimation(activity, R.anim.slide_in_bottom);
            view.startAnimation(animation);
        }

        @Override
        public int getItemCount() {
            return albumList.size();
        }
    }

}