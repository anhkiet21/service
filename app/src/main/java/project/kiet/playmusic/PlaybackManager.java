package project.kiet.playmusic;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import project.kiet.playmusic.model.Song;

public class PlaybackManager {
    private static final PlaybackManager INSTANCE = new PlaybackManager();
    
    private final List<Song> playlist = new ArrayList<>();
    private int currentIndex = 0;
    private Song currentSong = null;

    private PlaybackManager() {
    }

    public static PlaybackManager getInstance() {
        return INSTANCE;
    }

    public void setPlaylist(List<Song> songs, int startIndex) {
        playlist.clear();
        playlist.addAll(songs);
        currentIndex = Math.max(0, Math.min(startIndex, playlist.size() - 1));
        currentSong = playlist.isEmpty() ? null : playlist.get(currentIndex);
    }

    @Nullable
    public Song next() {
        if (playlist.isEmpty()) return null;
        currentIndex = (currentIndex + 1) % playlist.size();
        currentSong = playlist.get(currentIndex);
        return currentSong;
    }

    @Nullable
    public Song previous() {
        if (playlist.isEmpty()) return null;
        currentIndex = currentIndex - 1 < 0 ? playlist.size() - 1 : currentIndex - 1;
        currentSong = playlist.get(currentIndex);
        return currentSong;
    }

    public boolean hasNext() {
        return !playlist.isEmpty();
    }

    public boolean hasPrevious() {
        return !playlist.isEmpty();
    }

    @Nullable
    public Song getCurrentSong() {
        return currentSong;
    }

    public List<Song> getPlaylist() {
        return new ArrayList<>(playlist);
    }
}
