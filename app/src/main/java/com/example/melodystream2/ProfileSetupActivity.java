package com.example.melodystream2;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileSetupActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText etName;
    private ImageView ivProfilePic;
    private Button btnUploadPhoto, btnSkip, btnSave;
    private Uri selectedImageUri;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_setup);

        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

        // Initialize views
        etName = findViewById(R.id.etName);
        ivProfilePic = findViewById(R.id.ivProfilePic);
        btnUploadPhoto = findViewById(R.id.btnUploadPhoto);
        btnSkip = findViewById(R.id.btnSkip);
        btnSave = findViewById(R.id.btnSave);

        // Upload Photo
        btnUploadPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        });

        // Skip
        btnSkip.setOnClickListener(v -> {
            navigateToHome();
        });

        // Save
        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save name to SharedPreferences
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("userName", name);
            if (selectedImageUri != null) {
                editor.putString("userProfilePic", selectedImageUri.toString());
            }
            editor.apply();

            // TODO: Upload profile data to backend if needed
            Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
            navigateToHome();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            ivProfilePic.setImageURI(selectedImageUri);
        }
    }

    private void navigateToHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}
