# MelodyStream — Android Client

Android (Java) music streaming app built as an **MCA Academic Project**. Connects to the [melodystream-backend](https://github.com/prathmesh789/melodystream-backend) Spring Boot + MySQL REST API.

## Tech Stack
- **Language & Platform:** Java 11, Android SDK (`minSdk 24`, `targetSdk 36`)
- **Networking:** Retrofit, Gson, OkHttp (`HttpLoggingInterceptor`)
- **Media & Images:** Android `MediaPlayer` (`prepareAsync`), Glide
- **UI Components:** Material Components (`BottomNavigationView`, `MaterialCardView`), `RecyclerView`, `SeekBar`

## Key Features
- **Passwordless Email OTP Login:** Email validation, OTP verification, and a 30-second resend countdown (`CountDownTimer`).
- **Home & Live Search:** Vertical and horizontal song lists with instant search filtering by title, artist, album, and genre.
- **Audio Streaming & Player:** Thread-safe Singleton `MusicPlayerManager` with async buffering, playlist next/previous looping, `SeekBar` scrubbing, persistent mini-player, and full-screen player synced via `PlayerListener`.
- **Library & Profile Screens:** Dedicated activities for Liked Songs, Listening History, Downloaded Music, and User Profile.

## Setup
1. Start the companion backend: [melodystream-backend](https://github.com/prathmesh789/melodystream-backend).
2. Open this folder in **Android Studio**.
3. Update `BASE_URL` in `app/src/main/java/com/example/melodystream2/network/RetrofitClient.java` to your backend server IP/port (e.g., `http://10.0.2.2:8080/` for the Android Emulator).
4. Sync Gradle and run the app.
