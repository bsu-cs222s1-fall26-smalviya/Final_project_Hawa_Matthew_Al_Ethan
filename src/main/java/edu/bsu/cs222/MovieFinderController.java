package edu.bsu.cs222;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import org.jetbrains.annotations.NotNull;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;
import java.util.List;
import java.util.Optional;

public class MovieFinderController {

    @FXML
    private TextField searchField;
    @FXML
    private TableView<MovieResult> movieTable;
    @FXML
    private Button resetButton;
    @FXML
    private TableColumn<MovieResult, String> movieNameColumn;
    @FXML
    private TableColumn<MovieResult, String> averageRatingColumn;
    @FXML
    private TableColumn<MovieResult, Void> moreColumn;
    @FXML
    private TableColumn<MovieResult, String> runtimeColumn;
    @FXML
    private Label statusLabel;
    @FXML
    private TableColumn<MovieResult, String> movieDescriptionColumn;
    @FXML
    private VBox posterBox;
    @FXML
    private ImageView posterImageView;
    @FXML
    private Label posterTitleLabel;
    @FXML
    private Label posterMessageLabel;

    private final ObservableList<MovieResult> searchHistory = FXCollections.observableArrayList();

    private final MovieSearchService searchService;
    private final MovieDescriptionAPI descriptionExtractor;
    private final AverageRatingCalculator ratingCalculator;
    private final MoviePosterAPI posterAPI;

    @SuppressWarnings("unused")
    public MovieFinderController() {
        this.searchService = new MovieSearchService();
        this.descriptionExtractor = new MovieDescriptionAPI();
        this.ratingCalculator = new AverageRatingCalculator();
        this.posterAPI = new MoviePosterAPI();
    }

    //Test seam for stub injection
    MovieFinderController(
            MovieSearchService searchService,
            MovieDescriptionAPI descriptionExtractor,
            AverageRatingCalculator ratingCalculator) {

        this(searchService, descriptionExtractor, ratingCalculator, new MoviePosterAPI());
    }

    //Test seam for stub injection, including the poster lookup
    MovieFinderController(
            MovieSearchService searchService,
            MovieDescriptionAPI descriptionExtractor,
            AverageRatingCalculator ratingCalculator,
            MoviePosterAPI posterAPI) {

        this.searchService = searchService;
        this.descriptionExtractor = descriptionExtractor;
        this.ratingCalculator = ratingCalculator;
        this.posterAPI = posterAPI;
    }

    //Fetches the poster in the background and shows it for the most recent search
    private void showPoster(String movieTitle, String imdbId) {
        posterTitleLabel.setText(movieTitle);

        Task<String> posterTask = new Task<>() {
            @Override
            protected String call() throws Exception {
                return posterAPI.getPosterUrlById(imdbId);
            }
        };

        posterTask.setOnSucceeded(event -> {
            String posterUrl = posterTask.getValue();

            if (posterUrl == null || posterUrl.isBlank() || posterUrl.equals("N/A")) {
                showPosterUnavailable();
                return;
            }

            Image poster = new Image(posterUrl, true);
            poster.errorProperty().addListener((observable, wasError, isError) -> {
                if (isError) {
                    showPosterUnavailable();
                }
            });

            posterImageView.setImage(poster);
            posterMessageLabel.setVisible(false);
            posterMessageLabel.setManaged(false);
        });

        posterTask.setOnFailed(event -> showPosterUnavailable());

        posterBox.setVisible(true);
        posterBox.setManaged(true);

        Thread thread = new Thread(posterTask);
        thread.setDaemon(true);
        thread.start();
    }

    private void showPosterUnavailable() {
        posterImageView.setImage(null);
        posterMessageLabel.setText("No poster available");
        posterMessageLabel.setVisible(true);
        posterMessageLabel.setManaged(true);
    }

    @FXML
    private void handleSearch() {
        String rawInput = searchField.getText();

        try {
            String cleanMovieName = searchService.validateMovieTitle(rawInput);

            statusLabel.setText("Searching for '" + cleanMovieName + "'...");

            Task<List<MovieSearchResult>> searchTask = new Task<>() {
                @Override
                protected List<MovieSearchResult> call() throws Exception {
                    return searchService.searchMovies(cleanMovieName);
                }
            };

            searchTask.setOnSucceeded(event -> showMovieChoices(searchTask.getValue()));

            searchTask.setOnFailed(event -> statusLabel.setText("Error searching for movies."));

            new Thread(searchTask).start();

        } catch (IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
        }
    }
    // Allows the user to select a matching movie
    private void showMovieChoices(List<MovieSearchResult> movies) {

        if (movies.isEmpty()) {
            statusLabel.setText("No movies found.");
            return;
        }

        ChoiceDialog<MovieSearchResult> dialog =
                new ChoiceDialog<>(movies.getFirst(), movies);

        dialog.setTitle("Select a Movie");
        dialog.setHeaderText("Please select a movie.");
        dialog.setContentText("Movie:");

        ComboBox<?> choices = (ComboBox<?>) dialog.getDialogPane()
                .lookup(".combo-box");

        choices.setId("movieChoices");
        dialog.getDialogPane().lookupButton(ButtonType.CANCEL)
                .setId("cancelMovieButton");

        Optional<MovieSearchResult> selectedMovie = dialog.showAndWait();

        if (selectedMovie.isPresent()) {
            MovieSearchResult movie = selectedMovie.get();

            statusLabel.setText("Fetching ratings for '" + movie + "'...");

            Task<Double> ratingTask = createRatingTask(movie);

            new Thread(ratingTask).start();
        } else {
            statusLabel.setText("Search cancelled.");
        }
    }

    @NotNull
    private Task<Double> createRatingTask(MovieSearchResult movie) {

        String cleanMovieName = movie.toString();
        String imdbId = movie.getImdbId();

        Task<Double> ratingTask = new Task<>() {
            @Override
            protected Double call() throws Exception {

                return ratingCalculator.getMovieAverageById(imdbId);
            }
        };

        ratingTask.setOnSucceeded(event -> {
            double averageScore = ratingTask.getValue();

            if (Double.isNaN(averageScore) || averageScore < 0) {

                statusLabel.setText("Movie not found: '" + cleanMovieName + ";");
                searchField.clear();
                return;
            }

            String formattedRating = String.format("%.1f / 100", averageScore);

            String formattedDescription;
            try {
                formattedDescription = descriptionExtractor.gatherMovieDescriptionById(imdbId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            boolean missingDescription = formattedDescription == null
                    || formattedDescription.isBlank()
                    || formattedDescription.equals("N/A");
            if (missingDescription) {
                formattedDescription = "No description found";
            }


            MovieResult movieResult = new MovieResult(
                    cleanMovieName,
                    formattedRating,
                    formattedDescription,
                    imdbId
            );

            searchHistory.add(movieResult);

            Task<String> runtimeTask = new Task<>() {
                @Override
                protected String call() throws Exception {
                    return new MovieRuntimeService().getRuntimeById(imdbId);
                }
            };

            runtimeTask.setOnSucceeded(runtimeEvent ->
                    movieResult.setRuntime(runtimeTask.getValue()));

            runtimeTask.setOnFailed(runtimeEvent ->
                    movieResult.setRuntime("N/A"));

            Thread runtimeThread = new Thread(runtimeTask);
            runtimeThread.setDaemon(true);
            runtimeThread.start();


            showPoster(cleanMovieName, imdbId);

            if (!movieTable.isVisible()) {
                movieTable.setVisible(true);
                movieTable.setManaged(true);

                resetButton.setVisible(true);
                resetButton.setManaged(true);
            }

            searchField.clear();

            if (missingDescription) {
                statusLabel.setText("Loaded " + cleanMovieName + " (no description found).");
            }
            else {
                statusLabel.setText("Successfully loaded: " + cleanMovieName);
            }
        });

        ratingTask.setOnFailed(event -> {

            statusLabel.setText("Movie not found or error fetching data.");
            searchField.clear();
        });

        return ratingTask;
    }

    @FXML
    private void handleReset() {
        searchHistory.clear();
        movieTable.setVisible(false);
        movieTable.setManaged(false);

        resetButton.setVisible(false);
        resetButton.setManaged(false);

        posterImageView.setImage(null);
        posterBox.setVisible(false);
        posterBox.setManaged(false);

        statusLabel.setText("Table reset.");
    }

    @FXML
    public void initialize() {

        movieNameColumn.setCellValueFactory(cellData ->
                cellData.getValue().movieNameProperty());

        averageRatingColumn.setCellValueFactory(cellData ->
                cellData.getValue().averageRatingProperty());

        movieDescriptionColumn.setCellValueFactory(cellData ->
                cellData.getValue().movieDescriptionProperty());

        runtimeColumn.setCellValueFactory(cellData ->
                cellData.getValue().runtimeProperty());

        //Custom cell factory that handles text wrapping and formatting for the description
        movieDescriptionColumn.setCellFactory(col -> {
            TableCell<MovieResult, String> cell = new TableCell<>();
            Text text = new Text();

            text.setStyle("-fx-fill: white; -fx-font-size: 13px;");
            text.wrappingWidthProperty().bind(col.widthProperty().subtract(15));

            cell.setGraphic(text);
            cell.setPrefHeight(Control.USE_COMPUTED_SIZE);
            cell.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);

            cell.itemProperty().addListener((observable, oldValue, newValue) -> text.setText(newValue));

            return cell;

        });

        moreColumn.setCellFactory(column -> new TableCell<>() {

            private final Button moreButton = new Button("More");

            {
                moreButton.setOnAction(event -> {
                    MovieResult movie = getTableView().getItems().get(getIndex());

                    MovieDetailsView detailsView = new MovieDetailsView();
                    detailsView.show(movie.movieNameProperty().get(), movie.getImdbId());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(moreButton);
                }
            }
        });

        movieTable.setItems(searchHistory);

        //Tells the TableView to dynamically wrap each row to the necessary height
        movieTable.setFixedCellSize(Region.USE_COMPUTED_SIZE);

        movieTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }
}
