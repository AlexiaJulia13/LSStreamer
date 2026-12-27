package com.example.itunessearchls;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.itunessearchls.Model.FavSongsManager;
import com.example.itunessearchls.Model.Song;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class FavouriteSongsFragment extends Fragment {
    private RecyclerView rvFavouriteSongs;

    private FavSongAdapter favSongAdapter;

    private ArrayList<Song> favSongs;

    private FavSongsManager favSongsManager;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favourite_songs, container, false);
        rvFavouriteSongs = view.findViewById(R.id.favourite_songs_recyclerView);
        rvFavouriteSongs.setLayoutManager(new LinearLayoutManager(getActivity()));

        if (getContext() != null) {
            favSongsManager = new FavSongsManager(getContext());
        }
        LinearLayout NoFavData = view.findViewById(R.id.NoFavDataLayout);
        favSongs = favSongsManager.getUserFavSongs();
        if (favSongs.isEmpty()) {
            NoFavData.setVisibility(View.VISIBLE);
        }

        updateUI();

        return view;
    }


    @Override
    public void onResume() {
        super.onResume();
        updateUI();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (favSongsManager != null) {
            favSongsManager.close();
        }
    }

    private void updateUI() {
        favSongs = favSongsManager.getUserFavSongs();
        if (favSongAdapter == null) {
            favSongAdapter = new FavSongAdapter(favSongs, getActivity());
            rvFavouriteSongs.setAdapter(favSongAdapter);
        } else {
            favSongAdapter.updateData(favSongs);
            favSongAdapter.notifyDataSetChanged();
            rvFavouriteSongs.setAdapter(favSongAdapter);
        }
    }

    public class FavSongHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private Song favSong;
        private TextView tvName;
        private TextView tvArtist;
        private ImageView ivAlbumCover;
        private Activity activity;

        public FavSongHolder(LayoutInflater inflater, ViewGroup parent, Activity activity) {
            super(inflater.inflate(R.layout.list_item_favourite_song, parent, false));
            tvName = itemView.findViewById(R.id.tvFavouriteSongTitle);
            tvName.setSelected(true);
            tvArtist = itemView.findViewById(R.id.tvFavouriteSongArtist);
            ivAlbumCover = itemView.findViewById(R.id.ivFavouriteSongAlbumCover);
            itemView.setOnClickListener(this);
            this.activity = activity;
        }

        public void bind (Song song) {
            this.favSong = song;
            tvName.setText(song.getTrackName());
            tvArtist.setText(song.getArtistName());
            Picasso.get().load(song.getArtworkUrl100()).resize(250, 250).into(ivAlbumCover);
        }

        @Override
        public void onClick(View v) {
            SongDetailFragment fragment = SongDetailFragment.newInstance(favSong, favSongs);

            FragmentTransaction transaction = ((AppCompatActivity) activity).getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, fragment);
            transaction.addToBackStack(null);
            transaction.commit();
        }


    }

    public class FavSongAdapter extends RecyclerView.Adapter<FavSongHolder> {
        private List<Song> favSongList;

        private Activity activity;

        public FavSongAdapter(List<Song> songList, Activity activity) {
            this.favSongList = songList;
            this.activity = activity;
        }

        public void updateData(List<Song> newSongList) {
            this.favSongList = newSongList;
        }

        @NonNull
        @Override
        public FavSongHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater layoutInflater = LayoutInflater.from(activity);
            return new FavSongHolder (layoutInflater, parent, activity);
        }

        @Override
        public void onBindViewHolder(@NonNull FavSongHolder holder, int position) {
            Song song = favSongList.get(position);
            holder.bind(song);
        }

        @Override
        public int getItemCount() {
            return favSongList.size();
        }
    }
}