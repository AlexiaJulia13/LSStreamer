package com.example.itunessearchls.Model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;

public class FavSongsManager {
    private static final String TAG = "FavSongsManager";

    public static final String TABLE_FAV_MUSIC = "favMusic";
    public static final String TRACK_ID = "track_id";
    public static final String TRACK_NAME = "track_name";
    public static final String TRACK_PRICE = "track_price";
    public static final String TRACK_ARTIST = "track_artist";
    public static final String TRACK_RELEASE_DATE = "track_release_date";
    public static final String TRACK_ALBUM = "track_album";
    public static final String TRACK_GENRE = "track_genre";
    public static final String TRACK_COVER_URL = "track_cover";
    public static final String TRACK_PREVIEW_URL = "track_preview";
    public static final String CREATE_FAV_MUSIC_TABLE =
            "CREATE TABLE " + TABLE_FAV_MUSIC + " (" +
                    TRACK_ID + " INTEGER PRIMARY KEY, " +
                    TRACK_NAME + " TEXT, " +
                    TRACK_PRICE + " REAL, " +
                    TRACK_ARTIST + " TEXT, " +
                    TRACK_RELEASE_DATE + " TEXT, " +
                    TRACK_ALBUM + " TEXT, " +
                    TRACK_GENRE + " TEXT, " +
                    TRACK_COVER_URL + " TEXT, " +
                    TRACK_PREVIEW_URL + " TEXT);";

    private final DBConnector dbConnector;
    private SQLiteDatabase database;

    public FavSongsManager(Context context) {
        dbConnector = new DBConnector(context.getApplicationContext());
        this.open();
    }

    public FavSongsManager open() throws SQLException {
        if (database == null || !database.isOpen()) {
            database = dbConnector.getWritableDatabase();
        }
        return this;
    }

    public void close() {
        if (database != null && database.isOpen()) {
            database.close();
        }
    }

    public void addFavSong(Song song) {
        open();
        ContentValues contentValues = new ContentValues();
        contentValues.put(TRACK_ID, song.getTrackId());
        contentValues.put(TRACK_NAME, song.getTrackName());
        contentValues.put(TRACK_PRICE, song.getTrackPrice());
        contentValues.put(TRACK_ARTIST, song.getArtistName());
        contentValues.put(TRACK_RELEASE_DATE, song.getReleaseDate());
        contentValues.put(TRACK_ALBUM, song.getCollectionName());
        contentValues.put(TRACK_GENRE, song.getPrimaryGenreName());
        contentValues.put(TRACK_COVER_URL, song.getArtworkUrl100());
        contentValues.put(TRACK_PREVIEW_URL, song.getPreviewUrl());

        try {
            database.insertOrThrow(TABLE_FAV_MUSIC, null, contentValues);
        } catch (SQLException e) {
            Log.w(TAG, "Song already exists in favorites: " + song.getTrackId());
        }
    }

    public void eliminateFavSong(long trackId) {
        open();
        database.delete(TABLE_FAV_MUSIC, TRACK_ID + " = ?", new String[]{String.valueOf(trackId)});
    }

    public ArrayList<Song> getUserFavSongs() {
        open();
        ArrayList<Song> favSongList = new ArrayList<>();
        try (Cursor cursor = database.rawQuery("SELECT * FROM " + TABLE_FAV_MUSIC, null)) {
            if (cursor.moveToFirst()) {
                do {
                    long trackId = cursor.getLong(cursor.getColumnIndexOrThrow(TRACK_ID));
                    String trackName = cursor.getString(cursor.getColumnIndexOrThrow(TRACK_NAME));
                    double trackPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(TRACK_PRICE));
                    String artistName = cursor.getString(cursor.getColumnIndexOrThrow(TRACK_ARTIST));
                    String releaseDate = cursor.getString(cursor.getColumnIndexOrThrow(TRACK_RELEASE_DATE));
                    String collectionName = cursor.getString(cursor.getColumnIndexOrThrow(TRACK_ALBUM));
                    String trackGenre = cursor.getString(cursor.getColumnIndexOrThrow(TRACK_GENRE));
                    String coverUrl = cursor.getString(cursor.getColumnIndexOrThrow(TRACK_COVER_URL));
                    String previewUrl = cursor.getString(cursor.getColumnIndexOrThrow(TRACK_PREVIEW_URL));
                    favSongList.add(new Song(trackId, artistName, collectionName, trackName,
                            trackGenre, previewUrl, coverUrl, trackPrice, releaseDate));
                } while (cursor.moveToNext());
            }
        }
        return favSongList;
    }

    public boolean isSongAFavourite(long trackId) {
        open();
        try (Cursor cursor = database.rawQuery(
                "SELECT 1 FROM " + TABLE_FAV_MUSIC + " WHERE " + TRACK_ID + " = ? LIMIT 1",
                new String[]{String.valueOf(trackId)})) {
            return cursor.moveToFirst();
        }
    }
}
