package project.kiet.playmusic.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import coil.Coil;
import coil.request.ImageRequest;
import project.kiet.playmusic.R;
import project.kiet.playmusic.model.Song;

public class SongAdapter extends RecyclerView.Adapter<SongAdapter.SongViewHolder> {

    private List<Song> songs = new ArrayList<>();
    private final OnSongClickListener onSongClick;

    public interface OnSongClickListener {
        void onSongClick(Song song);
    }

    public SongAdapter(OnSongClickListener onSongClick) {
        this.onSongClick = onSongClick;
    }

    public void submitList(List<Song> newSongs) {
        this.songs = newSongs;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_song, parent, false);
        return new SongViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SongViewHolder holder, int position) {
        holder.bind(songs.get(position));
    }

    @Override
    public int getItemCount() {
        return songs.size();
    }

    class SongViewHolder extends RecyclerView.ViewHolder {
        private final TextView title;
        private final TextView artist;
        private final ImageView cover;

        SongViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.songTitle);
            artist = itemView.findViewById(R.id.artistName);
            cover = itemView.findViewById(R.id.albumCover);
        }

        void bind(Song song) {
            title.setText(song.getTrackName());
            artist.setText(song.getArtistName());
            
            ImageRequest request = new ImageRequest.Builder(itemView.getContext())
                    .data(song.getArtworkUrl100())
                    .crossfade(true)
                    .target(cover)
                    .build();
            Coil.imageLoader(itemView.getContext()).enqueue(request);
            
            itemView.setOnClickListener(v -> onSongClick.onSongClick(song));
        }
    }
}
