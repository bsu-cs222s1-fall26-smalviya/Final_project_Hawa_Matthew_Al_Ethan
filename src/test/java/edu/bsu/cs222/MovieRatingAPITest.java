package edu.bsu.cs222;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;



public class MovieRatingAPITest {

    @Test
    public void movieRatingsAPICanBeCreated() {
        MovieRatingAPI api = new MovieRatingAPI();

        assertNotNull(api);
    }
    @Test
    public void getsMovieInformation() throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();

        String movie = api.getMovie("Shrek");

        assertTrue(movie.contains("Shrek"));
    }
    @Test
    public void getsIMDbRating() throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();

        String rating = api.getIMDbRating("Shrek");

        System.out.println("IMDb rating: " + rating);
        assertTrue(rating.matches("\\d+(\\.\\d+)?"));
    }
    @Test
    public void getsRottenTomatoesRating() throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();

        String rating = api.getRottenTomatoesRating("Shrek");

        System.out.println("Rotten Tomatoes: " + rating);

        assertTrue(rating.matches("\\d+%") || rating.equals("N/A"));
    }
    @Test
    public void getsMetacriticRating() throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();

        String rating = api.getMetacriticRating("Shrek");

        System.out.println("Metacritic: " + rating);
        assertTrue(rating.matches("\\d+/100"));

    }

    @Test
    public void handlesMissingRatings() throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();

        String rating = api.getIMDbRating("ThisMovieDoesNotExist123456");

        assertEquals("N/A", rating);
    }

    @Test
    public void handlesMissingRottenTomatoesRating() throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();

        String rating = api.getRottenTomatoesRating("ThisMovieDoesNotExist123456");

        assertEquals("N/A", rating);
    }

    @Test
    public void handlesMissingMetacriticRating() throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();

        String rating = api.getMetacriticRating("ThisMovieDoesNotExist123456");

        assertEquals("N/A", rating);
    }

    @Test
    public void searchesMultipleMovieVersions() throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();

        String movies = api.searchMovies("The Lion King");

        assertTrue(movies.contains("1994"));
        assertTrue(movies.contains("2019"));
    }

    @Test
    public void getsMovieById() throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();

        String movie = api.getMovieById("tt0110357");

        assertTrue(movie.contains("The Lion King"));
        assertTrue(movie.contains("1994"));
    }
    @Test
    public void getsIMDbRatingById() throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();

        String rating = api.getIMDbRatingById("tt0110357");

        assertTrue(rating.matches("\\d+(\\.\\d+)?"));
    }

    @Test
    public void getsRottenTomatoesRatingById() throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();

        String rating = api.getRottenTomatoesRatingById("tt0110357");

        assertTrue(rating.matches("\\d+%") || rating.equals("N/A"));
    }

    @Test
    public void getsMetacriticRatingById() throws Exception {
        MovieRatingAPI api = new MovieRatingAPI();

        String rating = api.getMetacriticRatingById("tt0110357");

        assertTrue(rating.matches("\\d+/100"));
    }
    @Test
    public void testGetPosterUrlById() throws Exception {
        MoviePosterAPI api = new MoviePosterAPI();

        String posterUrl = api.getPosterUrlById("tt0110357");

        assertTrue(posterUrl.startsWith("https://"));
    }
}
