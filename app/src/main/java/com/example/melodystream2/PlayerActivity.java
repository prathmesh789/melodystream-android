package com.example.melodystream2;

import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.melodystream2.managers.MusicPlayerManager;

import com.example.melodystream2.models.Song;

public class PlayerActivity extends AppCompatActivity implements MusicPlayerManager.PlayerListener {
    private ImageView albumArt, backButton;
    private TextView songTitle, artistName, currentTime, totalTime;
    private SeekBar progressBar;
    private ImageButton shuffleBtn, previousBtn, playPauseBtn, nextBtn, repeatBtn, likeBtn;

    private MusicPlayerManager playerManager;
    private Handler progressHandler = new Handler();
    private boolean isUserSeeking = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        initializeViews();
        setupClickListeners();
        setupSeekBar();

        playerManager = MusicPlayerManager.getInstance();
        playerManager.setPlayerListener(this);

        updateUI();
        startProgressUpdate();
    }

    private void initializeViews() {
        albumArt = findViewById(R.id.albumArt);
        backButton = findViewById(R.id.backButton);
        songTitle = findViewById(R.id.songTitle);
        artistName = findViewById(R.id.artistName);
        currentTime = findViewById(R.id.currentTime);
        totalTime = findViewById(R.id.totalTime);
        progressBar = findViewById(R.id.progressBar);

        shuffleBtn = findViewById(R.id.shuffleBtn);
        previousBtn = findViewById(R.id.previousBtn);
        playPauseBtn = findViewById(R.id.playPauseBtn);
        nextBtn = findViewById(R.id.nextBtn);
        repeatBtn = findViewById(R.id.repeatBtn);
        likeBtn = findViewById(R.id.likeBtn);
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());
        playPauseBtn.setOnClickListener(v -> playerManager.playPause());
        nextBtn.setOnClickListener(v -> playerManager.playNext());
        previousBtn.setOnClickListener(v -> playerManager.playPrevious());

        likeBtn.setOnClickListener(v -> {
            v.setSelected(!v.isSelected());
            if (v.isSelected()) {
                likeBtn.setImageResource(R.drawable.ic_heart_filled);
            } else {
                likeBtn.setImageResource(R.drawable.ic_heart_outline);
            }
        });
    }

    private void setupSeekBar() {
        progressBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    currentTime.setText(formatTime(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                isUserSeeking = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                playerManager.seekTo(seekBar.getProgress());
                isUserSeeking = false;
            }
        });
    }

    private void updateUI() {
        Song song = playerManager.getCurrentSong();
        if (song != null) {
            songTitle.setText(song.getTitle());
            artistName.setText(song.getArtist());

            int duration = playerManager.getDuration();
            progressBar.setMax(duration);
            totalTime.setText(formatTime(duration));

            if (song.getCoverImageUrl() != null && !song.getCoverImageUrl().isEmpty()) {
                Glide.with(this)
                        .load(song.getCoverImageUrl())
                        .placeholder(R.drawable.placeholder_album)
                        .error(R.drawable.error_album)
                        .into(albumArt);
            }
        }
    }

    private void startProgressUpdate() {
        progressHandler.post(new Runnable() {
            @Override
            public void run() {
                if (!isUserSeeking && playerManager.isPlaying()) {
                    int currentPosition = playerManager.getCurrentPosition();
                    progressBar.setProgress(currentPosition);
                    currentTime.setText(formatTime(currentPosition));
                }
                progressHandler.postDelayed(this, 500);
            }
        });
    }

    private String formatTime(int milliseconds) {
        int seconds = milliseconds / 1000;
        int minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    @Override
    public void onSongChanged(Song song) {
        runOnUiThread(this::updateUI);
    }

    @Override
    public void onPlaybackStateChanged(boolean isPlaying) {
        runOnUiThread(() -> {
            if (isPlaying) {
                playPauseBtn.setImageResource(R.drawable.ic_pause_circle);
            } else {
                playPauseBtn.setImageResource(R.drawable.ic_play_circle);
            }
        });
    }

    @Override
    public void onProgressUpdate(int currentPosition, int duration) {
        // Handled by progressHandler
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        progressHandler.removeCallbacksAndMessages(null);
    }
}
