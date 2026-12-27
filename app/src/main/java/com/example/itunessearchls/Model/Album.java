package com.example.itunessearchls.Model;

import java.io.Serializable;
import java.util.Objects;

public class Album implements Serializable {
    private String wrapperType;
    private String collectionType;
    private long artistId;
    private long collectionId;
    private long amgArtistId;
    private String artistName;
    private String collectionName;
    private String collectionCensoredName;
    private String artistViewUrl;
    private String collectionViewUrl;
    private String artworkUrl60;
    private String artworkUrl100;
    private Double collectionPrice;
    private String collectionExplicitness;
    private int trackCount;
    private String copyright;
    private String country;
    private String currency;
    private String releaseDate;
    private String primaryGenreName;

    public Album(String wrapperType, String collectionType, long artistId, long collectionId, long amgArtistId, String artistName, String collectionName, String collectionCensoredName, String artistViewUrl, String collectionViewUrl, String artworkUrl60, Double collectionPrice, String artworkUrl100, String collectionExplicitness, int trackCount, String copyright, String country, String currency, String primaryGenreName, String releaseDate) {
        this.wrapperType = wrapperType;
        this.collectionType = collectionType;
        this.artistId = artistId;
        this.amgArtistId = amgArtistId;
        this.collectionId = collectionId;
        this.artistName = artistName;
        this.collectionName = collectionName;
        this.collectionCensoredName = collectionCensoredName;
        this.artistViewUrl = artistViewUrl;
        this.collectionViewUrl = collectionViewUrl;
        this.artworkUrl60 = artworkUrl60;
        this.collectionPrice = collectionPrice;
        this.artworkUrl100 = artworkUrl100;
        this.collectionExplicitness = collectionExplicitness;
        this.trackCount = trackCount;
        this.copyright = copyright;
        this.country = country;
        this.currency = currency;
        this.primaryGenreName = primaryGenreName;
        this.releaseDate = releaseDate;
    }

    public String getWrapperType() {
        return wrapperType;
    }

    public String getCollectionType() {
        return collectionType;
    }

    public long getArtistId() {
        return artistId;
    }

    public long getCollectionId() {
        return collectionId;
    }

    public long getAmgArtistId() {
        return amgArtistId;
    }

    public String getArtistName() {
        return artistName;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public String getCollectionCensoredName() {
        return collectionCensoredName;
    }

    public String getCollectionViewUrl() {
        return collectionViewUrl;
    }

    public String getArtistViewUrl() {
        return artistViewUrl;
    }

    public String getArtworkUrl60() {
        return artworkUrl60;
    }

    public String getArtworkUrl100() {
        return artworkUrl100;
    }

    public Double getCollectionPrice() {
        return collectionPrice;
    }

    public int getTrackCount() {
        return trackCount;
    }

    public String getCollectionExplicitness() {
        return collectionExplicitness;
    }

    public String getCopyright() {
        return copyright;
    }

    public String getCountry() {
        return country;
    }

    public String getCurrency() {
        return currency;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public String getPrimaryGenreName() {
        return primaryGenreName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Album)) return false;
        Album album = (Album) o;
        return collectionId == album.collectionId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(collectionId);
    }
}
