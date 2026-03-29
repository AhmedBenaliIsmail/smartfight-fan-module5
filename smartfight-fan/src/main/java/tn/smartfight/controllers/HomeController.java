package tn.smartfight.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Button;

import java.io.IOException;

/**
 * Controls the main application shell: sidebar navigation + content area.
 * Each nav button loads a different FXML into the central content pane.
 */
public class HomeController {

    @FXML private StackPane contentArea;
    @FXML private Button btnEvents;
    @FXML private Button btnRankings;
    @FXML private Button btnCompare;
    @FXML private Button btnProfile;

    private Button activeButton;

    @FXML
    public void initialize() {
        // Start on the Events / Fight Cards view
        navigateTo("/tn/smartfight/views/FightCardView.fxml", btnEvents);
    }

    @FXML
    private void onEventsClicked() {
        navigateTo("/tn/smartfight/views/FightCardView.fxml", btnEvents);
    }

    @FXML
    private void onRankingsClicked() {
        navigateTo("/tn/smartfight/views/RankingsView.fxml", btnRankings);
    }

    @FXML
    private void onCompareClicked() {
        navigateTo("/tn/smartfight/views/CompareView.fxml", btnCompare);
    }

    @FXML
    private void onProfileClicked() {
        navigateToFighterProfile(btnProfile);
    }

    // ── Internal navigation helper ────────────────────────────────────────────

    private void navigateTo(String fxmlPath, Button source) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentArea.getChildren().setAll(view);

            // Update active button styling
            if (activeButton != null) activeButton.getStyleClass().remove("nav-active");
            source.getStyleClass().add("nav-active");
            activeButton = source;
        } catch (IOException e) {
            System.err.println("[HomeController] Failed to load view: " + fxmlPath);
            e.printStackTrace();
        }
    }

    private void navigateToFighterProfile(Button source) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/tn/smartfight/views/FighterProfileView.fxml"));
            Parent view = loader.load();

            FighterProfileController controller = loader.getController();
            controller.loadFighterProfile(1);

            contentArea.getChildren().setAll(view);
            if (activeButton != null) activeButton.getStyleClass().remove("nav-active");
            source.getStyleClass().add("nav-active");
            activeButton = source;
        } catch (IOException e) {
            System.err.println("[HomeController] Failed to load Fighter Profile view");
            e.printStackTrace();
        }
    }
}
