package com.example.melodystream2;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.melodystream2.adapters.SongAdapter;
import com.example.melodystream2.managers.MusicPlayerManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

import com.example.melodystream2.models.Song;
import com.example.melodystream2.network.ApiService;
import com.example.melodystream2.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity implements MusicPlayerManager.PlayerListener {

    private static final String TAG = "HomeActivity";

    private RecyclerView songsRecyclerView, recentlyPlayedRecycler, madeForYouRecycler;
    private SongAdapter songAdapter, recentAdapter, madeForYouAdapter;
    private BottomNavigationView bottomNavigation;
    private EditText searchInput;
    private ApiService apiService;
    private MusicPlayerManager playerManager;

    // Mini Player
    private MaterialCardView miniPlayerCard;
    private ImageView miniPlayerAlbumArt;
    private TextView miniPlayerSongTitle, miniPlayerArtistName;
    private ImageButton miniPlayerPlayPauseBtn, miniPlayerPrevBtn, miniPlayerNextBtn;

    private List<Song> allSongs = new ArrayList<>();
    private List<Song> filteredSongs = new ArrayList<>();
    private Handler progressHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initializeViews();
        setupRecyclerViews();
        setupSearch();
        setupBottomNavigation();
        setupMiniPlayer();
        loadSongs();

        playerManager = MusicPlayerManager.getInstance();
        playerManager.setPlayerListener(this);
    }

    private void initializeViews() {
        songsRecyclerView = findViewById(R.id.songsRecyclerView);
        recentlyPlayedRecycler = findViewById(R.id.recentlyPlayedRecycler);
        madeForYouRecycler = findViewById(R.id.madeForYouRecycler);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        searchInput = findViewById(R.id.searchInput);

        // Mini Player
        miniPlayerCard = findViewById(R.id.miniPlayerCard);
        miniPlayerAlbumArt = findViewById(R.id.miniPlayerAlbumArt);
        miniPlayerSongTitle = findViewById(R.id.miniPlayerSongTitle);
        miniPlayerArtistName = findViewById(R.id.miniPlayerArtistName);
        miniPlayerPlayPauseBtn = findViewById(R.id.miniPlayerPlayPauseBtn);
        miniPlayerPrevBtn = findViewById(R.id.miniPlayerPrevBtn);
        miniPlayerNextBtn = findViewById(R.id.miniPlayerNextBtn);

        // ✔ FIXED — Correct way to get ApiService
        apiService = RetrofitClient.getApiService();
    }

    private void setupRecyclerViews() {

        // All Songs List
        songsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        songAdapter = new SongAdapter(filteredSongs, song -> {
            playerManager.setPlaylist(allSongs);
            playerManager.playSong(song);
        });
        songsRecyclerView.setAdapter(songAdapter);

        // Recently Played (Horizontal)
        recentlyPlayedRecycler.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        recentAdapter = new SongAdapter(new ArrayList<>(), song -> {
            playerManager.setPlaylist(allSongs);
            playerManager.playSong(song);
        });
        recentlyPlayedRecycler.setAdapter(recentAdapter);

        // Made For You (Horizontal)
        madeForYouRecycler.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        madeForYouAdapter = new SongAdapter(new ArrayList<>(), song -> {
            playerManager.setPlaylist(allSongs);
            playerManager.playSong(song);
        });
        madeForYouRecycler.setAdapter(madeForYouAdapter);
    }

    private void setupSearch() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSongs(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterSongs(String query) {
        filteredSongs.clear();

        if (query.isEmpty()) {
            filteredSongs.addAll(allSongs);
        } else {
            String lower = query.toLowerCase();

            for (Song song : allSongs) {
                if (song.getTitle().toLowerCase().contains(lower) ||
                        song.getArtist().toLowerCase().contains(lower) ||
                        song.getAlbum().toLowerCase().contains(lower)) {
                    filteredSongs.add(song);
                }
            }
        }

        songAdapter.notifyDataSetChanged();
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_home);
        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                return true;

            } else if (id == R.id.nav_search) {
                startActivity(new Intent(HomeActivity.this, SearchActivity.class));
                return true;

            } else if (id == R.id.nav_library) {
                startActivity(new Intent(HomeActivity.this, LikedSongsActivity.class));
                return true;

            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
                return true;
            }

            return false;

        });
    }

    private void setupMiniPlayer() {
        miniPlayerCard.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, PlayerActivity.class))
        );

        miniPlayerPlayPauseBtn.setOnClickListener(v -> playerManager.playPause());
        miniPlayerPrevBtn.setOnClickListener(v -> playerManager.playPrevious());
        miniPlayerNextBtn.setOnClickListener(v -> playerManager.playNext());
    }

    private void loadSongs() {
        Call<List<Song>> call = apiService.getAllSongs();
        call.enqueue(new Callback<List<Song>>() {
            @Override
            public void onResponse(Call<List<Song>> call, Response<List<Song>> response) {

                if (response.isSuccessful() && response.body() != null) {

                    allSongs = response.body();
                    filteredSongs.clear();
                    filteredSongs.addAll(allSongs);
                    songAdapter.notifyDataSetChanged();

                    // Recently Played & Made for You
                    int size = Math.min(allSongs.size(), 5);
                    recentAdapter.updateSongs(allSongs.subList(0, size));
                    madeForYouAdapter.updateSongs(allSongs.subList(0, size));

                    Log.d(TAG, "Loaded " + allSongs.size() + " songs");
                } else {
                    Toast.makeText(HomeActivity.this, "Failed to load songs", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Song>> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Failed to load songs", t);
            }
        });
    }

    @Override
    public void onSongChanged(Song song) {
        runOnUiThread(() -> {
            if (song != null) {

                miniPlayerCard.setVisibility(View.VISIBLE);
                miniPlayerSongTitle.setText(song.getTitle());
                miniPlayerArtistName.setText(song.getArtist());

                if (song.getCoverImageUrl() != null && !song.getCoverImageUrl().isEmpty()) {
                    Glide.with(this)
                            .load(song.getCoverImageUrl())
                            .placeholder(R.drawable.placeholder_album)
                            .error(R.drawable.error_album)
                            .into(miniPlayerAlbumArt);
                }
            }
        });
    }

    @Override
    public void onPlaybackStateChanged(boolean isPlaying) {
        runOnUiThread(() -> {
            miniPlayerPlayPauseBtn.setImageResource(
                    isPlaying ? R.drawable.ic_pause_circle : R.drawable.ic_play_circle
            );
        });
    }

    @Override
    public void onProgressUpdate(int currentPosition, int duration) {
        // Optional: update progress bar
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        progressHandler.removeCallbacksAndMessages(null);
    }
}
