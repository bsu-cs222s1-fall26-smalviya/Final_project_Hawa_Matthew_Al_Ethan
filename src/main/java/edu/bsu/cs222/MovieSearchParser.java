package edu.bsu.cs222;

import java.util.ArrayList;
import java.util.List;

public class MovieSearchParser {

    public List<MovieSearchResult> parse(String json) {

        List<MovieSearchResult> movies = new ArrayList<>();

        int searchStart = json.indexOf("\"Search\"");

        if (searchStart == -1) {
            return movies;
        }

        int start = json.indexOf("{", searchStart);

        while (start != -1) {
            int end = json.indexOf("}", start);

            if (end == -1) {
                break;
            }

            String movie = json.substring(start, end + 1);

            String title = getValue(movie, "Title");
            String year = getValue(movie, "Year");
            String imdbId = getValue(movie, "imdbID");

            movies.add(new MovieSearchResult(title, year, imdbId));

            start = json.indexOf("{", end + 1);
        }

        return movies;
    }

    private String getValue(String json, String key) {

        int start = json.indexOf("\"" + key + "\"");

        if (start == -1) {
            return "N/A";
        }

        start = json.indexOf(":", start);
        start = json.indexOf("\"", start) + 1;

        int end = json.indexOf("\"", start);

        return json.substring(start, end);
    }
}