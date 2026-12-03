package edu.bsu.cs222;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MoviePosterTest {

    @Test
    public void testMovieWithPoster() {
        MoviePosterAPI api = new MoviePosterAPI();

        String movie = "{\"Title\":\"Shrek\",\"Poster\":\"https://example.com/shrek.jpg\",\"Response\":\"True\"}";

        assertEquals("https://example.com/shrek.jpg", api.findPosterUrl(movie));
    }

    @Test
    public void testMovieWithoutPoster() {
        MoviePosterAPI api = new MoviePosterAPI();

        String movie = "{\"Poster\":\"N/A\"}";

        assertEquals("N/A", api.findPosterUrl(movie));
    }

    @Test
    public void testMovieNotFound() {
        MoviePosterAPI api = new MoviePosterAPI();

        String movie = "{\"Response\":\"False\"}";

        assertEquals("N/A", api.findPosterUrl(movie));
    }

    @Test
    public void testEscapedSlashesAreCleaned() {
        MoviePosterAPI api = new MoviePosterAPI();

        String movie = "{\"Poster\":\"https:\\/\\/example.com\\/a.jpg\"}";

        assertEquals("https://example.com/a.jpg", api.findPosterUrl(movie));
    }
}
