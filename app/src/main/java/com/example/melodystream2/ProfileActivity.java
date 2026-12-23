package com.example.melodystream2;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class ProfileActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int PERMISSION_REQUEST_CODE = 100;

    private ImageView profileImage;
    private ImageButton editProfilePicBtn, backButton, settingsButton;
    private TextView userName, userEmail;
    private MaterialButton editProfileBtn, logoutBtn;
    private MaterialCardView uploadImageCard, downloadMusicCard, historyCard, likedMusicCard;
    private MaterialCardView helpSupportCard, privacyPolicyCard;
    private BottomNavigationView bottomNavigation;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefs = getSharedPreferences("MelodyStream", MODE_PRIVATE);

        initializeViews();
        loadUserData();
        setupClickListeners();
        setupBottomNavigation();
    }

    private void initializeViews() {
        profileImage = findViewById(R.id.profileImage);
        editProfilePicBtn = findViewById(R.id.editProfilePicBtn);
        backButton = findViewById(R.id.backButton);
        settingsButton = findViewById(R.id.settingsButton);
        userName = findViewById(R.id.userName);
        userEmail = findViewById(R.id.userEmail);
        editProfileBtn = findViewById(R.id.editProfileBtn);
        logoutBtn = findViewById(R.id.logoutBtn);

        uploadImageCard = findViewById(R.id.uploadImageCard);
        downloadMusicCard = findViewById(R.id.downloadMusicCard);
        historyCard = findViewById(R.id.historyCard);
        likedMusicCard = findViewById(R.id.likedMusicCard);
        helpSupportCard = findViewById(R.id.helpSupportCard);
        privacyPolicyCard = findViewById(R.id.privacyPolicyCard);

        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void loadUserData() {
        String name = prefs.getString("name", "User Name");
        String email = prefs.getString("email", "user@example.com");
        String profileImageUrl = prefs.getString("profileImageUrl", "");

        userName.setText(name);
        userEmail.setText(email);

        if (!profileImageUrl.isEmpty()) {
            Glide.with(this)
                    .load(profileImageUrl)
                    .placeholder(R.drawable.ic_profile)
                    .into(profileImage);
        }
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());

        editProfilePicBtn.setOnClickListener(v -> openImagePicker());

        uploadImageCard.setOnClickListener(v -> openImagePicker());

        downloadMusicCard.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, DownloadedMusicActivity.class);
            startActivity(intent);
        });

        historyCard.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        likedMusicCard.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, LikedSongsActivity.class);
            startActivity(intent);
        });

        helpSupportCard.setOnClickListener(v -> {
            Toast.makeText(this, "Help & Support", Toast.LENGTH_SHORT).show();
        });

        privacyPolicyCard.setOnClickListener(v -> {
            Toast.makeText(this, "Privacy Policy", Toast.LENGTH_SHORT).show();
        });

        editProfileBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ProfileSetupActivity.class);
            startActivity(intent);
        });

        logoutBtn.setOnClickListener(v -> showLogoutDialog());
    }

    private void openImagePicker() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        } else {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                profileImage.setImageURI(imageUri);

                // Save image URI
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("profileImageUrl", imageUri.toString());
                editor.apply();

                Toast.makeText(this, "Profile picture updated", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> logout())
                .setNegativeButton("No", null)
                .show();
    }

    private void logout() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_profile);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(ProfileActivity.this, HomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_search) {
                startActivity(new Intent(ProfileActivity.this, SearchActivity.class));
                return true;
            } else if (itemId == R.id.nav_library) {
                startActivity(new Intent(ProfileActivity.this, LikedSongsActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                return true;
            }

            return false;
        });
    }
}
