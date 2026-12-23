package com.example.melodystream2;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.melodystream2.network.ApiResponse;
import com.example.melodystream2.network.ApiService;
import com.example.melodystream2.network.EmailRequest;
import com.example.melodystream2.network.OTPVerifyRequest;
import com.example.melodystream2.network.RetrofitClient;
import com.example.melodystream2.models.UserResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OTPVerifyActivity extends AppCompatActivity {

    private static final String TAG = "OTPVerifyActivity";

    private EditText otpInput;
    private Button verifyBtn;
    private Button resendBtn;
    private ProgressBar progressBar;
    private TextView emailText, timerText;

    private String email;
    private ApiService apiService;
    private CountDownTimer countDownTimer;
    private static final long RESEND_INTERVAL_MS = 30_000L; // 30s

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verify);

        otpInput = findViewById(R.id.otpInput);
        verifyBtn = findViewById(R.id.verifyBtn);
        resendBtn = findViewById(R.id.resendBtn);
        progressBar = findViewById(R.id.progressBar);
        emailText = findViewById(R.id.emailText);
        timerText = findViewById(R.id.timerText);

        apiService = RetrofitClient.getApiService();

        // Get email from intent
        if (getIntent() != null && getIntent().hasExtra("email")) {
            email = getIntent().getStringExtra("email");
            emailText.setText(email);
        } else {
            email = null;
            emailText.setText("unknown");
            Log.w(TAG, "No email passed to OTPVerifyActivity");
        }

        // Initially disable verify/resend appropriately
        verifyBtn.setEnabled(false);
        resendBtn.setEnabled(false);
        timerText.setVisibility(View.GONE);

        // Start resend countdown (for first send) only if needed.
        // If you want to allow immediate resend, skip startResendCountdown() here.
        startResendCountdown();

        // OTP input watcher: enable verify when length >= 4/6
        otpInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String otp = s.toString().trim();
                // adjust required length to your backend (6 or 4)
                boolean valid = otp.length() >= 4;
                verifyBtn.setEnabled(valid);
                if (valid && otp.length() >= 4) {
                    // allow IME action "Done" to trigger verify
                    otpInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
                }
            }
        });

        verifyBtn.setOnClickListener(v -> {
            String otp = otpInput.getText().toString().trim();
            if (otp.length() < 4) {
                otpInput.setError("Enter valid OTP");
                return;
            }
            performVerifyOtp(otp);
        });

        resendBtn.setOnClickListener(v -> {
            if (email == null || email.isEmpty()) {
                Toast.makeText(this, "No email provided to resend OTP", Toast.LENGTH_SHORT).show();
                return;
            }
            sendOtp(email);
        });
    }

    private void performVerifyOtp(String otp) {
        progressBar.setVisibility(View.VISIBLE);
        verifyBtn.setEnabled(false);

        OTPVerifyRequest request = new OTPVerifyRequest(email, otp);
        Log.d(TAG, "Verifying OTP for: " + email);

        apiService.verifyOTP(request).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                progressBar.setVisibility(View.GONE);
                verifyBtn.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    UserResponse user = response.body();
                    Toast.makeText(OTPVerifyActivity.this, "Verified. Welcome " + user.getName(), Toast.LENGTH_SHORT).show();

                    // TODO: save user session in SharedPreferences if needed

                    Intent i = new Intent(OTPVerifyActivity.this, HomeActivity.class);
                    startActivity(i);
                    finish();
                } else {
                    // Try to get message from ApiResponse if backend returns it
                    String msg = "OTP verification failed";
                    try {
                        ApiResponse errorBody = null;
                        // response.errorBody() parsing omitted for brevity
                        Log.w(TAG, "verifyOTP not successful: code=" + response.code());
                    } catch (Exception ex) {
                        Log.e(TAG, "Error parsing verify response", ex);
                    }
                    Toast.makeText(OTPVerifyActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                verifyBtn.setEnabled(true);
                Log.e(TAG, "verifyOTP onFailure", t);
                Toast.makeText(OTPVerifyActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void sendOtp(String emailToSend) {
        progressBar.setVisibility(View.VISIBLE);
        resendBtn.setEnabled(false);

        EmailRequest req = new EmailRequest(emailToSend);
        Log.d(TAG, "Resending OTP to: " + emailToSend);

        apiService.sendOTP(req).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(OTPVerifyActivity.this, "OTP resent", Toast.LENGTH_SHORT).show();
                    startResendCountdown();
                } else {
                    resendBtn.setEnabled(true);
                    Toast.makeText(OTPVerifyActivity.this, "Failed to resend OTP", Toast.LENGTH_SHORT).show();
                    Log.w(TAG, "sendOTP not successful: code=" + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                resendBtn.setEnabled(true);
                Log.e(TAG, "sendOTP onFailure", t);
                Toast.makeText(OTPVerifyActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void startResendCountdown() {
        timerText.setVisibility(View.VISIBLE);
        resendBtn.setEnabled(false);

        // Cancel existing if running
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(RESEND_INTERVAL_MS, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000L;
                timerText.setText("Resend OTP in " + seconds + "s");
            }

            @Override
            public void onFinish() {
                timerText.setVisibility(View.GONE);
                resendBtn.setEnabled(true);
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}
