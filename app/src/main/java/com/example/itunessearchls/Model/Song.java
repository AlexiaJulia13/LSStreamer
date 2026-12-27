package com.example.itunessearchls.Model;

import java.io.Serializable;
import java.util.Objects;

public class Song implements Serializable {
    private String wrapperType;
    private String kind;
    private long collectionId;
    private long trackId;
    private String artistName;
    private String collectionName;
    private String trackName;
    private String collectionCensoredName;
    private String trackCensoredName;
    private long collectionArtistId;
    private String collectionArtistViewUrl;
    private String collectionViewUrl;
    private String trackViewUrl;
    private String previewUrl;
    private String artworkUrl30;
    private String artworkUrl60;
    private String artworkUrl100;
    private double collectionPrice;
    private double trackPrice;
    private double trackRentalPrice;
    private double collectionHdPrice;
    private double trackHdPrice;
    private double trackHdRentalPrice;
    private String releaseDate;
    private String collectionExplicitness;
    private String trackExplicitness;
    private int discCount;
    private int discNumber;
    private int trackCount;
    private int trackNumber;
    private long trackTimeMillis;
    private String country;
    private String currency;
    private String primaryGenreName;
    private String contentAdvisoryRating;
    private String shortDescription;
    private String longDescription;
    private boolean hasITunesExtras;
    private boolean esFavorit;

    public Song(String wrapperType, String kind, long collectionId, long trackId,
                String artistName, String collectionName, String trackName,
                String collectionCensoredName, String trackCensoredName,
                long collectionArtistId, String collectionArtistViewUrl,
                String collectionViewUrl, String trackViewUrl, String previewUrl,
                String artworkUrl30, String artworkUrl60, String artworkUrl100,
                double collectionPrice, double trackPrice, double trackRentalPrice,
                double collectionHdPrice, double trackHdPrice, double trackHdRentalPrice,
                String releaseDate, String collectionExplicitness, String trackExplicitness,
                int discCount, int discNumber, int trackCount, int trackNumber,
                long trackTimeMillis, String country, String currency,
                String primaryGenreName, String contentAdvisoryRating,
                String shortDescription, String longDescription, boolean hasITunesExtras) {
        this.wrapperType = wrapperType;
        this.kind = kind;
        this.collectionId = collectionId;
        this.trackId = trackId;
        this.artistName = artistName;
        this.collectionName = collectionName;
        this.trackName = trackName;
        this.collectionCensoredName = collectionCensoredName;
        this.trackCensoredName = trackCensoredName;
        this.collectionArtistId = collectionArtistId;
        this.collectionArtistViewUrl = collectionArtistViewUrl;
        this.collectionViewUrl = collectionViewUrl;
        this.trackViewUrl = trackViewUrl;
        this.previewUrl = previewUrl;
        this.artworkUrl30 = artworkUrl30;
        this.artworkUrl60 = artworkUrl60;
        this.artworkUrl100 = artworkUrl100;
        this.collectionPrice = collectionPrice;
        this.trackPrice = trackPrice;
        this.trackRentalPrice = trackRentalPrice;
        this.collectionHdPrice = collectionHdPrice;
        this.trackHdPrice = trackHdPrice;
        this.trackHdRentalPrice = trackHdRentalPrice;
        this.releaseDate = releaseDate;
        this.collectionExplicitness = collectionExplicitness;
        this.trackExplicitness = trackExplicitness;
        this.discCount = discCount;
        this.discNumber = discNumber;
        this.trackCount = trackCount;
        this.trackNumber = trackNumber;
        this.trackTimeMillis = trackTimeMillis;
        this.country = country;
        this.currency = currency;
        this.primaryGenreName = primaryGenreName;
        this.contentAdvisoryRating = contentAdvisoryRating;
        this.shortDescription = shortDescription;
        this.longDescription = longDescription;
        this.hasITunesExtras = hasITunesExtras;
        this.esFavorit = false;
    }

    // Constructor for songs loaded from SQLite favorites
    public Song(long trackId, String artistName, String collectionName, String trackName,
                String primaryGenreName, String previewUrl, String artworkUrl100,
                double trackPrice, String releaseDate) {
        this.trackId = trackId;
        this.artistName = artistName;
        this.collectionName = collectionName;
        this.trackName = trackName;
        this.previewUrl = previewUrl;
        this.artworkUrl100 = artworkUrl100;
        this.trackPrice = trackPrice;
        this.releaseDate = releaseDate;
        this.primaryGenreName = primaryGenreName;
        this.esFavorit = true;
    }

    // Getters
    public String getWrapperType() { return wrapperType; }
    public String getKind() { return kind; }
    public long getCollectionId() { return collectionId; }
    public long getTrackId() { return trackId; }
    public String getArtistName() { return artistName; }
    public String getCollectionName() { return collectionName; }
    public String getTrackName() { return trackName; }
    public String getCollectionCensoredName() { return collectionCensoredName; }
    public String getTrackCensoredName() { return trackCensoredName; }
    public long getCollectionArtistId() { return collectionArtistId; }
    public String getCollectionArtistViewUrl() { return collectionArtistViewUrl; }
    public String getCollectionViewUrl() { return collectionViewUrl; }
    public String getTrackViewUrl() { return trackViewUrl; }
    public String getPreviewUrl() { return previewUrl; }
    public String getArtworkUrl30() { return artworkUrl30; }
    public String getArtworkUrl60() { return artworkUrl60; }
    public String getArtworkUrl100() { return artworkUrl100; }
    public double getCollectionPrice() { return collectionPrice; }
    public double getTrackPrice() { return trackPrice; }
    public double getTrackRentalPrice() { return trackRentalPrice; }
    public double getCollectionHdPrice() { return collectionHdPrice; }
    public double getTrackHdPrice() { return trackHdPrice; }
    public double getTrackHdRentalPrice() { return trackHdRentalPrice; }
    public String getReleaseDate() { return releaseDate; }
    public String getCollectionExplicitness() { return collectionExplicitness; }
    public String getTrackExplicitness() { return trackExplicitness; }
    public int getDiscCount() { return discCount; }
    public int getDiscNumber() { return discNumber; }
    public int getTrackCount() { return trackCount; }
    public int getTrackNumber() { return trackNumber; }
    public long getTrackTimeMillis() { return trackTimeMillis; }
    public String getCountry() { return country; }
    public String getCurrency() { return currency; }
    public String getPrimaryGenreName() { return primaryGenreName; }
    public String getContentAdvisoryRating() { return contentAdvisoryRating; }
    public String getShortDescription() { return shortDescription; }
    public String getLongDescription() { return longDescription; }
    public boolean hasITunesExtras() { return hasITunesExtras; }
    public boolean getEsFavorit(){ return esFavorit; }

    // Toggle favorite state
    public void switchEsFavorit() { esFavorit = !esFavorit; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Song)) return false;
        Song song = (Song) o;
        return trackId == song.trackId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(trackId);
    }
}

