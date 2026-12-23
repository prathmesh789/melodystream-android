package com.example.melodystream2;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.melodystream2.adapters.SongAdapter;
import com.example.melodystream2.managers.MusicPlayerManager;

import java.util.ArrayList;
import java.util.List;

import com.example.melodystream2.models.Song;
import com.example.melodystream2.network.ApiService;
import com.example.melodystream2.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {
    private static final String TAG = "SearchActivity";

    private EditText searchInput;
    private RecyclerView searchResultsRecycler;
    private SongAdapter adapter;
    private ApiService apiService;

    private List<Song> allSongs = new ArrayList<>();
    private List<Song> filteredSongs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        initializeViews();
        setupRecyclerView();
        setupSearch();
        loadAllSongs();
    }

    private void initializeViews() {
        searchInput = findViewById(R.id.searchInput);
        searchResultsRecycler = findViewById(R.id.searchResultsRecycler);

        // FIXED — Correct way to get ApiService instance
        apiService = RetrofitClient.getApiService();
    }


    private void setupRecyclerView() {
        searchResultsRecycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SongAdapter(filteredSongs, song -> {
            MusicPlayerManager.getInstance().setPlaylist(filteredSongs);
            MusicPlayerManager.getInstance().playSong(song);
        });
        searchResultsRecycler.setAdapter(adapter);
    }

    private void setupSearch() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadAllSongs() {
        Call<List<Song>> call = apiService.getAllSongs();
        call.enqueue(new Callback<List<Song>>() {
            @Override
            public void onResponse(Call<List<Song>> call, Response<List<Song>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allSongs = response.body();
                    Log.d(TAG, "Loaded " + allSongs.size() + " songs for search");
                }
            }

            @Override
            public void onFailure(Call<List<Song>> call, Throwable t) {
                Toast.makeText(SearchActivity.this, "Failed to load songs", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Error loading songs", t);
            }
        });
    }

    private void performSearch(String query) {
        filteredSongs.clear();

        if (query.isEmpty()) {
            adapter.notifyDataSetChanged();
            return;
        }

        String lowerQuery = query.toLowerCase();
        for (Song song : allSongs) {
            if (song.getTitle().toLowerCase().contains(lowerQuery) ||
                    song.getArtist().toLowerCase().contains(lowerQuery) ||
                    song.getAlbum().toLowerCase().contains(lowerQuery) ||
                    (song.getGenre() != null && song.getGenre().toLowerCase().contains(lowerQuery))) {
                filteredSongs.add(song);
            }
        }

        adapter.notifyDataSetChanged();
        Log.d(TAG, "Search results: " + filteredSongs.size() + " songs");
    }
}
