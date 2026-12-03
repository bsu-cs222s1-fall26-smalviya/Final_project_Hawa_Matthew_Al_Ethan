package edu.bsu.cs222;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxAssert;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.matcher.control.LabeledMatchers;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import org.testfx.util.WaitForAsyncUtils;
import javafx.scene.control.ComboBox;
import java.util.List;

import java.net.URL;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(ApplicationExtension.class)
public class MovieFinderControllerTest {

    //Allows configuration of UI window duration
    @AfterEach
    void pauseWhenInspecting(FxRobot robot) {
        long holdMs = Long.getLong("ui.hold.ms", 0L);

        if (holdMs > 0) {
            robot.sleep(holdMs);
        }
    }

    @Start
    @SuppressWarnings("unused")
    public void start(Stage stage) throws Exception {

        URL fxmlLocation = Objects.requireNonNull(
                getClass().getResource("/movieFinderUI.fxml"),
                "Cannot find /movieFinderUI.fxml resource!"
        );

        Parent root = FXMLLoader.load(fxmlLocation);
        stage.setScene(new Scene(root));
        stage.show();
    }


    @Test
    public void testEmptySearchDisplaysError(FxRobot robot) {
        robot.interact(() -> {
            Button searchButton = robot.lookup("#searchButton")
                    .queryAs(Button.class);
            searchButton.fire();
        });

        FxAssert.verifyThat("#statusLabel",
                LabeledMatchers.hasText("Please enter a movie title."));
    }

    @Test
    public void testUserTypesMovieAndSearches(FxRobot robot) throws Exception {
        robot.clickOn("#searchButton");
        robot.sleep(1000);

        robot.interact(() -> {
            TextField searchField = robot.lookup("#searchField")
                    .queryAs(TextField.class);
            searchField.setText("Inception");
        });

        robot.interact(() -> {
            Button searchButton = robot.lookup("#searchButton")
                    .queryAs(Button.class);
            searchButton.fire();
        });

        WaitForAsyncUtils.waitFor(
                15,
                TimeUnit.SECONDS,
                () -> robot.lookup("#movieChoices").tryQuery().isPresent()
        );

        robot.interact(() -> {
            Button cancelButton = robot.lookup("#cancelMovieButton")
                    .queryAs(Button.class);
            cancelButton.fire();
        });
    }

    @Test
    public void testMovieSelectionPopup(FxRobot robot) throws Exception {

        robot.interact(() -> {
            TextField searchField = robot.lookup("#searchField")
                    .queryAs(TextField.class);

            searchField.setText("The Lion King");

            Button searchButton = robot.lookup("#searchButton")
                    .queryAs(Button.class);

            searchButton.fire();
        });

        WaitForAsyncUtils.waitFor(15, TimeUnit.SECONDS,
                () -> robot.lookup("#movieChoices").tryQuery().isPresent());

        ComboBox<?> movieChoices = robot.lookup("#movieChoices")
                .queryAs(ComboBox.class);

        assertTrue(movieChoices.getItems().size() > 1);

        assertTrue(movieChoices.getItems().stream()
                .anyMatch(movie -> movie.toString().equals("The Lion King (1994)")));

        assertTrue(movieChoices.getItems().stream()
                .anyMatch(movie -> movie.toString().equals("The Lion King (2019)")));

        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
                () -> robot.lookup("#cancelMovieButton").tryQuery().isPresent());

        robot.interact(() -> {
            Button cancelButton = robot.lookup("#cancelMovieButton")
                    .queryAs(Button.class);
            cancelButton.fire();
        });
    }

    @Test
    public void testMissingDescription(FxRobot robot) throws Exception {
        MovieDescriptionAPI missingDescriptionAPI = new MovieDescriptionAPI() {
            @Override
            public String gatherMovieDescriptionById(String imdbId) {
                return null;
            }
        };

        AverageRatingCalculator fixedRatingCalculator = new AverageRatingCalculator() {
            @Override
            public double getMovieAverageById(String imdbId) {
                return 85.0;
            }
        };

        Parent root = loadRootWithDependencies(missingDescriptionAPI, fixedRatingCalculator);
        showInNewStage(robot, root);

        TextField searchField = (TextField) root.lookup("#searchField");
        Button searchButton = (Button) root.lookup("#searchButton");
        Label statusLabel = (Label) root.lookup("#statusLabel");

        @SuppressWarnings("unchecked")
        TableView<MovieResult> movieTable =
                (TableView<MovieResult>) root.lookup("#movieTable");

        robot.interact(() -> {
            searchField.setText("Inception");
            searchButton.fire();
        });

        WaitForAsyncUtils.waitFor(15, TimeUnit.SECONDS,
                () -> robot.lookup("#movieChoices").tryQuery().isPresent());

        robot.clickOn("OK");

        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
                () -> !movieTable.getItems().isEmpty());

        WaitForAsyncUtils.waitForFxEvents();

        assertEquals("Loaded Inception (2010) (no description found).",
                statusLabel.getText());

        assertTrue(movieTable.isVisible());
        assertEquals(1, movieTable.getItems().size());

        assertEquals("No description found",
                movieTable.getItems().getFirst().movieDescriptionProperty().get());

        assertEquals("", searchField.getText());
    }

    private Parent loadRootWithDependencies(
            MovieDescriptionAPI descriptionAPI,
            AverageRatingCalculator ratingCalculator
    )
            throws Exception {
        URL fxmlLocation = Objects.requireNonNull(
                getClass().getResource("/movieFinderUI.fxml"),
                "Cannot find /movieFinderUI.fxml resource!"
        );

        FXMLLoader loader = new FXMLLoader(fxmlLocation);
        loader.setControllerFactory(type -> {

            if (type == MovieFinderController.class) {
                return new MovieFinderController(
                        new MovieSearchService(),
                        descriptionAPI,
                        ratingCalculator
                );
            }

            try {
                return type.getDeclaredConstructor().newInstance();
            }
            catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        return loader.load();
    }

    private void showInNewStage(FxRobot robot, Parent root) {
        robot.interact(() -> {
            Stage testStage = new Stage();
            testStage.setScene(new Scene(root));
            testStage.show();
        });
    }
}
