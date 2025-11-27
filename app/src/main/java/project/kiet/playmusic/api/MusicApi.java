package project.kiet.playmusic.api;

import project.kiet.playmusic.model.SearchResponse;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface MusicApi {
    String BASE_URL = "https://itunes.apple.com/";

    @GET("search")
    Call<SearchResponse> searchMusic(
            @Query("term") String term,
            @Query("media") String media,
            @Query("limit") int limit
    );

    static MusicApi create() {
        return new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(MusicApi.class);
    }
}
