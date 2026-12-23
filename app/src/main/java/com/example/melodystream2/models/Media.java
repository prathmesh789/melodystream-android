package com.example.melodystream2.models;


public class Media {
    private int mediaId;
    private String title;
    private String artist;
    private String type; // "AUDIO" or "VIDEO"
    private String s3Url;
    private String thumbnailUrl;
    private int duration; // in seconds

    // Constructor
    public Media(int mediaId, String title, String artist, String type,
                 String s3Url, String thumbnailUrl, int duration) {
        this.mediaId = mediaId;
        this.title = title;
        this.artist = artist;
        this.type = type;
        this.s3Url = s3Url;
        this.thumbnailUrl = thumbnailUrl;
        this.duration = duration;
    }

    // Getters and Setters
    public int getMediaId() { return mediaId; }
    public void setMediaId(int mediaId) { this.mediaId = mediaId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getS3Url() { return s3Url; }
    public void setS3Url(String s3Url) { this.s3Url = s3Url; }

    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }
}
