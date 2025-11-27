package project.kiet.playmusic.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;

import java.util.ArrayList;
import java.util.List;

import project.kiet.playmusic.MainActivity;
import project.kiet.playmusic.PlaybackManager;
import project.kiet.playmusic.R;
import project.kiet.playmusic.model.Song;

public class MusicService extends Service {

    private static final String CHANNEL_ID = "music_playback";
    private static final int NOTIFICATION_ID = 1;

    private final IBinder binder = new MusicBinder();
    private ExoPlayer player;
    private final List<MusicServiceListener> listeners = new ArrayList<>();
    private Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable progressUpdater = new Runnable() {
        @Override
        public void run() {
            if (player != null && player.isPlaying()) {
                long position = player.getCurrentPosition();
                long duration = player.getDuration();
                notifyProgressChanged(position, duration);
                handler.postDelayed(this, 100);
            }
        }
    };

    public class MusicBinder extends Binder {
        public MusicService getService() {
            return MusicService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        player = new ExoPlayer.Builder(this).build();
        
        player.addListener(new Player.Listener() {
            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                notifyPlaybackStateChanged(isPlaying);
                if (isPlaying) {
                    handler.post(progressUpdater);
                } else {
                    handler.removeCallbacks(progressUpdater);
                }
            }

            @Override
            public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
                Song currentSong = PlaybackManager.getInstance().getCurrentSong();
                if (currentSong != null) {
                    notifySongChanged(currentSong);
                    updateNotification(currentSong);
                }
            }
        });

        createNotificationChannel();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public void registerListener(MusicServiceListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void unregisterListener(MusicServiceListener listener) {
        listeners.remove(listener);
    }

    public void playSong(Song song) {
        MediaItem mediaItem = new MediaItem.Builder()
                .setUri(song.getPreviewUrl())
                .setMediaId(String.valueOf(song.getTrackId()))
                .setMediaMetadata(
                        new androidx.media3.common.MediaMetadata.Builder()
                                .setTitle(song.getTrackName())
                                .setArtist(song.getArtistName())
                                .setArtworkUri(android.net.Uri.parse(song.getArtworkUrl100()))
                                .build()
                )
                .build();

        player.setMediaItem(mediaItem);
        player.prepare();
        player.play();
        
        updateNotification(song);
        startForeground(NOTIFICATION_ID, createNotification(song));
    }

    public void play() {
        if (player != null) {
            player.play();
        }
    }

    public void pause() {
        if (player != null) {
            player.pause();
        }
    }

    public void next() {
        Song nextSong = PlaybackManager.getInstance().next();
        if (nextSong != null) {
            playSong(nextSong);
        }
    }

    public void previous() {
        Song prevSong = PlaybackManager.getInstance().previous();
        if (prevSong != null) {
            playSong(prevSong);
        }
    }

    public void seekTo(long position) {
        if (player != null) {
            player.seekTo(position);
        }
    }

    public boolean isPlaying() {
        return player != null && player.isPlaying();
    }

    public long getCurrentPosition() {
        return player != null ? player.getCurrentPosition() : 0;
    }

    public long getDuration() {
        return player != null ? player.getDuration() : 0;
    }

    private void notifyPlaybackStateChanged(boolean isPlaying) {
        for (MusicServiceListener listener : listeners) {
            listener.onPlaybackStateChanged(isPlaying);
        }
    }

    private void notifySongChanged(Song song) {
        for (MusicServiceListener listener : listeners) {
            listener.onSongChanged(song);
        }
    }

    private void notifyProgressChanged(long position, long duration) {
        for (MusicServiceListener listener : listeners) {
            listener.onProgressChanged(position, duration);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Music Playback",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createNotification(Song song) {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(song.getTrackName())
                .setContentText(song.getArtistName())
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
    }

    private void updateNotification(Song song) {
        Notification notification = createNotification(song);
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, notification);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(progressUpdater);
        if (player != null) {
            player.release();
            player = null;
        }
        listeners.clear();
    }
}
