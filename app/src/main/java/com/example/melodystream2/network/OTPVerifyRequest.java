package com.example.melodystream2.network;

import com.google.gson.annotations.SerializedName;

/**
 * Client DTO that matches backend VerifyOTPRequest:
 * { "email": "...", "otpCode": "..." }
 */
public class OTPVerifyRequest {

    @SerializedName("email")
    private String email;

    // MUST match backend field name "otpCode"
    @SerializedName("otpCode")
    private String otpCode;

    public OTPVerifyRequest() { }

    public OTPVerifyRequest(String email, String otpCode) {
        this.email = email;
        this.otpCode = otpCode;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getOtpCode() { return otpCode; }
    public void setOtpCode(String otpCode) { this.otpCode = otpCode; }

    // optional convenience factory
    @SuppressWarnings("unused")
    public static OTPVerifyRequest fromOtp(String email, String otp) {
        return new OTPVerifyRequest(email, otp);
    }
}
