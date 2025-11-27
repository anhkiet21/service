package project.kiet.playmusic.service;

import project.kiet.playmusic.model.Song;

public interface MusicServiceListener {
    void onPlaybackStateChanged(boolean isPlaying);
    void onSongChanged(Song song);
    void onProgressChanged(long position, long duration);
}
