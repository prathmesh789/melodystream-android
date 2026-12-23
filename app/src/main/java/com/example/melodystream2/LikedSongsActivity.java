package com.example.melodystream2;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.melodystream2.adapters.SongAdapter;
import com.example.melodystream2.managers.MusicPlayerManager;
import com.example.melodystream2.models.Song;
import com.example.melodystream2.network.ApiService;
import com.example.melodystream2.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LikedSongsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SongAdapter adapter;
    private TextView emptyView;
    private ImageButton backButton;

    private ApiService apiService;
    private List<Song> likedSongs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liked_songs);

        initializeViews();
        setupRecycler();
        loadLikedSongs();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.likedSongsRecycler);
        emptyView = findViewById(R.id.emptyView);
        backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> finish());

        // Correct Retrofit initialization
        apiService = RetrofitClient.getApiService();
    }

    private void setupRecycler() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new SongAdapter(likedSongs, song -> {
            MusicPlayerManager.getInstance().setPlaylist(likedSongs);
            MusicPlayerManager.getInstance().playSong(song);
        });

        recyclerView.setAdapter(adapter);
    }

    private void loadLikedSongs() {
        Call<List<Song>> call = apiService.getLikedSongs();
        call.enqueue(new Callback<List<Song>>() {
            @Override
            public void onResponse(Call<List<Song>> call, Response<List<Song>> response) {
                if (response.isSuccessful() && response.body() != null) {

                    likedSongs.clear();
                    likedSongs.addAll(response.body());
                    adapter.notifyDataSetChanged();

                    if (likedSongs.isEmpty()) {
                        emptyView.setVisibility(View.VISIBLE);
                        emptyView.setText("No liked songs yet");
                    } else {
                        emptyView.setVisibility(View.GONE);
                    }

                } else {
                    Toast.makeText(LikedSongsActivity.this, "Failed to load liked songs", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Song>> call, Throwable t) {
                Toast.makeText(LikedSongsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
