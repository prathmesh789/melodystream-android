package com.example.melodystream2;

import android.os.Bundle;
import android.view.View;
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

public class DownloadedMusicActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SongAdapter adapter;
    private TextView emptyView;

    private ApiService apiService;
    private List<Song> downloadedSongs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_downloaded_music);

        initializeViews();
        setupRecycler();
        loadDownloadedSongs();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.downloadedSongsRecycler);
        emptyView = findViewById(R.id.emptyView);

        apiService = RetrofitClient.getApiService();
    }

    private void setupRecycler() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new SongAdapter(downloadedSongs, song -> {
            // set playlist to downloaded songs and play selected
            MusicPlayerManager.getInstance().setPlaylist(downloadedSongs);
            MusicPlayerManager.getInstance().playSong(song);
        });

        recyclerView.setAdapter(adapter);
    }

    private void loadDownloadedSongs() {
        Call<List<Song>> call = apiService.getDownloadedSongs();
        call.enqueue(new Callback<List<Song>>() {
            @Override
            public void onResponse(Call<List<Song>> call, Response<List<Song>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    downloadedSongs.clear();
                    downloadedSongs.addAll(response.body());
                    adapter.notifyDataSetChanged();

                    if (downloadedSongs.isEmpty()) {
                        emptyView.setVisibility(View.VISIBLE);
                        emptyView.setText("No downloaded songs yet");
                    } else {
                        emptyView.setVisibility(View.GONE);
                    }
                } else {
                    Toast.makeText(DownloadedMusicActivity.this, "Failed to load downloaded songs", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Song>> call, Throwable t) {
                Toast.makeText(DownloadedMusicActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
