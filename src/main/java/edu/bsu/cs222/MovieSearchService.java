package edu.bsu.cs222;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.List;

public class MovieSearchService {

    private final MovieRatingAPI api = new MovieRatingAPI();
    private final MovieSearchParser parser = new MovieSearchParser();

    public String prepareSearch(String movieTitle) {
        String title = validateMovieTitle(movieTitle);

        return URLEncoder.encode(
                title, StandardCharsets.UTF_8


        );
    }
public String validateMovieTitle(String movieTitle) {
            if (movieTitle == null || movieTitle.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Please enter a movie title."
                );
            }

    return movieTitle.trim().replaceAll("\\s+", " ");
}
    public String normalizeMovieTitle(String movieTitle) {
        return validateMovieTitle(movieTitle)
                .toLowerCase(java.util.Locale.ROOT);
    }

    public List<MovieSearchResult> searchMovies(String movieTitle)
            throws IOException, InterruptedException {

        String title = validateMovieTitle(movieTitle);

        String json = api.searchMovies(title);

        return parser.parse(json);
    }
}
