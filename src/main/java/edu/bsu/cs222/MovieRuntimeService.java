
package edu.bsu.cs222;

public class MovieRuntimeService {

    private final MovieRatingAPI movieAPI = new MovieRatingAPI();

    public String getRuntimeById(String imdbId) throws Exception {
        String json = movieAPI.getMovieById(imdbId);

        String key = "\"Runtime\":\"";
        int start = json.indexOf(key);

        if (start == -1) {
            return "N/A";
        }

        start += key.length();
        int end = json.indexOf("\"", start);

        if (end == -1) {
            return "N/A";
        }

        String runtime = json.substring(start, end);
        return runtime.isBlank() ? "N/A" : runtime;
    }
}

