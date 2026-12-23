package com.example.melodystream2;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.melodystream2.network.ApiResponse;
import com.example.melodystream2.network.ApiService;
import com.example.melodystream2.network.EmailRequest;
import com.example.melodystream2.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput;
    private Button emailLoginBtn;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.emailInput);
        emailLoginBtn = findViewById(R.id.emailLoginBtn);
        progressBar = findViewById(R.id.progressBar);

        if (emailInput == null || emailLoginBtn == null || progressBar == null) {
            Toast.makeText(this, "Layout views missing: check activity_login.xml IDs", Toast.LENGTH_LONG).show();
            return;
        }

        emailLoginBtn.setOnClickListener(v -> {
            String email = emailInput.getText() == null ? "" : emailInput.getText().toString().trim();
            if (TextUtils.isEmpty(email)) {
                emailInput.setError("Enter email");
                emailInput.requestFocus();
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailInput.setError("Enter a valid email");
                emailInput.requestFocus();
                return;
            }
            sendOtp(email);
        });
    }

    private void sendOtp(String email) {
        progressBar.setVisibility(View.VISIBLE);
        emailLoginBtn.setEnabled(false);

        ApiService api = RetrofitClient.getApiService();
        EmailRequest req = new EmailRequest(email);

        api.sendOTP(req).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);
                emailLoginBtn.setEnabled(true);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Intent intent = new Intent(LoginActivity.this, OTPVerifyActivity.class);
                    intent.putExtra("email", email);
                    startActivity(intent);
                    // optionally finish(); to prevent returning to login
                } else {
                    String message = "Failed to send OTP";
                    if (response.body() != null && response.body().getMessage() != null) {
                        message = response.body().getMessage();
                    } else if (response.errorBody() != null) {
                        message = "Server error: " + response.code();
                    }
                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                emailLoginBtn.setEnabled(true);
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
