package edu.bsu.cs222;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.concurrent.Task;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class MovieDetailsView {

    @SuppressWarnings("unused")
    public void show(String movieTitle) {
        show(movieTitle, "");
    }

    public void show(String movieTitle, String imdbId) {

        Stage detailsStage = new Stage();

        Label titleLabel = new Label(movieTitle);
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        Label ratingsLabel = new Label("Loading ratings...");
        ratingsLabel.setWrapText(true);
        ratingsLabel.setMaxWidth(500);
        ImageView posterView = new ImageView();
        posterView.setFitHeight(250);
        posterView.setPreserveRatio(true);

        Button backButton = new Button("Back");

        backButton.setOnAction(event -> detailsStage.close());

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(
                titleLabel,
                posterView,
                ratingsLabel,
                backButton
        );

        layout.setStyle("-fx-background-color: #9370DB;");

        Scene scene = new Scene(layout, 600, 650);

        detailsStage.setScene(scene);
        detailsStage.setTitle("Movie Details");
        detailsStage.show();
        MovieRatingAPI api = new MovieRatingAPI();
        MovieAwardsAPI awardsAPI = new MovieAwardsAPI();

        Task<String> ratingTask = new Task<>() {
            @Override
            protected String call() throws Exception {

                String imdb;
                String rottenTomatoes;
                String metacritic;
                String awards;

                if (imdbId.isEmpty()) {
                    imdb = api.getIMDbRating(movieTitle);
                    rottenTomatoes = api.getRottenTomatoesRating(movieTitle);
                    metacritic = api.getMetacriticRating(movieTitle);
                    awards = awardsAPI.getMovieAwards(movieTitle);
                } else {
                    imdb = api.getIMDbRatingById(imdbId);
                    rottenTomatoes = api.getRottenTomatoesRatingById(imdbId);
                    metacritic = api.getMetacriticRatingById(imdbId);
                    awards = awardsAPI.getMovieAwardsById(imdbId);
                }

                return "IMDb: " + imdb
                        + "\nRotten Tomatoes: " + rottenTomatoes
                        + "\nMetacritic: " + metacritic
                        + "\n\nAwards: " + awards;
            }
        };

        ratingTask.setOnSucceeded(event -> ratingsLabel.setText(ratingTask.getValue()));

        ratingTask.setOnFailed(event -> ratingsLabel.setText("Could not load movie ratings."));

        Thread thread = new Thread(ratingTask);
        thread.setDaemon(true);
        thread.start();
        MoviePosterAPI posterAPI = new MoviePosterAPI();

        Task<String> posterTask = new Task<>() {
            @Override
            protected String call() throws Exception {
                if (imdbId.isEmpty()) {
                    return posterAPI.getPosterUrl(movieTitle);
                } else {
                    return posterAPI.getPosterUrlById(imdbId);
                }
            }
        };

        posterTask.setOnSucceeded(event -> {
            String posterUrl = posterTask.getValue();

            if (posterUrl != null && !posterUrl.equals("N/A")) {
                posterView.setImage(new Image(posterUrl, true));
            }
        });

        Thread posterThread = new Thread(posterTask);
        posterThread.setDaemon(true);
        posterThread.start();

    }


}