package edu.bsu.cs222;

public class MoviePosterAPI {

    public String getPosterUrl(String movieTitle) throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();
        String movie = api.getMovie(movieTitle);

        return findPosterUrl(movie);
    }
    // Gets the poster URL using the selected movie's IMDb ID
    public String getPosterUrlById(String imdbId) throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();
        String movie = api.getMovieById(imdbId);

        return findPosterUrl(movie);
    }

    // Pulls the poster URL out of the OMDb response, or "N/A" if there isn't one
    public String findPosterUrl(String movie) {
        String key = "\"Poster\":\"";

        int posterStart = movie.indexOf(key);

        if (posterStart == -1) {
            return "N/A";
        }

        posterStart += key.length();

        int posterEnd = movie.indexOf("\"", posterStart);

        if (posterEnd == -1) {
            return "N/A";
        }

        String url = movie.substring(posterStart, posterEnd).replace("\\/", "/");

        if (!url.startsWith("http")) {
            return "N/A";
        }

        return url;
    }
}

