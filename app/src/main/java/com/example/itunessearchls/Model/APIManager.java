package com.example.itunessearchls.Model;

import android.content.Context;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class APIManager {
    private static final String TAG = "APIManager";
    private static final String BASE_SEARCH_URL = "https://itunes.apple.com/search";
    private static final String BASE_LOOKUP_URL = "https://itunes.apple.com/lookup";

    private static RequestQueue sharedRequestQueue;
    private final RequestQueue requestQueue;

    public APIManager(Context context) {
        this.requestQueue = getRequestQueue(context);
    }

    private static synchronized RequestQueue getRequestQueue(Context context) {
        if (sharedRequestQueue == null) {
            sharedRequestQueue = Volley.newRequestQueue(context.getApplicationContext());
        }
        return sharedRequestQueue;
    }

    public void makeSongRequest(String searchTerm, int limit, int offset, boolean isPagination, OnSongResponseListener listener) {
        try {
            String url = BASE_SEARCH_URL + "?term=" + URLEncoder.encode(searchTerm, "UTF-8")
                    + "&media=music&entity=song&limit=" + limit + "&offset=" + offset;
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.GET, url, null,
                    response -> listener.onResponseSong(response, isPagination),
                    error -> Log.e(TAG, "Error fetching songs: " + error)
            );
            requestQueue.add(jsonObjectRequest);
        } catch (UnsupportedEncodingException e) {
            Log.e(TAG, "Failed to encode song search query", e);
        }
    }

    public void makeAlbumRequest(String searchTerm, int limit, int offset, boolean isPagination, OnAlbumResponseListener listener) {
        try {
            String url = BASE_SEARCH_URL + "?term=" + URLEncoder.encode(searchTerm, "UTF-8")
                    + "&media=music&entity=album&limit=" + limit + "&offset=" + offset;
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.GET, url, null,
                    response -> listener.onResponseAlbum(response, isPagination),
                    error -> Log.e(TAG, "Error fetching albums: " + error)
            );
            requestQueue.add(jsonObjectRequest);
        } catch (UnsupportedEncodingException e) {
            Log.e(TAG, "Failed to encode album search query", e);
        }
    }

    public void makeSongsFromAlbumRequest(long albumId, OnResponseSongAlbum listener) {
        try {
            String url = BASE_LOOKUP_URL + "?id=" + URLEncoder.encode(String.valueOf(albumId), "UTF-8") + "&entity=song";
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.GET, url, null,
                    listener::onResponseSongAlbum,
                    error -> Log.e(TAG, "Error fetching album tracks: " + error)
            );
            requestQueue.add(jsonObjectRequest);
        } catch (UnsupportedEncodingException e) {
            Log.e(TAG, "Failed to encode album lookup id", e);
        }
    }

    public interface OnSongResponseListener {
        void onResponseSong(JSONObject response, boolean isPagination);
    }

    public interface OnAlbumResponseListener {
        void onResponseAlbum(JSONObject response, boolean isPagination);
    }

    public interface OnResponseSongAlbum {
        void onResponseSongAlbum(JSONObject response);
    }
}
