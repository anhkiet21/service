package project.kiet.playmusic.model;

import java.util.List;

public class SearchResponse {
    private final List<Song> results;

    public SearchResponse(List<Song> results) {
        this.results = results;
    }

    public List<Song> getResults() {
        return results;
    }
}
