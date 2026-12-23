package com.example.melodystream2.managers;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.util.Log;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.example.melodystream2.models.Song;

public class MusicPlayerManager {
    private static final String TAG = "MusicPlayerManager";
    private static MusicPlayerManager instance;
    private MediaPlayer mediaPlayer;
    private Song currentSong;
    private List<Song> playlist;
    private int currentIndex = -1;
    private PlayerListener listener;

    public interface PlayerListener {
        void onSongChanged(Song song);
        void onPlaybackStateChanged(boolean isPlaying);
        void onProgressUpdate(int currentPosition, int duration);
    }

    private MusicPlayerManager() {
        playlist = new ArrayList<>();
        initializeMediaPlayer();
    }

    public static synchronized MusicPlayerManager getInstance() {
        if (instance == null) {
            instance = new MusicPlayerManager();
        }
        return instance;
    }

    private void initializeMediaPlayer() {
        if (mediaPlayer == null) {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(
                    new AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
            );

            mediaPlayer.setOnPreparedListener(mp -> {
                Log.d(TAG, "Media prepared, starting playback");
                mp.start();
                if (listener != null) {
                    listener.onPlaybackStateChanged(true);
                }
            });

            mediaPlayer.setOnCompletionListener(mp -> {
                Log.d(TAG, "Song completed");
                playNext();
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Log.e(TAG, "MediaPlayer error: what=" + what + ", extra=" + extra);
                if (listener != null) {
                    listener.onPlaybackStateChanged(false);
                }
                return false;
            });
        }
    }

    public void setPlaylist(List<Song> songs) {
        this.playlist = new ArrayList<>(songs);
        Log.d(TAG, "Playlist set with " + playlist.size() + " songs");
    }

    public void playSong(Song song) {
        if (song == null || song.getAudioUrl() == null || song.getAudioUrl().isEmpty()) {
            Log.e(TAG, "Cannot play: Invalid song or audio URL");
            return;
        }

        try {
            currentSong = song;
            currentIndex = playlist.indexOf(song);

            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }

            mediaPlayer.reset();

            Log.d(TAG, "Playing song: " + song.getTitle() + " | URL: " + song.getAudioUrl());

            mediaPlayer.setDataSource(song.getAudioUrl());
            mediaPlayer.prepareAsync();

            if (listener != null) {
                listener.onSongChanged(song);
            }

        } catch (IOException e) {
            Log.e(TAG, "Error playing song", e);
        }
    }

    public void playPause() {
        if (mediaPlayer == null) return;

        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            if (listener != null) {
                listener.onPlaybackStateChanged(false);
            }
        } else {
            mediaPlayer.start();
            if (listener != null) {
                listener.onPlaybackStateChanged(true);
            }
        }
    }

    public void playNext() {
        if (playlist.isEmpty()) return;

        currentIndex = (currentIndex + 1) % playlist.size();
        playSong(playlist.get(currentIndex));
    }

    public void playPrevious() {
        if (playlist.isEmpty()) return;

        currentIndex = (currentIndex - 1 + playlist.size()) % playlist.size();
        playSong(playlist.get(currentIndex));
    }

    public void seekTo(int position) {
        if (mediaPlayer != null) {
            mediaPlayer.seekTo(position);
        }
    }

    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    public Song getCurrentSong() {
        return currentSong;
    }

    public int getCurrentPosition() {
        if (mediaPlayer != null) {
            return mediaPlayer.getCurrentPosition();
        }
        return 0;
    }

    public int getDuration() {
        if (mediaPlayer != null) {
            return mediaPlayer.getDuration();
        }
        return 0;
    }

    public void setPlayerListener(PlayerListener listener) {
        this.listener = listener;
    }

    public void release() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
