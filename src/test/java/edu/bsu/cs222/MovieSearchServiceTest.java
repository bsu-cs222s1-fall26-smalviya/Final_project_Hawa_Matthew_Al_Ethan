package edu.bsu.cs222;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class MovieSearchServiceTest {

    MovieSearchService search = new MovieSearchService();

    @Test
    void testNormalMovieTitle() {
        assertEquals("Black+Panther",
                search.prepareSearch("Black Panther"));
    }

    @Test
    void testExtraSpaces() {
        assertEquals("Titanic",
                search.prepareSearch("  Titanic  "));
    }

    @Test
    void testEmptyTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> search.prepareSearch(""));
    }

    @Test
    void testNullTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> search.prepareSearch(null));
    }

    @Test
    void testMovieTitleWithNumbers() {
        assertEquals("Spider-Man+2",
                search.prepareSearch("Spider-Man 2"));
    }

    @Test
    void testMovieTitleWithSpecialCharacters() {
        assertEquals("Fast+%26+Furious",
                search.prepareSearch("Fast & Furious"));
    }

    @Test
    void testOnlySpaces() {
        assertThrows(IllegalArgumentException.class,
                () -> search.prepareSearch("   "));
    }

    @Test
    void testLowercaseMovieTitle() {
        assertEquals("avatar",
                search.prepareSearch("avatar"));
    }

    @Test
    void testValidateMovieTitle() {
        MovieSearchService search = new MovieSearchService();

        String result = search.validateMovieTitle("  Titanic  ");

        assertEquals("Titanic", result);
    }

    @Test
    void testValidateEmptyMovieTitle() {
        MovieSearchService search = new MovieSearchService();

        assertThrows(IllegalArgumentException.class,
                () -> search.validateMovieTitle(""));
    }

    @Test
    void testValidateNullMovieTitle() {
        MovieSearchService search = new MovieSearchService();

        assertThrows(IllegalArgumentException.class,
                () -> search.validateMovieTitle(null));
    }

    @Test
    void testMovieTitleWithTab() {
        assertEquals("Black+Panther",
                search.prepareSearch("Black\tPanther"));
    }

    @Test
    void testMultipleSpacesBetweenWords() {
        assertEquals("The+Dark+Knight",
                search.prepareSearch("The    Dark    Knight"));
    }

    @Test
    void testTabsOnlyMovieTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> search.prepareSearch("\t\t\t"));
    }
    @Test
    void testNormalizeMovieTitleIgnoresCase() {
        assertEquals("the dark knight",
                search.normalizeMovieTitle("THE DARK KNIGHT"));
    }
    @Test
    void testSearchMultipleMovies() throws Exception {
        List<MovieSearchResult> movies =
                search.searchMovies("The Lion King");

        assertTrue(movies.size() > 1);
    }

    @Test
    void testSearchEmptyMovieTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> search.searchMovies(""));
    }
}



