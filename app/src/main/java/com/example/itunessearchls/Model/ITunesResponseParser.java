package com.example.itunessearchls.Model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class ITunesResponseParser {

    private ITunesResponseParser() {
    }

    public static ArrayList<Song> parseSongs(JSONObject response, List<Song> existingSongs, boolean tracksOnly) throws JSONException {
        JSONArray results = response.getJSONArray("results");
        ArrayList<Song> newSongs = new ArrayList<>();

        for (int i = 0; i < results.length(); i++) {
            JSONObject obj = results.getJSONObject(i);
            if (tracksOnly && !"track".equals(obj.optString("wrapperType"))) {
                continue;
            }
            Song song = parseSong(obj);
            if ((existingSongs == null || !existingSongs.contains(song)) && !newSongs.contains(song)) {
                newSongs.add(song);
            }
        }
        return newSongs;
    }

    public static ArrayList<Album> parseAlbums(JSONObject response, List<Album> existingAlbums) throws JSONException {
        JSONArray results = response.getJSONArray("results");
        ArrayList<Album> newAlbums = new ArrayList<>();

        for (int i = 0; i < results.length(); i++) {
            JSONObject obj = results.getJSONObject(i);
            Album album = parseAlbum(obj);
            if ((existingAlbums == null || !existingAlbums.contains(album)) && !newAlbums.contains(album)) {
                newAlbums.add(album);
            }
        }
        return newAlbums;
    }

    private static Song parseSong(JSONObject obj) {
        return new Song(
                obj.optString("wrapperType"),
                obj.optString("kind"),
                obj.optLong("collectionId"),
                obj.optLong("trackId"),
                obj.optString("artistName"),
                obj.optString("collectionName"),
                obj.optString("trackName"),
                obj.optString("collectionCensoredName"),
                obj.optString("trackCensoredName"),
                obj.optLong("collectionArtistId"),
                obj.optString("collectionArtistViewUrl"),
                obj.optString("collectionViewUrl"),
                obj.optString("trackViewUrl"),
                obj.optString("previewUrl"),
                obj.optString("artworkUrl30"),
                obj.optString("artworkUrl60"),
                obj.optString("artworkUrl100"),
                obj.optDouble("collectionPrice"),
                obj.optDouble("trackPrice"),
                obj.optDouble("trackRentalPrice"),
                obj.optDouble("collectionHdPrice"),
                obj.optDouble("trackHdPrice"),
                obj.optDouble("trackHdRentalPrice"),
                obj.optString("releaseDate"),
                obj.optString("collectionExplicitness"),
                obj.optString("trackExplicitness"),
                obj.optInt("discCount"),
                obj.optInt("discNumber"),
                obj.optInt("trackCount"),
                obj.optInt("trackNumber"),
                obj.optLong("trackTimeMillis"),
                obj.optString("country"),
                obj.optString("currency"),
                obj.optString("primaryGenreName"),
                obj.optString("contentAdvisoryRating"),
                obj.optString("shortDescription"),
                obj.optString("longDescription"),
                obj.optBoolean("hasITunesExtras")
        );
    }

    private static Album parseAlbum(JSONObject obj) {
        return new Album(
                obj.optString("wrapperType"),
                obj.optString("collectionType"),
                obj.optLong("artistId"),
                obj.optLong("collectionId"),
                obj.optLong("amgArtistId"),
                obj.optString("artistName"),
                obj.optString("collectionName"),
                obj.optString("collectionCensoredName"),
                obj.optString("artistViewUrl"),
                obj.optString("collectionViewUrl"),
                obj.optString("artworkUrl60"),
                obj.optDouble("collectionPrice"),
                obj.optString("artworkUrl100"),
                obj.optString("collectionExplicitness"),
                obj.optInt("trackCount"),
                obj.optString("copyright"),
                obj.optString("country"),
                obj.optString("currency"),
                obj.optString("primaryGenreName"),
                obj.optString("releaseDate")
        );
    }
}
