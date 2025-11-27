package project.kiet.playmusic.model;

public class Song {
    private final long trackId;
    private final String trackName;
    private final String artistName;
    private final String previewUrl;
    private final String artworkUrl100;

    public Song(long trackId, String trackName, String artistName, String previewUrl, String artworkUrl100) {
        this.trackId = trackId;
        this.trackName = trackName;
        this.artistName = artistName;
        this.previewUrl = previewUrl;
        this.artworkUrl100 = artworkUrl100;
    }

    public long getTrackId() {
        return trackId;
    }

    public String getTrackName() {
        return trackName;
    }

    public String getArtistName() {
        return artistName;
    }

    public String getPreviewUrl() {
        return previewUrl;
    }

    public String getArtworkUrl100() {
        return artworkUrl100;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Song song = (Song) o;
        return trackId == song.trackId;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(trackId);
    }
}
