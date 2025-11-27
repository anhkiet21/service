package project.kiet.playmusic;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import coil.Coil;
import coil.request.ImageRequest;
import project.kiet.playmusic.adapter.SongAdapter;
import project.kiet.playmusic.api.MusicApi;
import project.kiet.playmusic.model.SearchResponse;
import project.kiet.playmusic.model.Song;
import project.kiet.playmusic.service.MusicService;
import project.kiet.playmusic.service.MusicServiceListener;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements MusicServiceListener {

    private RecyclerView recyclerView;
    private SongAdapter adapter;
    private LinearLayout miniPlayer;
    private TextView miniPlayerTitle;
    private ImageView miniPlayerCover;
    private ImageButton btnPlayPause;

    private MusicService musicService;
    private boolean isBound = false;

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicService.MusicBinder binder = (MusicService.MusicBinder) service;
            musicService = binder.getService();
            musicService.registerListener(MainActivity.this);
            isBound = true;
            
            // Update UI based on current state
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
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        miniPlayer = findViewById(R.id.miniPlayer);
        miniPlayerTitle = findViewById(R.id.miniPlayerTitle);
        miniPlayerCover = findViewById(R.id.miniPlayerCover);
        btnPlayPause = findViewById(R.id.btnPlayPause);

        adapter = new SongAdapter(this::playSong);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Mini player click to open full player
        miniPlayer.setOnClickListener(v -> {
            Intent intent = new Intent(this, NowPlayingActivity.class);
            startActivity(intent);
        });

        btnPlayPause.setOnClickListener(v -> {
            if (musicService != null) {
                if (musicService.isPlaying()) {
                    musicService.pause();
                } else {
                    musicService.play();
                }
            }
        });

        fetchSongs();
        bindMusicService();
    }

    private void bindMusicService() {
        Intent intent = new Intent(this, MusicService.class);
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    private void fetchSongs() {
        MusicApi api = MusicApi.create();
        Call<SearchResponse> call = api.searchMusic("pop", "music", 50);
        call.enqueue(new Callback<SearchResponse>() {
            @Override
            public void onResponse(@NonNull Call<SearchResponse> call, @NonNull Response<SearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Song> songs = response.body().getResults();
                    adapter.submitList(songs);
                    // Store songs in PlaybackManager for next/previous functionality
                    if (!songs.isEmpty()) {
                        PlaybackManager.getInstance().setPlaylist(songs, 0);
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<SearchResponse> call, @NonNull Throwable t) {
                t.printStackTrace();
            }
        });
    }

    private void playSong(Song song) {
        // Update PlaybackManager with the clicked song
        List<Song> currentSongs = PlaybackManager.getInstance().getPlaylist();
        int index = currentSongs.indexOf(song);
        if (index >= 0) {
            PlaybackManager.getInstance().setPlaylist(currentSongs, index);
        }

        if (musicService != null) {
            musicService.playSong(song);
        } else {
            // Start service if not bound yet
            Intent intent = new Intent(this, MusicService.class);
            startService(intent);
            bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
        }

        miniPlayer.setVisibility(View.VISIBLE);
    }

    @Override
    public void onPlaybackStateChanged(boolean isPlaying) {
        runOnUiThread(() -> updatePlayPauseButton(isPlaying));
    }

    @Override
    public void onSongChanged(Song song) {
        runOnUiThread(() -> {
            miniPlayer.setVisibility(View.VISIBLE);
            miniPlayerTitle.setText(song.getTrackName());
            
            ImageRequest request = new ImageRequest.Builder(this)
                    .data(song.getArtworkUrl100())
                    .target(miniPlayerCover)
                    .build();
            Coil.imageLoader(this).enqueue(request);
        });
    }

    @Override
    public void onProgressChanged(long position, long duration) {
        // Not needed in MainActivity
    }

    private void updatePlayPauseButton(boolean isPlaying) {
        int icon = isPlaying ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play;
        btnPlayPause.setImageResource(icon);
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
