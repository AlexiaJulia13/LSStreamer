package com.example.itunessearchls;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;
import androidx.palette.graphics.Palette;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.itunessearchls.Model.FavSongsManager;
import com.example.itunessearchls.Model.Song;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.io.IOException;
import java.util.ArrayList;

public class SongDetailFragment extends Fragment {
    private static final String TAG = "SongDetailFragment";
    private static final String ARG_SONG = "song";
    private static final int PREVIEW_SONG_DURATION_MS = 29000;

    private MediaPlayer mediaPlayer;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable updateProgress;

    private Song song;
    private ImageView back;
    private FrameLayout background;
    private FrameLayout playSong;
    private ImageView playIcon;
    private ImageView favorit;
    private View progressBar;
    private boolean playing;
    private boolean isMediaPlayerReady = false;

    private FavSongsManager favSongsManager;

    public static SongDetailFragment newInstance(Song song, ArrayList<Song> songList) {
        SongDetailFragment fragment = new SongDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_SONG, song);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            song = (Song) getArguments().getSerializable(ARG_SONG);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (getContext() != null) {
            favSongsManager = new FavSongsManager(getContext());
        }

        View view = inflater.inflate(R.layout.fragment_song_detail, container, false);
        background = view.findViewById(R.id.backgroundSongDetail);
        TextView tvTitleSong = view.findViewById(R.id.tvTitleSongDetail);
        // Enable marquee scrolling for long titles
        tvTitleSong.setSelected(true);

        ImageView songImage = view.findViewById(R.id.ivSongDetailImage);

        TextView tvArtist = view.findViewById(R.id.tvArtistNameSong);
        tvArtist.setSelected(true);
        TextView tvAlbum = view.findViewById(R.id.tvAlbumNameSong);
        tvAlbum.setSelected(true);
        TextView tvDate = view.findViewById(R.id.tvReleaseDateSong);
        TextView tvPrice = view.findViewById(R.id.tvPriceSong);
        TextView tvGenres = view.findViewById(R.id.tvGenresSong);

        favorit = view.findViewById(R.id.ivFavoritDetail);
        back = view.findViewById(R.id.ivBack);

        playSong = view.findViewById(R.id.bPlaySong);
        playIcon = view.findViewById(R.id.ivPlayIcon);
        playIcon.setImageResource(R.drawable.play);
        progressBar = view.findViewById(R.id.progressBar);
        playing = false;

        if (favSongsManager.isSongAFavourite(song.getTrackId())) {
            favorit.setImageResource(R.drawable.estrella_amarilla);
        } else {
            favorit.setImageResource(R.drawable.estrella_transparente);
        }

        tvTitleSong.setText(song.getTrackName());
        tvPrice.setText(song.getTrackPrice() + getString(R.string.dolar));
        tvArtist.setText(song.getArtistName());
        tvDate.setText(formatReleaseDate(song.getReleaseDate()));

        tvAlbum.setText(song.getCollectionName());
        tvGenres.setText(song.getPrimaryGenreName());

        Picasso.get().load(song.getArtworkUrl100()).into(songImage);
        showImage(song.getArtworkUrl100(), songImage);

        playIcon.setOnClickListener(v -> {
            String previewUrl = song.getPreviewUrl();
            if (previewUrl == null || previewUrl.isEmpty()) {
                Toast.makeText(requireContext(), R.string.SongNotPreview, Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                playSong(previewUrl);
            } catch (IOException e) {
                Log.e(TAG, "Error playing preview", e);
                Toast.makeText(requireContext(), R.string.SongNotPreview, Toast.LENGTH_SHORT).show();
            }
        });

        favorit.setOnClickListener(v -> {
            if (favSongsManager.isSongAFavourite(song.getTrackId())) {
                favSongsManager.eliminateFavSong(song.getTrackId());
                favorit.setImageResource(R.drawable.estrella_transparente);
            } else {
                Animation animation = AnimationUtils.loadAnimation(requireActivity(), R.anim.zoom);
                favorit.startAnimation(animation);
                favSongsManager.addFavSong(song);
                favorit.setImageResource(R.drawable.estrella_amarilla);
            }
        });

        back.setOnClickListener(v -> {
            if (mediaPlayer != null && playing) {
                mediaPlayer.pause();
                playing = false;
            }
            requireActivity().onBackPressed();
        });

        requireActivity().getOnBackPressedDispatcher().addCallback(
                getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (mediaPlayer != null && playing) {
                            mediaPlayer.pause();
                            playing = false;
                        }
                        requireActivity().getSupportFragmentManager().popBackStack();
                    }
                }
        );

        return view;
    }

    static String formatReleaseDate(String isoDate) {
        if (isoDate == null || isoDate.length() < 10) {
            return "";
        }
        try {
            String day = getDay(isoDate.substring(8, 10));
            String month = getMonth(isoDate.substring(5, 7));
            String year = isoDate.substring(0, 4);
            return month + " " + day + ", " + year;
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            return isoDate;
        }
    }

    private static String getMonth(String month) {
        String[] months = {
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        };
        int monthIndex = Integer.parseInt(month) - 1;
        return months[monthIndex];
    }

    private static String getDay(String day) {
        if (Integer.parseInt(day) >= 10) {
            return day;
        } else {
            return day.substring(1);
        }
    }

    private void showImage(String imageUrl, ImageView imageView) {
        Picasso.get().load(imageUrl).into(new Target() {
            @Override
            public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                // Establecer el bitmap en tu ImageView si lo necesitas
                imageView.setImageBitmap(bitmap);

                // Usar Palette para obtener el color dominante
                Palette.from(bitmap).generate(new Palette.PaletteAsyncListener() {
                    @Override
                    public void onGenerated(Palette palette) {
                        int defaultColor = Color.WHITE;
                        int dominantColor = palette.getDominantColor(defaultColor);
                        int finalColor = palette.getVibrantColor(dominantColor);
                        int alpha = 150;
                        int softColor = Color.argb(alpha,
                                Color.red(finalColor),
                                Color.green(finalColor),
                                Color.blue(finalColor));

                        background.setBackgroundColor(softColor);
                    }
                });
            }

            @Override
            public void onBitmapFailed(Exception e, Drawable errorDrawable) {

            }

            @Override
            public void onPrepareLoad(Drawable placeHolderDrawable) {

            }
        });
    }

    private void playSong(String previewUrl) throws IOException {
        if (mediaPlayer == null) {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(previewUrl);
            mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            mediaPlayer.prepareAsync();

            mediaPlayer.setOnPreparedListener(mp -> {
                isMediaPlayerReady = true;
                mediaPlayer.start();
                playing = true;
                playIcon.setImageResource(R.drawable.pause);
                startProgressAnimation(PREVIEW_SONG_DURATION_MS);
            });

            mediaPlayer.setOnCompletionListener(mp -> {
                isMediaPlayerReady = false;
                playing = false;
                playIcon.setImageResource(R.drawable.play);
                stopProgressAnimation();
                mediaPlayer.release();
                mediaPlayer = null;
            });

        } else {
            if (playing) {
                mediaPlayer.pause();
                playing = false;
                playIcon.setImageResource(R.drawable.play);
                stopProgressAnimation();
            } else {
                mediaPlayer.start();
                playing = true;
                playIcon.setImageResource(R.drawable.pause);
                startProgressAnimation(PREVIEW_SONG_DURATION_MS);
            }
        }
    }

    private void startProgressAnimation(long songDuration) {
        updateProgress = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && isMediaPlayerReady) {
                    try {
                        if (mediaPlayer.isPlaying()) {
                            int current = mediaPlayer.getCurrentPosition();
                            float progress = (float) current / songDuration;
                            int totalWidth = playSong.getWidth();
                            int progressWidth = (int) (progress * totalWidth);
                            progressBar.getLayoutParams().width = progressWidth;
                            progressBar.requestLayout();
                            handler.postDelayed(this, 50);
                        }
                    } catch (IllegalStateException e) {
                        Log.e(TAG, "MediaPlayer not in valid state", e);
                    }
                }
            }
        };
        handler.post(updateProgress);
    }

    private void stopProgressAnimation() {
        if (updateProgress != null) {
            handler.removeCallbacks(updateProgress);
        }
    }

    private void releaseMediaPlayer() {
        stopProgressAnimation();
        isMediaPlayerReady = false;
        playing = false;
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                }
            } catch (IllegalStateException ignored) {
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    public void onDestroy() {
        releaseMediaPlayer();
        if (favSongsManager != null) {
            favSongsManager.close();
        }
        super.onDestroy();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        releaseMediaPlayer();
        if (favSongsManager != null) {
            favSongsManager.close();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (mediaPlayer != null) {
            playing = false;
            mediaPlayer.pause();
            playIcon.setImageResource(R.drawable.play);
        }

    }

}