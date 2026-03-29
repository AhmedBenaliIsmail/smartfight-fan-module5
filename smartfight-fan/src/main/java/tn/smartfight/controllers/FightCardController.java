package tn.smartfight.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.web.WebView;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import tn.smartfight.models.Event;
import tn.smartfight.models.FightHighlight;
import tn.smartfight.models.FightResult;
import tn.smartfight.models.FightStatsRow;
import tn.smartfight.services.EventService;
import tn.smartfight.services.FightCardService;
import tn.smartfight.services.FightHighlightService;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Left panel: list of public events.
 * Right panel: post-fight tabs (who vs who + stats).
 */
public class FightCardController {

    // FXML references
    @FXML private ListView<Event> eventListView;
    @FXML private Label lblEventTitle;
    @FXML private Label lblEventMeta;
    @FXML private Label lblEventStatus;
    @FXML private VBox matchupsContainer;
    @FXML private VBox statsContainer;
    @FXML private Button btnShare;
    @FXML private ComboBox<String> cbDisciplineFilter;
    @FXML private TabPane tabsFightDetails;

    // ── Services ──────────────────────────────────────────────────────────────
    private final EventService eventService = new EventService();
    private final FightCardService fightCardService = new FightCardService();
    private final FightHighlightService fightHighlightService = new FightHighlightService();

    private List<Event> allEvents;
    private Event selectedEvent;

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        List<String> disciplines = eventService.getAllDisciplines();
        cbDisciplineFilter.setItems(FXCollections.observableArrayList(disciplines));
        cbDisciplineFilter.getSelectionModel().selectFirst();

        loadEvents("All Disciplines");

        eventListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        showFightCard(newVal);
                    }
                });

        cbDisciplineFilter.setOnAction(e -> loadEvents(cbDisciplineFilter.getValue()));
        btnShare.setOnAction(e -> shareCurrentEvent());

        eventListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Event item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                setGraphic(buildEventCell(item));
                setText(null);
                getStyleClass().add("event-list-cell");
            }
        });
    }

    // ── Event Loading ─────────────────────────────────────────────────────────

    private void loadEvents(String discipline) {
        allEvents = eventService.getAllPublicEvents();

        if (discipline != null && !discipline.equals("All Disciplines")) {
            allEvents = allEvents.stream()
                    .filter(e -> discipline.equals(e.getDisciplineName()))
                    .toList();
        }

        ObservableList<Event> obs = FXCollections.observableArrayList(allEvents);
        eventListView.setItems(obs);

        if (!obs.isEmpty()) {
            eventListView.getSelectionModel().selectFirst();
        } else {
            clearFightCard();
        }
    }

    // ── Fight Card Display ────────────────────────────────────────────────────

    private void showFightCard(Event event) {
        this.selectedEvent = event;

        lblEventTitle.setText(event.getName());
        lblEventMeta.setText(
                formatDate(event) + "  |  "
                        + nullSafe(event.getVenueName()) + ", " + nullSafe(event.getVenueCity())
                        + "  |  " + nullSafe(event.getDisciplineName())
                        + "  |  Capacity: " + event.getCapacity());
        lblEventStatus.setText(event.getStatus());
        lblEventStatus.getStyleClass().setAll("status-badge", "status-" + event.getStatus().toLowerCase());

        matchupsContainer.getChildren().clear();
        statsContainer.getChildren().clear();
        List<FightResult> results = fightCardService.getResultsForEvent(event.getId());
        List<FightStatsRow> statsRows = fightCardService.getStatsRowsForEvent(event.getId());

        renderWhoVsWhoTab(results, event);
        renderStatsTab(statsRows);

        if (tabsFightDetails != null) {
            tabsFightDetails.getSelectionModel().select(0);
        }
    }

    private void renderWhoVsWhoTab(List<FightResult> results, Event event) {
        if (results.isEmpty()) {
            Label empty = new Label("No completed fights for this event yet.");
            empty.getStyleClass().add("empty-label");
            matchupsContainer.getChildren().add(empty);
            return;
        }

        Label header = new Label("Who vs Who (Completed)");
        header.getStyleClass().add("section-header");
        matchupsContainer.getChildren().add(header);

        if (event.getDescription() != null && !event.getDescription().isBlank()) {
            Label desc = new Label(event.getDescription());
            desc.setWrapText(true);
            desc.getStyleClass().add("event-description");
            matchupsContainer.getChildren().add(desc);
        }

        for (FightResult result : results) {
            matchupsContainer.getChildren().add(buildWhoVsWhoCard(result));
        }
    }

    private void renderStatsTab(List<FightStatsRow> statsRows) {
        if (statsRows.isEmpty()) {
            Label empty = new Label("No post-fight statistics available yet.");
            empty.getStyleClass().add("empty-label");
            statsContainer.getChildren().add(empty);
            return;
        }

        Label header = new Label("Post-Fight Statistics");
        header.getStyleClass().add("section-header");
        statsContainer.getChildren().add(header);

        Map<Integer, List<FightStatsRow>> grouped = new LinkedHashMap<>();
        for (FightStatsRow row : statsRows) {
            grouped.computeIfAbsent(row.getFightResultId(), ignored -> new java.util.ArrayList<>()).add(row);
        }

        for (Map.Entry<Integer, List<FightStatsRow>> entry : grouped.entrySet()) {
            List<FightStatsRow> fightRows = entry.getValue();
            if (fightRows.isEmpty()) {
                continue;
            }

            VBox card = new VBox(8);
            card.setPadding(new Insets(12));
            card.setStyle("-fx-border-color: #ddd; -fx-border-radius: 8; -fx-background-color: #f9f9f9;");

            Label fightLabel = new Label(fightRows.get(0).getFightLabel());
            fightLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");
            card.getChildren().add(fightLabel);

            for (FightStatsRow row : fightRows) {
                Label fighterLine = new Label(String.format(
                        "%s [%s]  |  Strikes: %d/%d (%.1f%%)  |  TD: %d  |  Sub: %d  |  KD: %d",
                        nullSafe(row.getFighterName()),
                        nullSafe(row.getCorner()),
                        row.getStrikesLanded(),
                        row.getStrikesThrown(),
                        row.getStrikeAccuracy(),
                        row.getTakedowns(),
                        row.getSubmissions(),
                        row.getKnockdowns()
                ));
                fighterLine.setWrapText(true);
                card.getChildren().add(fighterLine);
            }

            statsContainer.getChildren().add(card);
        }
    }

    private VBox buildWhoVsWhoCard(FightResult result) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-border-color: #ddd; -fx-border-radius: 8; -fx-background-color: #f9f9f9;");

        Label title = new Label(nullSafe(result.getFighterRedName()) + " vs " + nullSafe(result.getFighterBlueName()));
        title.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        Label summary = new Label(result.getSummary());
        summary.setStyle("-fx-text-fill: #666;");

        FightHighlight existing = fightHighlightService.getByFightResultId(result.getId());
        String existingLocal = existing != null ? existing.getVideoLocalPath() : null;
        String existingUrl = existing != null ? existing.getVideoUrl() : null;

        String[] currentSourceRef = new String[]{resolveCurrentVideoSource(existing)};
        Label current = new Label("Current video: " + displayVideoSource(currentSourceRef[0]));
        current.setWrapText(true);

        TextField txtUrl = new TextField(existingUrl != null ? existingUrl : "");
        txtUrl.setPromptText("https://... (optional)");

        TextField txtLocal = new TextField(existingLocal != null ? existingLocal : "");
        txtLocal.setPromptText("C:\\videos\\fight.mp4 (optional)");

        Button btnBrowse = new Button("Browse");
        btnBrowse.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select highlight video");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Video files", "*.mp4", "*.mov", "*.mkv", "*.webm")
            );
            File selected = chooser.showOpenDialog(btnBrowse.getScene() != null ? btnBrowse.getScene().getWindow() : null);
            if (selected != null) {
                txtLocal.setText(selected.getAbsolutePath());
            }
        });

        Button btnSave = new Button("Save Video");
        Button btnWatch = new Button("Watch Video");
        Label status = new Label("");
        btnWatch.setDisable(!hasText(currentSourceRef[0]));

        btnWatch.setOnAction(e -> openVideoSourceInApp(currentSourceRef[0], status));

        btnSave.setOnAction(e -> {
            String urlInput = txtUrl.getText();
            String localInput = txtLocal.getText();

            if (!hasText(urlInput) && !hasText(localInput)) {
                status.setText("Enter a video URL or choose a local file.");
                status.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
                return;
            }

            if (hasText(urlInput) && !isHttpUrl(urlInput)) {
                status.setText("URL must start with http:// or https://");
                status.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
                return;
            }

            boolean saved = fightHighlightService.upsertHighlight(result.getId(), txtLocal.getText(), txtUrl.getText());
            if (saved) {
                FightHighlight updated = fightHighlightService.getByFightResultId(result.getId());
                currentSourceRef[0] = resolveCurrentVideoSource(updated);
                current.setText("Current video: " + displayVideoSource(currentSourceRef[0]));
                btnWatch.setDisable(!hasText(currentSourceRef[0]));
                status.setText("Saved");
                status.setStyle("-fx-text-fill: #0a7f1f; -fx-font-weight: bold;");
            } else {
                status.setText("Save failed");
                status.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
            }
        });

        HBox actions = new HBox(8, btnBrowse, btnSave, btnWatch, status);
        actions.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(title, summary, current, new Label("Video URL"), txtUrl,
                new Label("Local video path"), txtLocal, actions);
        return card;
    }

    private void clearFightCard() {
        lblEventTitle.setText("Select an event");
        lblEventMeta.setText("");
        lblEventStatus.setText("");
        matchupsContainer.getChildren().clear();
        statsContainer.getChildren().clear();
    }

    // ── UI Card Builders ──────────────────────────────────────────────────────

    private VBox buildEventCell(Event event) {
        VBox box = new VBox(3);
        box.setPadding(new Insets(8, 10, 8, 10));

        Label name = new Label(event.getName());
        name.getStyleClass().add("event-cell-name");
        name.setWrapText(true);

        Label date = new Label(formatDate(event));
        date.getStyleClass().add("event-cell-date");

        HBox statusRow = new HBox(6);
        Label status = new Label(event.getStatus());
        status.getStyleClass().setAll("status-badge-small", "status-" + event.getStatus().toLowerCase());

        Label discipline = new Label(nullSafe(event.getDisciplineName()));
        discipline.getStyleClass().add("discipline-tag");
        statusRow.getChildren().addAll(status, discipline);

        box.getChildren().addAll(name, date, statusRow);
        return box;
    }

    // ── Sharing ────────────────────────────────────────────────────────────────

    private void shareCurrentEvent() {
        if (selectedEvent == null) {
            return;
        }

        List<FightResult> results = fightCardService.getResultsForEvent(selectedEvent.getId());
        StringBuilder sb = new StringBuilder();
        sb.append("Fight Event: ").append(selectedEvent.getName()).append("\n");
        sb.append("Date: ").append(formatDate(selectedEvent)).append("\n");
        sb.append("Location: ").append(nullSafe(selectedEvent.getVenueName()))
                .append(", ").append(nullSafe(selectedEvent.getVenueCity())).append("\n");
        sb.append("Discipline: ").append(nullSafe(selectedEvent.getDisciplineName())).append("\n\n");

        if (!results.isEmpty()) {
            sb.append("COMPLETED FIGHTS:\n");
            for (FightResult result : results) {
                sb.append("  ").append(nullSafe(result.getFighterRedName()))
                        .append(" vs ")
                        .append(nullSafe(result.getFighterBlueName()))
                        .append(" - ").append(result.getSummary())
                        .append("\n");
            }
        } else {
            sb.append("No completed fights yet.\n");
        }

        ClipboardContent content = new ClipboardContent();
        content.putString(sb.toString());
        Clipboard.getSystemClipboard().setContent(content);

        showToast("Copied to clipboard");
    }

    private void showToast(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    // ── Utilities ─────────────────────────────────────────────────────────────

    private String formatDate(Event e) {
        if (e.getStartDate() == null) {
            return "TBD";
        }
        if (e.getStartDate().equals(e.getEndDate())) {
            return e.getStartDate().toString();
        }
        return e.getStartDate() + " -> " + e.getEndDate();
    }

    private String nullSafe(String s) {
        return s != null ? s : "-";
    }

    private String resolveCurrentVideoSource(FightHighlight highlight) {
        if (highlight == null) {
            return null;
        }
        if (hasText(highlight.getNormalizedSource())) {
            return highlight.getNormalizedSource().trim();
        }
        if (hasText(highlight.getVideoUrl())) {
            return highlight.getVideoUrl().trim();
        }
        if (hasText(highlight.getVideoLocalPath())) {
            return highlight.getVideoLocalPath().trim();
        }
        return null;
    }

    private String displayVideoSource(String source) {
        return hasText(source) ? source : "None";
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private boolean isHttpUrl(String value) {
        if (!hasText(value)) {
            return false;
        }
        String lower = value.trim().toLowerCase();
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    private void openVideoSourceInApp(String source, Label status) {
        if (!hasText(source)) {
            status.setText("No saved video yet.");
            status.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
            return;
        }

        String trimmedSource = source.trim();
        if (isHttpUrl(trimmedSource) && !isLikelyDirectMediaUrl(trimmedSource)) {
            openWebVideoWindow(trimmedSource);
            status.setText("Opened in in-app web player");
            status.setStyle("-fx-text-fill: #0a7f1f; -fx-font-weight: bold;");
            return;
        }

        String mediaUri = resolveMediaUri(source);
        if (!hasText(mediaUri)) {
            status.setText("Invalid video source.");
            status.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
            return;
        }

        try {
            openPlayerWindow(mediaUri, source);
            status.setText("Playing in app");
            status.setStyle("-fx-text-fill: #0a7f1f; -fx-font-weight: bold;");
        } catch (Exception ex) {
            status.setText("Could not start video player.");
            status.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
        }
    }

    private String resolveMediaUri(String source) {
        if (!hasText(source)) {
            return null;
        }

        String trimmed = source.trim();
        if (isHttpUrl(trimmed)) {
            return encodeUrl(trimmed);
        }

        File localVideo = new File(trimmed);
        if (!localVideo.exists()) {
            return null;
        }
        return localVideo.toURI().toString();
    }

    private String encodeUrl(String rawUrl) {
        int queryStart = rawUrl.indexOf('?');
        if (queryStart < 0) {
            return rawUrl.replace(" ", "%20");
        }

        String base = rawUrl.substring(0, queryStart).replace(" ", "%20");
        String query = rawUrl.substring(queryStart + 1);
        if (query.isBlank()) {
            return base;
        }

        StringBuilder encodedQuery = new StringBuilder();
        String[] pairs = query.split("&");
        for (int i = 0; i < pairs.length; i++) {
            if (i > 0) {
                encodedQuery.append('&');
            }
            String pair = pairs[i];
            int idx = pair.indexOf('=');
            if (idx < 0) {
                encodedQuery.append(URLEncoder.encode(pair, StandardCharsets.UTF_8));
            } else {
                String k = pair.substring(0, idx);
                String v = pair.substring(idx + 1);
                encodedQuery.append(URLEncoder.encode(k, StandardCharsets.UTF_8));
                encodedQuery.append('=');
                encodedQuery.append(URLEncoder.encode(v, StandardCharsets.UTF_8));
            }
        }
        return base + "?" + encodedQuery;
    }

    private boolean isLikelyDirectMediaUrl(String value) {
        if (!isHttpUrl(value)) {
            return false;
        }
        String lower = value.trim().toLowerCase();
        int q = lower.indexOf('?');
        String pathOnly = q >= 0 ? lower.substring(0, q) : lower;
        return pathOnly.endsWith(".mp4")
                || pathOnly.endsWith(".m4v")
                || pathOnly.endsWith(".mov")
                || pathOnly.endsWith(".m3u8")
                || pathOnly.endsWith(".mp3");
    }

    private void openPlayerWindow(String mediaUri, String displaySource) {
        Media media = new Media(mediaUri);
        MediaPlayer player = new MediaPlayer(media);
        MediaView mediaView = new MediaView(player);
        mediaView.setPreserveRatio(true);
        mediaView.setFitWidth(860);
        mediaView.setFitHeight(480);

        Label sourceLabel = new Label("Source: " + displayVideoSource(displaySource));
        sourceLabel.setWrapText(true);
        sourceLabel.setStyle("-fx-text-fill: #666;");

        Label playbackStatus = new Label("Loading...");

        Slider progress = new Slider(0, 100, 0);
        progress.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(progress, Priority.ALWAYS);

        Button btnPlayPause = new Button("Pause");
        btnPlayPause.setOnAction(e -> {
            MediaPlayer.Status mediaStatus = player.getStatus();
            if (mediaStatus == MediaPlayer.Status.PLAYING) {
                player.pause();
                btnPlayPause.setText("Play");
            } else {
                player.play();
                btnPlayPause.setText("Pause");
            }
        });

        Button btnRestart = new Button("Restart");
        btnRestart.setOnAction(e -> player.seek(javafx.util.Duration.ZERO));

        Button btnClose = new Button("Close");

        HBox controls = new HBox(8, btnPlayPause, btnRestart, btnClose);
        controls.setAlignment(Pos.CENTER_LEFT);

        VBox bottom = new VBox(8, playbackStatus, progress, controls);
        bottom.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        root.setTop(sourceLabel);
        root.setCenter(mediaView);
        root.setBottom(bottom);

        Stage stage = new Stage();
        stage.setTitle("Fight Highlight Player");
        if (eventListView != null && eventListView.getScene() != null) {
            stage.initOwner(eventListView.getScene().getWindow());
            stage.initModality(Modality.WINDOW_MODAL);
        }
        stage.setScene(new Scene(root, 920, 620));

        btnClose.setOnAction(e -> stage.close());

        player.setOnReady(() -> {
            javafx.util.Duration total = player.getTotalDuration();
            if (total != null && total.toSeconds() > 0) {
                progress.setMax(total.toSeconds());
            }
            playbackStatus.setText("Playing");
            player.play();
        });

        player.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            if (!progress.isValueChanging()) {
                progress.setValue(newTime.toSeconds());
            }
        });

        progress.valueChangingProperty().addListener((obs, wasChanging, isChanging) -> {
            if (!isChanging) {
                player.seek(javafx.util.Duration.seconds(progress.getValue()));
            }
        });

        player.setOnEndOfMedia(() -> {
            btnPlayPause.setText("Play");
            playbackStatus.setText("Finished");
        });

        player.setOnPaused(() -> playbackStatus.setText("Paused"));
        player.setOnPlaying(() -> {
            btnPlayPause.setText("Pause");
            playbackStatus.setText("Playing");
        });

        player.setOnError(() -> {
            playbackStatus.setText("Playback error");
            String err = player.getError() != null ? player.getError().getMessage() : "Unknown error";
            showToast("Playback failed: " + err);
            // Fallback for hosted video pages that are not direct media streams.
            if (isHttpUrl(mediaUri)) {
                openWebVideoWindow(mediaUri);
            }
        });

        stage.setOnCloseRequest(e -> {
            player.stop();
            player.dispose();
        });

        stage.show();
    }

    private void openWebVideoWindow(String url) {
        WebView webView = new WebView();
        webView.getEngine().load(url);

        BorderPane root = new BorderPane(webView);
        root.setPadding(new Insets(8));

        Stage stage = new Stage();
        stage.setTitle("Fight Highlight Web Player");
        if (eventListView != null && eventListView.getScene() != null) {
            stage.initOwner(eventListView.getScene().getWindow());
            stage.initModality(Modality.WINDOW_MODAL);
        }
        stage.setScene(new Scene(root, 1100, 720));
        stage.show();
    }
}
