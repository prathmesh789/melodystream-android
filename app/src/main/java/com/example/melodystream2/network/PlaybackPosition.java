package com.example.melodystream2.network;

public class PlaybackPosition {
    private int userId;
    private int mediaId;
    private int stoppedAt; // in seconds

    public PlaybackPosition(int userId, int mediaId, int stoppedAt) {
        this.userId = userId;
        this.mediaId = mediaId;
        this.stoppedAt = stoppedAt;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getMediaId() {
        return mediaId;
    }

    public void setMediaId(int mediaId) {
        this.mediaId = mediaId;
    }

    public int getStoppedAt() {
        return stoppedAt;
    }

    public void setStoppedAt(int stoppedAt) {
        this.stoppedAt = stoppedAt;
    }
}
