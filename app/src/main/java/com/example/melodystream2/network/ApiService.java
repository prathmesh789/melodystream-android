package com.example.melodystream2.network;

import com.example.melodystream2.models.Song;
import com.example.melodystream2.models.UserResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // Auth
    @POST("/api/auth/send-otp")
    Call<ApiResponse> sendOTP(@Body EmailRequest emailRequest);

    @POST("/api/auth/verify-otp")
    Call<UserResponse> verifyOTP(@Body OTPVerifyRequest otpVerifyRequest);

    // Songs
    @GET("/api/songs")
    Call<List<Song>> getAllSongs();

    @GET("/api/songs/{id}")
    Call<Song> getSongById(@Path("id") Long id);

    // Liked songs for current user
    @GET("/api/songs/liked")
    Call<List<Song>> getLikedSongs();

    // Listening history for current user
    @GET("/api/songs/history")
    Call<List<Song>> getListeningHistory();

    // Download songs
    @GET("/api/songs/downloaded")
    Call<List<Song>> getDownloadedSongs();

    // Jamendo / search
    @GET("/api/jamendo/search")
    Call<JamendoResponse> searchJamendo(@Query("q") String query);
}
