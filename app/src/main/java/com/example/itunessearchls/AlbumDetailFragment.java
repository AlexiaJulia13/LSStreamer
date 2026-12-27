package com.example.itunessearchls;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class AlbumDetailFragment extends Fragment implements APIManager.OnResponseSongAlbum {
    private static final String TAG = "AlbumDetailFragment";

    private RecyclerView rvSongsAlbumCatalog;
    private SongAlbumAdapter songsAlbumAdapter;
    private ArrayList<Song> songs;
    private long albumId = 0;

    private String albumName = "";
    private TextView tvAlbumName;
    private ImageView ivBackSongAlbum;
    private APIManager apiManager;
    private FavSongsManager favSongsManager;
    private static final String ARG_ALBUM_NAME = "album_name";
    private static final String ARG_ALBUM_ID = "album_id";

    public static AlbumDetailFragment newInstance(long albumId, String albumName) {
        AlbumDetailFragment fragment = new AlbumDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_ALBUM_NAME, albumName);
        args.putSerializable(ARG_ALBUM_ID, albumId);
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
            albumName = (String) getArguments().getSerializable(ARG_ALBUM_NAME);
            albumId = (long) getArguments().get(ARG_ALBUM_ID);
            if (apiManager != null) {
                apiManager.makeSongsFromAlbumRequest(albumId, this);
            }
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_album_detail, container, false);
        if (getContext() != null) {
            favSongsManager = new FavSongsManager(getContext());
        }

        rvSongsAlbumCatalog = view.findViewById(R.id.list_songs_in_album);
        rvSongsAlbumCatalog.setLayoutManager(new LinearLayoutManager(getActivity()));

        tvAlbumName = view.findViewById(R.id.tvAlbumName);
        tvAlbumName.setText(albumName);
        tvAlbumName.setSelected(true);

        ivBackSongAlbum = view.findViewById(R.id.ivBackSongAlbum);
        ivBackSongAlbum.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requireActivity().onBackPressed();
            }
        });

        updateUI();
        return view;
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
            if (songsAlbumAdapter == null) {
                songsAlbumAdapter = new SongAlbumAdapter(songs, getActivity());
                rvSongsAlbumCatalog.setAdapter(songsAlbumAdapter);
            } else {
                songsAlbumAdapter.updateData(songs);
                rvSongsAlbumCatalog.setAdapter(songsAlbumAdapter);
            }
        }
    }

    @Override
    public void onResponseSongAlbum(JSONObject response) {
        try {
            songs.clear();
            ArrayList<Song> newSongs = ITunesResponseParser.parseSongs(response, songs, true);
            songs.addAll(newSongs);
            if (songsAlbumAdapter != null) {
                songsAlbumAdapter.updateData(songs);
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing album tracks response", e);
        }
    }

    public class SongAlbumHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private Song song;
        private TextView tvName;
        private TextView tvArtist;
        private ImageView ivPicture;
        private ImageView ivIsFavAlbumSong;
        private Activity activity;

        public SongAlbumHolder(LayoutInflater inflater, ViewGroup parent, Activity activity) {
            super(inflater.inflate(R.layout.list_item_album_songs, parent, false));
            tvName = itemView.findViewById(R.id.tvNameSong_album);
            tvArtist = itemView.findViewById(R.id.tvArtistName_Album);
            ivPicture = itemView.findViewById(R.id.ivPictureAlbumSongs);
            ivIsFavAlbumSong = itemView.findViewById(R.id.ivIsFavAlbumSong);
            itemView.setOnClickListener(this);
            this.activity = activity;
        }

        public void bind(Song song) {
            this.song = song;
            tvName.setText(song.getTrackName());
            tvArtist.setText(song.getArtistName());
            Picasso.get().load(song.getArtworkUrl60()).into(ivPicture);
            if (favSongsManager != null && favSongsManager.isSongAFavourite(song.getTrackId())) {
                ivIsFavAlbumSong.setImageResource(R.drawable.estrella_amarilla);
            } else {
                ivIsFavAlbumSong.setImageResource(R.drawable.estrella_transparente);
            }
        }

        @Override
        public void onClick(View v) {
            SongDetailFragment fragment = SongDetailFragment.newInstance(song, null);
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.replace(R.id.fragment_container, fragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commit();
        }

    }

    public class SongAlbumAdapter extends RecyclerView.Adapter<SongAlbumHolder>{

        private List<Song> songList;
        private Activity activity;

        public SongAlbumAdapter(List<Song> songsList, Activity activity) {
            this.songList = songsList;
            this.activity = activity;
        }

        public void updateData(List<Song> newSongsAlbumList) {
            this.songList = newSongsAlbumList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public SongAlbumHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater layoutInflater = LayoutInflater.from(activity);
            return new SongAlbumHolder(layoutInflater, parent, activity);
        }

        @Override
        public void onBindViewHolder(@NonNull SongAlbumHolder holder, int position) {
            Song song = songList.get(position);
            holder.bind(song);
        }

        @Override
        public int getItemCount() {
            return songList.size();
        }
    }

}