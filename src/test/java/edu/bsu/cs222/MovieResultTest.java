package edu.bsu.cs222;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MovieResultTest {

    @Test
    void testGetImdbId() {
        MovieResult movie = new MovieResult(
                "The Lion King (1994)",
                "90.0 / 100",
                "Movie description",
                "tt0110357"
        );

        assertEquals("tt0110357", movie.getImdbId());
    }

    @Test
    void testOriginalConstructor() {
        MovieResult movie = new MovieResult(
                "The Lion King",
                "90.0 / 100",
                "Movie description"
        );

        assertEquals("The Lion King", movie.getMovieName());
        assertEquals("90.0 / 100", movie.getAverageRating());
        assertEquals("Movie description", movie.getMovieDescription());
    }
}