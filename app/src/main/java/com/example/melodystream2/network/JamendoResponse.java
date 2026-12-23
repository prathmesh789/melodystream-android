package com.example.melodystream2.network;

import com.example.melodystream2.network.JamendoTrack;

import java.util.List;

public class JamendoResponse {
    private List<JamendoTrack> results;
    private int headers;

    public JamendoResponse() {}

    public List<JamendoTrack> getResults() {
        return results;
    }

    public void setResults(List<JamendoTrack> results) {
        this.results = results;
    }

    public int getHeaders() {
        return headers;
    }

    public void setHeaders(int headers) {
        this.headers = headers;
    }
}
