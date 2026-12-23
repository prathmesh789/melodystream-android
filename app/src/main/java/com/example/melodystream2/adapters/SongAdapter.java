package com.example.melodystream2.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.melodystream2.R;

import java.util.List;

import com.example.melodystream2.models.Song;

public class SongAdapter extends RecyclerView.Adapter<SongAdapter.SongViewHolder> {
    private List<Song> songs;
    private OnSongClickListener listener;

    public interface OnSongClickListener {
        void onSongClick(Song song);
    }

    public SongAdapter(List<Song> songs, OnSongClickListener listener) {
        this.songs = songs;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_song, parent, false);
        return new SongViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SongViewHolder holder, int position) {
        Song song = songs.get(position);
        holder.bind(song, listener);
    }

    @Override
    public int getItemCount() {
        return songs.size();
    }

    public void updateSongs(List<Song> newSongs) {
        this.songs.clear();
        this.songs.addAll(newSongs);
        notifyDataSetChanged();
    }

    static class SongViewHolder extends RecyclerView.ViewHolder {
        ImageView albumImage;
        TextView songTitle, artistName, songDuration;
        ImageButton likeButton, menuButton;

        public SongViewHolder(@NonNull View itemView) {
            super(itemView);
            albumImage = itemView.findViewById(R.id.albumImage);
            songTitle = itemView.findViewById(R.id.songTitle);
            artistName = itemView.findViewById(R.id.artistName);
            songDuration = itemView.findViewById(R.id.songDuration);
            likeButton = itemView.findViewById(R.id.likeButton);
            menuButton = itemView.findViewById(R.id.menuButton);
        }

        public void bind(Song song, OnSongClickListener listener) {
            songTitle.setText(song.getTitle());
            artistName.setText(song.getArtist());

            // Format duration
            int durationSec = song.getDurationSeconds();
            int minutes = durationSec / 60;
            int seconds = durationSec % 60;
            songDuration.setText(String.format("%d:%02d", minutes, seconds));

            // Load album art
            if (song.getCoverImageUrl() != null && !song.getCoverImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(song.getCoverImageUrl())
                        .placeholder(R.drawable.placeholder_album)
                        .error(R.drawable.error_album)
                        .into(albumImage);
            } else {
                albumImage.setImageResource(R.drawable.placeholder_album);
            }

            // Click listeners
            itemView.setOnClickListener(v -> listener.onSongClick(song));

            likeButton.setOnClickListener(v -> {
                // Toggle like
                v.setSelected(!v.isSelected());
                if (v.isSelected()) {
                    ((ImageButton) v).setImageResource(R.drawable.ic_heart_filled);
                } else {
                    ((ImageButton) v).setImageResource(R.drawable.ic_heart_outline);
                }
            });

            menuButton.setOnClickListener(v -> {
                // Show song options menu
            });
        }
    }
}
