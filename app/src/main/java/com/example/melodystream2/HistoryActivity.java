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

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SongAdapter adapter;
    private TextView emptyView;

    private ApiService apiService;
    private List<Song> historySongs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        initializeViews();
        setupRecycler();
        loadHistory();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.historyRecycler);
        emptyView = findViewById(R.id.emptyView);

        // Initialize Retrofit
        apiService = RetrofitClient.getApiService();
    }

    private void setupRecycler() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new SongAdapter(historySongs, song -> {
            MusicPlayerManager.getInstance().setPlaylist(historySongs);
            MusicPlayerManager.getInstance().playSong(song);
        });

        recyclerView.setAdapter(adapter);
    }

    private void loadHistory() {
        Call<List<Song>> call = apiService.getListeningHistory();
        call.enqueue(new Callback<List<Song>>() {
            @Override
            public void onResponse(Call<List<Song>> call, Response<List<Song>> response) {
                if (response.isSuccessful() && response.body() != null) {

                    historySongs.clear();
                    historySongs.addAll(response.body());
                    adapter.notifyDataSetChanged();

                    if (historySongs.isEmpty()) {
                        emptyView.setVisibility(View.VISIBLE);
                        emptyView.setText("No listening history yet");
                    } else {
                        emptyView.setVisibility(View.GONE);
                    }

                } else {
                    Toast.makeText(HistoryActivity.this, "Failed to load history", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Song>> call, Throwable t) {
                Toast.makeText(HistoryActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
