package com.example.melodystream2.network;

public class JamendoTrack {
    private String id;
    private String name;
    private String artist_name;
    private String album_name;
    private String audio; // url

    public JamendoTrack() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getArtist_name() { return artist_name; }
    public void setArtist_name(String artist_name) { this.artist_name = artist_name; }

    public String getAlbum_name() { return album_name; }
    public void setAlbum_name(String album_name) { this.album_name = album_name; }

    public String getAudio() { return audio; }
    public void setAudio(String audio) { this.audio = audio; }
}
