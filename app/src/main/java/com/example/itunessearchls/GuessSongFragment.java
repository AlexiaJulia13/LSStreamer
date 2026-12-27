package com.example.itunessearchls;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import nl.dionsegijn.konfetti.core.Position;
import nl.dionsegijn.konfetti.core.Rotation;
import nl.dionsegijn.konfetti.core.emitter.EmitterConfig;
import nl.dionsegijn.konfetti.xml.KonfettiView;
import nl.dionsegijn.konfetti.core.Party;
import nl.dionsegijn.konfetti.core.emitter.Emitter;
import nl.dionsegijn.konfetti.core.models.Shape;
import nl.dionsegijn.konfetti.core.models.Size;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.itunessearchls.Model.FavSongsManager;
import com.example.itunessearchls.Model.Song;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class GuessSongFragment extends Fragment {
    private static final String TAG = "GuessSongFragment";

    private MediaPlayer mediaPlayer;
    private Song song;
    private ArrayList<Song> songs;
    private ImageView checkButton;
    private ImageView playIcon;
    private ImageView restartButton;
    private EditText answer;
    private TextView answersCounter;
    private TextView triesRemainingText;
    private TextView enterTitleText;
    private boolean playing;
    private ArrayList<Integer> playedSongs;
    private int triesRemaining;
    private int answersCorrect;
    private int gameCounter;
    private KonfettiView konfettiView;

    private FavSongsManager favSongsManager;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_guess_song, container, false);

        if (getContext() != null) {
            favSongsManager = new FavSongsManager(getContext());
        }
        songs = favSongsManager.getUserFavSongs();
        playedSongs = new ArrayList<Integer>();

        if(songs.isEmpty()) {
            return noFavoritesSongsMessage(view);
        }
        song = getRandomSong();
        checkButton = view.findViewById(R.id.ivGuessCheckButton);
        answer = view.findViewById(R.id.etAnswerGuessSong);
        answersCounter = view.findViewById(R.id.tvAnswerCounter);
        triesRemainingText = view.findViewById(R.id.tvTriesRemaining);
        enterTitleText = view.findViewById(R.id.tvEnterTitleText);
        playIcon = view.findViewById(R.id.ivPlayIconGuess);
        playIcon.setImageResource(R.drawable.play);
        restartButton = view.findViewById(R.id.ivRestartGame);

        konfettiView = view.findViewById(R.id.konfettiView);
        playing = false;
        checkSongs();

        playIcon.setOnClickListener(v -> {
            if (song.getPreviewUrl() == null || song.getPreviewUrl().isEmpty()) {
                Toast.makeText(requireContext(), R.string.SongNotPreview, Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                playSong(song.getPreviewUrl());
            } catch (IOException e) {
                Log.e(TAG, "Error playing preview", e);
                Toast.makeText(requireContext(), R.string.SongNotPreview, Toast.LENGTH_SHORT).show();
            }
        });

        checkButton.setOnClickListener(v -> {
            String answerText = String.valueOf(answer.getText());
            if (checkAnswer(answerText)) {
                Snackbar.make(view, getPositiveMsg(), Snackbar.LENGTH_SHORT).show();
                answer.setText("");
                answersCorrect++;
                gameCounter++;
                triesRemaining = 3;
                triesRemainingText.setText(String.valueOf(triesRemaining));
                enterTitleText.setText(getString(R.string.enter_title_song_format, gameCounter + 1));
                answersCounter.setText(answersCorrect + "/10");

                setKonfetti();

                stopAndReleasePlayer();
                if (gameCounter < 10) {
                    song = getRandomSong();
                }
            } else {
                if (triesRemaining != 0) {
                    triesRemaining--;
                    triesRemainingText.setText(String.valueOf(triesRemaining));
                    Snackbar.make(view, getMistakeMsg(), Snackbar.LENGTH_SHORT).show();
                }
            }
            if (triesRemaining == 0) {
                stopAndReleasePlayer();
                gameCounter++;
                enterTitleText.setText(getString(R.string.enter_title_song_format, gameCounter + 1));
                triesRemaining = 3;
                triesRemainingText.setText(String.valueOf(triesRemaining));
                Snackbar.make(view, "Error! The song was \"" + song.getTrackName() + "\"", Snackbar.LENGTH_SHORT).show();
                if (gameCounter < 10) {
                    song = getRandomSong();
                }
                answer.setText("");
            }

            if (gameCounter >= 10) {
                showResultsScreen(view);
            }
        });

        restartButton.setOnClickListener(v -> {
            LinearLayout resultsLayout = view.findViewById(R.id.resultsLayout);
            resultsLayout.setVisibility(View.GONE);
            LinearLayout guessGameLayout = view.findViewById(R.id.guessGameLayout);
            guessGameLayout.setVisibility(View.VISIBLE);
            startGame();
        });


        return view;
    }

    private void setKonfetti() {
        List<Shape> shapes = Arrays.asList(Shape.Circle.INSTANCE, Shape.Square.INSTANCE);
        List<Size> sizes = Arrays.asList(new Size(12, 5f,1.5f));
        List<Integer> colors = Arrays.asList(Color.YELLOW, Color.GREEN, Color.MAGENTA);

        EmitterConfig emitterConfig = new Emitter(300L, TimeUnit.MILLISECONDS).max(150);

        Party party = new Party(0, 360, 9f, 16f, 0.9f,
                sizes, colors, shapes, 1500L, true,
                new Position.Relative(0.5, 0.3), 0,
                new Rotation(true, 180.0f, 10.0f, 1.0f, 1.0f), emitterConfig
        );

        konfettiView.start(party);
    }

    private View noFavoritesSongsMessage(View view) {
        LinearLayout NoGameData = view.findViewById(R.id.NoGameDataLayout);
        NoGameData.setVisibility(View.VISIBLE);
        LinearLayout guessGameLayout = view.findViewById(R.id.guessGameLayout);
        guessGameLayout.setVisibility(View.GONE);
        return view;
    }

    private void showResultsScreen(View view) {
        LinearLayout resultsLayout = view.findViewById(R.id.resultsLayout);
        resultsLayout.setVisibility(View.VISIBLE);
        LinearLayout guessGameLayout = view.findViewById(R.id.guessGameLayout);
        guessGameLayout.setVisibility(View.GONE);

        TextView finalResult = view.findViewById(R.id.tvFinalResult);
        finalResult.setText(String.valueOf(answersCorrect) + "/10");

        setRestartColor(view);
    }

    private void setRestartColor(View view) {
        FrameLayout flRestartGuessGame = view.findViewById(R.id.flRestartGuessGame);

        GradientDrawable drawable = (GradientDrawable) flRestartGuessGame.getBackground().mutate();
        if (answersCorrect <= 4) {
            drawable.setColor(ContextCompat.getColor(requireContext(), R.color.red_guess));
        } else if (answersCorrect <= 7) {
            drawable.setColor(ContextCompat.getColor(requireContext(), R.color.orange_guess));
        } else {
            drawable.setColor(ContextCompat.getColor(requireContext(), R.color.green_guess));
        }
    }

    private boolean checkAnswer(String answerText) {
        return isAnswerMatch(answerText, song != null ? song.getTrackName() : null);
    }

    static boolean isAnswerMatch(String answerText, String songName) {
        if (answerText == null || songName == null) {
            return false;
        }
        String normalizedAnswer = answerText.trim().toLowerCase();
        String normalizedSong = songName.trim().toLowerCase();
        if (normalizedAnswer.equals(normalizedSong)) {
            return true;
        }
        int parenIndex = normalizedSong.indexOf('(');
        if (parenIndex > 0) {
            String baseTitle = normalizedSong.substring(0, parenIndex).trim();
            return normalizedAnswer.equals(baseTitle);
        }
        return false;
    }

    private void checkSongs() {
        if(songs.size() < 10) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Not enough songs")
                    .setMessage("You have less than 10 songs.\nDo you want to continue?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        startGame();
                    })
                    .setNegativeButton("No", (dialog, which) -> {
                        SearchFragment searchFragment = new SearchFragment();
                        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                        BottomNavigationView bottomNavigationView = getActivity().findViewById(R.id.bottomNavigationView);
                        bottomNavigationView.setSelectedItemId(R.id.bSearchSongsFragment);
                        fragmentTransaction.replace(R.id.fragment_container, searchFragment);
                        fragmentTransaction.addToBackStack(null);
                        fragmentTransaction.commit();
                    })
                    .setCancelable(false)
                    .show();
        }else{
            startGame();
        }
    }

    private String getPositiveMsg() {
        Random random = new Random();
        String[] messages = {
                getString(R.string.positiveMsg1),
                getString(R.string.positiveMsg2),
                getString(R.string.positiveMsg3),
                getString(R.string.positiveMsg4),
                getString(R.string.positiveMsg5),
                getString(R.string.positiveMsg6),
                getString(R.string.positiveMsg7),
                getString(R.string.positiveMsg8),
                getString(R.string.positiveMsg9),
                getString(R.string.positiveMsg10),
                getString(R.string.positiveMsg11),
                getString(R.string.positiveMsg12),
                getString(R.string.positiveMsg13)
        };
        return messages[random.nextInt(messages.length)];
    }

    private String getMistakeMsg() {
        Random random = new Random();
        String[] messagesRetry = {
                getString(R.string.retryMsg1),
                getString(R.string.retryMsg2),
                getString(R.string.retryMsg3),
                getString(R.string.retryMsg4),
                getString(R.string.retryMsg5),
                getString(R.string.retryMsg6),
                getString(R.string.retryMsg7),
                getString(R.string.retryMsg8),
                getString(R.string.retryMsg9),
                getString(R.string.retryMsg10)
        };
        return messagesRetry[random.nextInt(messagesRetry.length)];
    }

    private void startGame() {
        stopAndReleasePlayer();
        playedSongs.clear();
        song = getRandomSong();
        triesRemaining = 3;
        answersCorrect = 0;
        gameCounter = 0;
        triesRemainingText.setText(String.valueOf(triesRemaining));
        enterTitleText.setText(getString(R.string.enter_title_song_format, gameCounter + 1));
        answersCounter.setText(answersCorrect + "/10");
    }

    private Song getRandomSong() {
        Random random = new Random();
        int indexSong = random.nextInt(songs.size());
        if (songs.size() >= 10 && playedSongs.size() < songs.size()) {
            do {
                indexSong = random.nextInt(songs.size());
            } while (playedSongs.contains(indexSong));
        }
        playedSongs.add(indexSong);
        return songs.get(indexSong);
    }

    private void playSong(String previewUrl) throws IOException {
        if (mediaPlayer == null) {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(previewUrl);
            mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            mediaPlayer.prepareAsync();
            mediaPlayer.setOnPreparedListener(mp -> {
                mediaPlayer.start();
                playing = true;
                playIcon.setImageResource(R.drawable.pause);
                //startProgressAnimation(previewSongDuration);
            });

            mediaPlayer.setOnCompletionListener(mp -> {
                playing = false;
                playIcon.setImageResource(R.drawable.play);
                mediaPlayer.release();
                mediaPlayer = null;
            });
        } else {
            if (playing) {
                mediaPlayer.pause();
                playing = false;
                playIcon.setImageResource(R.drawable.play);
            } else {
                mediaPlayer.start();
                playing = true;
                playIcon.setImageResource(R.drawable.pause);
            }
        }
    }

    private void stopAndReleasePlayer() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
            playing = false;
            playIcon.setImageResource(R.drawable.play);
        }
    }


    @Override
    public void onDestroy() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (favSongsManager != null) {
            favSongsManager.close();
        }
        super.onDestroy();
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