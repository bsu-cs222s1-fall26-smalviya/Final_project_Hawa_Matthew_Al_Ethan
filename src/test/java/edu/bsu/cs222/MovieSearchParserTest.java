package edu.bsu.cs222;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MovieSearchParserTest {

    @Test
    public void parsesMultipleMovies() {
        String json = """
                {
                    "Search": [
                        {
                            "Title": "The Lion King",
                            "Year": "1994",
                            "imdbID": "tt0110357"
                        },
                        {
                            "Title": "The Lion King",
                            "Year": "2019",
                            "imdbID": "tt6105098"
                        }
                    ]
                }
                """;

        MovieSearchParser parser = new MovieSearchParser();
        List<MovieSearchResult> movies = parser.parse(json);

        assertEquals(2, movies.size());
        assertEquals("The Lion King", movies.getFirst().getTitle());
        assertEquals("1994", movies.getFirst().getYear());
        assertEquals("tt0110357", movies.getFirst().getImdbId());
        assertEquals("2019", movies.get(1).getYear());
        assertEquals("tt6105098", movies.get(1).getImdbId());
    }

    @Test
    public void handlesNoMoviesFound() {
        String json = """
                {
                    "Response": "False",
                    "Error": "Movie not found!"
                }
                """;

        MovieSearchParser parser = new MovieSearchParser();

        assertTrue(parser.parse(json).isEmpty());
    }
}