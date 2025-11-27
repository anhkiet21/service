package project.kiet.playmusic;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import coil.Coil;
import coil.request.ImageRequest;
import project.kiet.playmusic.model.Song;
import project.kiet.playmusic.service.MusicService;
import project.kiet.playmusic.service.MusicServiceListener;

public class NowPlayingActivity extends AppCompatActivity implements MusicServiceListener {

    private ImageView albumCover;
    private TextView songTitle;
    private TextView artistName;
    private SeekBar seekBar;
    private TextView currentTime;
    private TextView totalTime;
    private ImageButton btnPlayPause;
    private ImageButton btnNext;
    private ImageButton btnPrevious;
    private ImageButton btnBack;
    private TextView lyricsText;

    private MusicService musicService;
    private boolean isBound = false;

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicService.MusicBinder binder = (MusicService.MusicBinder) service;
            musicService = binder.getService();
            musicService.registerListener(NowPlayingActivity.this);
            isBound = true;
            
            // Update UI based on current state
            updateUI();
            updatePlayPauseButton(musicService.isPlaying());
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
            musicService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_now_playing);

        initViews();
        updateUI();

        btnBack.setOnClickListener(v -> finish());
        
        btnPlayPause.setOnClickListener(v -> {
            if (musicService != null) {
                if (musicService.isPlaying()) {
                    musicService.pause();
                } else {
                    musicService.play();
                }
            }
        });
        
        btnNext.setOnClickListener(v -> {
            if (musicService != null) {
                musicService.next();
            }
        });
        
        btnPrevious.setOnClickListener(v -> {
            if (musicService != null) {
                musicService.previous();
            }
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && musicService != null) {
                    musicService.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        bindMusicService();
    }

    private void bindMusicService() {
        Intent intent = new Intent(this, MusicService.class);
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    private void initViews() {
        albumCover = findViewById(R.id.albumCover);
        songTitle = findViewById(R.id.songTitle);
        artistName = findViewById(R.id.artistName);
        seekBar = findViewById(R.id.seekBar);
        currentTime = findViewById(R.id.currentTime);
        totalTime = findViewById(R.id.totalTime);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnNext = findViewById(R.id.btnNext);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnBack = findViewById(R.id.btnBack);
        lyricsText = findViewById(R.id.lyricsText);
    }

    private void updateUI() {
        Song song = PlaybackManager.getInstance().getCurrentSong();
        if (song != null) {
            songTitle.setText(song.getTrackName());
            artistName.setText(song.getArtistName());
            
            ImageRequest request = new ImageRequest.Builder(this)
                    .data(song.getArtworkUrl100())
                    .crossfade(true)
                    .target(albumCover)
                    .build();
            Coil.imageLoader(this).enqueue(request);
            
            lyricsText.setText("Lyrics not available for this song.\n\nThis is a 30-second preview from iTunes.");
        }
    }

    @Override
    public void onPlaybackStateChanged(boolean isPlaying) {
        runOnUiThread(() -> updatePlayPauseButton(isPlaying));
    }

    @Override
    public void onSongChanged(Song song) {
        runOnUiThread(this::updateUI);
    }

    @Override
    public void onProgressChanged(long position, long duration) {
        runOnUiThread(() -> {
            if (duration > 0) {
                seekBar.setMax((int) duration);
                seekBar.setProgress((int) position);
                currentTime.setText(formatTime(position));
                totalTime.setText(formatTime(duration));
            }
        });
    }

    private void updatePlayPauseButton(boolean isPlaying) {
        int icon = isPlaying ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play;
        btnPlayPause.setImageResource(icon);
    }

    private String formatTime(long millis) {
        int seconds = (int) (millis / 1000);
        int mins = seconds / 60;
        int secs = seconds % 60;
        return String.format("%d:%02d", mins, secs);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isBound) {
            if (musicService != null) {
                musicService.unregisterListener(this);
            }
            unbindService(serviceConnection);
            isBound = false;
        }
    }
}
