package com.example.itunessearchls.Model;


import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


public class DBConnector extends SQLiteOpenHelper {

    private static final String NAME_DATABASE = "userDatabase";
    private static final int DB_VERSION = 2;

    public DBConnector(Context context) {
        super(context,NAME_DATABASE , null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(FavSongsManager.CREATE_FAV_MUSIC_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + FavSongsManager.TABLE_FAV_MUSIC);
        onCreate(db);
    }
}

