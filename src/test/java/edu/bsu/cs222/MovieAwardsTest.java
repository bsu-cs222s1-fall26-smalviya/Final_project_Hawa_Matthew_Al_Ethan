package edu.bsu.cs222;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MovieAwardsTest {

    @Test
    public void testMovieWithAwards() {
        MovieAwardsAPI api = new MovieAwardsAPI();

        String movie = "{\"Awards\":\"Won 2 Oscars\"}";

        assertEquals("Won 2 Oscars", api.findAwards(movie));
    }

    @Test
    public void testMovieWithoutAwards() {
        MovieAwardsAPI api = new MovieAwardsAPI();

        String movie = "{\"Awards\":\"N/A\"}";

        assertEquals("N/A", api.findAwards(movie));
    }

    @Test
    public void testMovieNotFound() {
        MovieAwardsAPI api = new MovieAwardsAPI();

        String movie = "{\"Response\":\"False\"}";

        assertEquals("N/A", api.findAwards(movie));
    }

    @Test
    public void testMovieWithNominations() {
        MovieAwardsAPI api = new MovieAwardsAPI();

        String movie = "{\"Awards\":\"5 nominations\"}";

        assertEquals("5 nominations", api.findAwards(movie));
    }
}
