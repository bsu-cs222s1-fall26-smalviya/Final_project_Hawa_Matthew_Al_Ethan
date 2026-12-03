package edu.bsu.cs222;

public class MovieAwardsAPI {

    public String getMovieAwards(String title) throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();
        String movie = api.getMovie(title);

        return findAwards(movie);
    }

    public String findAwards(String movie) {
        String[] parts = movie.split("\"Awards\":\"");

        if (parts.length < 2) {
            return "N/A";
        }

        return parts[1].split("\"")[0];
    }
    // Gets movie awards using the IMDb ID
    public String getMovieAwardsById(String imdbId) throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();
        String movie = api.getMovieById(imdbId);

        return findAwards(movie);
    }
}
