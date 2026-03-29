package tn.smartfight.controllers;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import tn.smartfight.models.Fighter;
import tn.smartfight.services.FighterProfileService;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

/**
 * Controls the Fighter Profile view.
 * Displays detailed fighter information including stats, ranking, and recent matches.
 */
public class FighterProfileController {

    private static final int PHOTO_CACHE_LIMIT = 20;
    private static final Path REMOTE_PHOTO_CACHE_DIR = Path.of(System.getProperty("user.home"), ".smartfight", "photo-cache");
    private static final Map<String, Image> PHOTO_CACHE = new LinkedHashMap<>(32, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Image> eldest) {
            return size() > PHOTO_CACHE_LIMIT;
        }
    };

    @FXML private Label lblFighterName;
    @FXML private Label lblNickname;
    @FXML private Label lblAge;
    @FXML private Label lblNationality;
    @FXML private Label lblWeightClass;
    @FXML private Label lblStatus;
    @FXML private Label lblRecord;
    @FXML private Label lblWinRate;

    @FXML private TextField txtNickname;
    @FXML private TextField txtNationality;
    @FXML private TextField txtPhotoUrl;
    @FXML private ComboBox<String> cbStatus;
    @FXML private Label lblEditFeedback;
    @FXML private Label lblPhotoPlaceholder;
    @FXML private Label lblPhotoStatus;
    @FXML private ImageView imgFighterPhoto;
    @FXML private Button btnChoosePhoto;
    @FXML private Button btnRetryPhoto;
    
    @FXML private Label lblPerformanceScore;
    @FXML private Label lblAggression;
    @FXML private Label lblDefense;
    @FXML private Label lblTechnique;
    @FXML private Label lblExperience;

    @FXML private Label lblCareerOfficialRecord;
    @FXML private Label lblCareerTotalFights;
    @FXML private Label lblCareerWinRate;
    @FXML private Label lblCareerFinishWins;
    @FXML private Label lblCareerDecisionWins;
    @FXML private Label lblCareerFinishRate;
    @FXML private Label lblCareerStrikeAccuracy;
    @FXML private Label lblCareerTotalTakedowns;

    @FXML private Label lblRankPosition;
    @FXML private Label lblRankPoints;
    @FXML private Label lblSeason;
    
    @FXML private VBox recentMatchesContainer;
    @FXML private ScrollPane matchesScrollPane;

    private FighterProfileService profileService;
    private int currentFighterId;

    @FXML
    public void initialize() {
        profileService = new FighterProfileService();

        if (cbStatus != null) {
            cbStatus.getItems().setAll(Arrays.asList("ACTIVE", "INACTIVE", "SUSPENDED"));
        }

        if (txtPhotoUrl != null) {
            txtPhotoUrl.setOnAction(event -> renderPhotoPreview(txtPhotoUrl.getText()));
        }

        try {
            Files.createDirectories(REMOTE_PHOTO_CACHE_DIR);
        } catch (IOException e) {
            showPhotoStatus("Remote image cache unavailable", false);
        }
    }

    /**
     * Loads and displays fighter profile data.
     */
    public void loadFighterProfile(int fighterId) {
        this.currentFighterId = fighterId;
        showEditFeedback("", true);
        
        Map<String, Object> profile = profileService.getFighterCompleteProfile(fighterId);
        if (profile.isEmpty()) {
            showError("Fighter not found");
            return;
        }

        // Display basic fighter info
        Fighter fighter = (Fighter) profile.get("fighter");
        if (fighter != null) {
            displayBasicInfo(fighter);
            displayRecord(fighter);
        }

        // Display career statistics
        displayCareerStatistics(profile);

        // Display performance scores
        displayPerformanceScores(profile);

        // Display ranking
        displayRanking(profile);

        // Display recent matches
        displayRecentMatches(fighterId);
    }

    /**
     * Displays basic fighter information.
     */
    private void displayBasicInfo(Fighter fighter) {
        lblFighterName.setText(fighter.getFirstName() + " " + fighter.getLastName());
        lblNickname.setText(fighter.getNickname() != null ? "\"" + fighter.getNickname() + "\"" : "N/A");
        lblAge.setText(fighter.getAge() >= 0 ? fighter.getAge() + " years old" : "N/A");
        lblNationality.setText(fighter.getNationality() != null && !fighter.getNationality().isBlank() ? fighter.getNationality() : "N/A");
        lblWeightClass.setText(fighter.getWeightClass() != null ? fighter.getWeightClass() : "N/A");
        lblStatus.setText(fighter.getStatus() != null ? fighter.getStatus() : "ACTIVE");

        if (txtNickname != null) {
            txtNickname.setText(fighter.getNickname() != null ? fighter.getNickname() : "");
        }
        if (txtNationality != null) {
            txtNationality.setText(fighter.getNationality() != null ? fighter.getNationality() : "");
        }
        if (txtPhotoUrl != null) {
            txtPhotoUrl.setText(fighter.getPhotoUrl() != null ? fighter.getPhotoUrl() : "");
        }
        if (cbStatus != null) {
            String status = fighter.getStatus() != null ? fighter.getStatus().trim().toUpperCase() : "ACTIVE";
            if (!cbStatus.getItems().contains(status)) {
                status = "ACTIVE";
            }
            cbStatus.setValue(status);
        }

        renderPhotoPreview(fighter.getPhotoUrl());

        applyStatusStyle(lblStatus.getText());
    }

    @FXML
    private void onChoosePhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose fighter photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp")
        );

        File selected = chooser.showOpenDialog(btnChoosePhoto != null && btnChoosePhoto.getScene() != null
                ? btnChoosePhoto.getScene().getWindow()
                : null);
        if (selected == null) {
            return;
        }

        String absolutePath = selected.getAbsolutePath();
        if (!isValidPhotoSource(absolutePath)) {
            showEditFeedback("Selected file is not a supported image", false);
            return;
        }
        if (txtPhotoUrl != null) {
            txtPhotoUrl.setText(absolutePath);
        }
        renderPhotoPreview(absolutePath);
        showPhotoStatus("Photo selected", true);
    }

    @FXML
    private void onRemovePhoto() {
        if (txtPhotoUrl != null) {
            txtPhotoUrl.setText("");
        }
        renderPhotoPreview(null);
        showPhotoStatus("Photo removed from preview", true);
        showEditFeedback("Photo cleared. Click Save to persist.", true);
    }

    @FXML
    private void onRetryPhoto() {
        String source = txtPhotoUrl != null ? normalizeText(txtPhotoUrl.getText()) : null;
        if (source == null) {
            showPhotoStatus("No photo source to retry", false);
            return;
        }

        if (source.toLowerCase().startsWith("http://") || source.toLowerCase().startsWith("https://")) {
            Path cached = getRemoteCachePath(source);
            try {
                Files.deleteIfExists(cached);
            } catch (IOException ignored) {
                // Best-effort cleanup before retrying network fetch.
            }
            synchronized (PHOTO_CACHE) {
                PHOTO_CACHE.remove(cached.toUri().toString());
            }
        }

        renderPhotoPreview(source);
        showPhotoStatus("Retry complete", true);
    }

    @FXML
    private void onSaveProfile() {
        if (currentFighterId <= 0) {
            showEditFeedback("No fighter selected", false);
            return;
        }

        String nickname = txtNickname != null ? txtNickname.getText() : null;
        String nationality = txtNationality != null ? txtNationality.getText() : null;
        String photoUrl = txtPhotoUrl != null ? txtPhotoUrl.getText() : null;
        String status = cbStatus != null ? cbStatus.getValue() : null;

        nickname = normalizeText(nickname);
        nationality = normalizeText(nationality);
        photoUrl = normalizeText(photoUrl);
        status = status != null ? status.trim().toUpperCase() : null;

        if (status == null || !Arrays.asList("ACTIVE", "INACTIVE", "SUSPENDED").contains(status)) {
            showEditFeedback("Invalid status selected", false);
            return;
        }

        if (nationality != null && nationality.length() > 100) {
            showEditFeedback("Nationality is too long", false);
            return;
        }

        if (nickname != null && nickname.length() > 100) {
            showEditFeedback("Nickname is too long", false);
            return;
        }

        if (photoUrl != null && photoUrl.length() > 255) {
            showEditFeedback("Photo path is too long", false);
            return;
        }

        if (photoUrl != null && !isValidPhotoSource(photoUrl)) {
            showEditFeedback("Photo must be a valid local image path or image URL", false);
            return;
        }

        Fighter fighter = new Fighter();
        fighter.setId(currentFighterId);
        fighter.setNickname(nickname);
        fighter.setNationality(nationality);
        fighter.setPhotoUrl(photoUrl);
        fighter.setStatus(status);

        boolean updated = profileService.updateFighterInfo(fighter);
        if (!updated) {
            showEditFeedback("Failed to save profile", false);
            return;
        }

        lblNickname.setText(nickname != null ? "\"" + nickname + "\"" : "N/A");
        lblNationality.setText(nationality != null ? nationality : "N/A");
        lblStatus.setText(status);
        renderPhotoPreview(photoUrl);
        applyStatusStyle(status);
        showEditFeedback("Profile updated", true);
    }

    /**
     * Displays fighter's record.
     */
    private void displayRecord(Fighter fighter) {
        lblRecord.setText(String.format("Record: %d-%d-%d", fighter.getWins(), fighter.getLosses(), fighter.getDraws()));
        lblWinRate.setText("Win Rate: " + fighter.getWinRate());
    }

    @SuppressWarnings("unchecked")
    private void displayCareerStatistics(Map<String, Object> profile) {
        Map<String, Object> stats = (Map<String, Object>) profile.get("career_stats");
        if (stats == null) {
            stats = java.util.Collections.emptyMap();
        }

        int wins = ((Number) stats.getOrDefault("wins", 0)).intValue();
        int losses = ((Number) stats.getOrDefault("losses", 0)).intValue();
        int draws = ((Number) stats.getOrDefault("draws", 0)).intValue();
        int officialTotal = ((Number) stats.getOrDefault("official_total_fights", 0)).intValue();
        int loggedTotal = ((Number) stats.getOrDefault("logged_total_fights", 0)).intValue();
        int finishWins = ((Number) stats.getOrDefault("finish_wins", 0)).intValue();
        int decisionWins = ((Number) stats.getOrDefault("decision_wins", 0)).intValue();
        int takedowns = ((Number) stats.getOrDefault("total_takedowns", 0)).intValue();

        double winRate = ((Number) stats.getOrDefault("win_rate", 0.0)).doubleValue();
        double finishRate = ((Number) stats.getOrDefault("finish_rate", 0.0)).doubleValue();
        double strikeAccuracy = ((Number) stats.getOrDefault("strike_accuracy", 0.0)).doubleValue();

        if (lblCareerOfficialRecord != null) {
            lblCareerOfficialRecord.setText(String.format("%d-%d-%d", wins, losses, draws));
        }
        if (lblCareerTotalFights != null) {
            lblCareerTotalFights.setText(String.format("%d (logged: %d)", officialTotal, loggedTotal));
        }
        if (lblCareerWinRate != null) {
            lblCareerWinRate.setText(String.format("%.1f%%", winRate));
        }
        if (lblCareerFinishWins != null) {
            lblCareerFinishWins.setText(String.valueOf(finishWins));
        }
        if (lblCareerDecisionWins != null) {
            lblCareerDecisionWins.setText(String.valueOf(decisionWins));
        }
        if (lblCareerFinishRate != null) {
            lblCareerFinishRate.setText(String.format("%.1f%%", finishRate));
        }
        if (lblCareerStrikeAccuracy != null) {
            lblCareerStrikeAccuracy.setText(String.format("%.1f%%", strikeAccuracy));
        }
        if (lblCareerTotalTakedowns != null) {
            lblCareerTotalTakedowns.setText(String.valueOf(takedowns));
        }
    }

    /**
     * Displays performance scores.
     */
    private void displayPerformanceScores(Map<String, Object> profile) {
        Object perfScore = profile.get("performance_score");
        if (perfScore != null) {
            lblPerformanceScore.setText(String.format("%.2f", (Double) perfScore));
        }

        Object aggression = profile.get("aggression");
        if (aggression != null) {
            lblAggression.setText(String.format("%.2f/10", (Double) aggression));
        }

        Object defense = profile.get("defense");
        if (defense != null) {
            lblDefense.setText(String.format("%.2f/10", (Double) defense));
        }

        Object technique = profile.get("technique");
        if (technique != null) {
            lblTechnique.setText(String.format("%.2f/10", (Double) technique));
        }

        Object experience = profile.get("experience");
        if (experience != null) {
            lblExperience.setText(String.format("%.2f/10", (Double) experience));
        }
    }

    /**
     * Displays ranking information.
     */
    private void displayRanking(Map<String, Object> profile) {
        Object rankPos = profile.get("rank_position");
        if (rankPos != null) {
            lblRankPosition.setText("#" + rankPos);
        } else {
            lblRankPosition.setText("Unranked");
        }

        Object rankPts = profile.get("rank_points");
        if (rankPts != null) {
            lblRankPoints.setText(String.format("%.2f pts", (Double) rankPts));
        }

        Object season = profile.get("season");
        if (season != null) {
            lblSeason.setText("Season: " + season);
        }
    }

    /**
     * Displays fighter's recent matches.
     */
    @SuppressWarnings("unchecked")
    private void displayRecentMatches(int fighterId) {
        recentMatchesContainer.getChildren().clear();

        List<Map<String, Object>> matches = profileService.getRecentMatches(fighterId);
        
        if (matches.isEmpty()) {
            Label noMatches = new Label("No recent matches");
            noMatches.setStyle("-fx-text-fill: #888; -fx-font-size: 14;");
            recentMatchesContainer.getChildren().add(noMatches);
            return;
        }

        for (Map<String, Object> match : matches) {
            HBox matchBox = createMatchBox(match);
            recentMatchesContainer.getChildren().add(matchBox);
        }
    }

    /**
     * Creates a match display box.
     */
    private HBox createMatchBox(Map<String, Object> match) {
        HBox box = new HBox(15);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-color: #f9f9f9;");

        String opponentName = (String) match.get("opponent_name");
        String result = (String) match.get("result");
        Object date = match.get("date");
        Integer winnerId = (Integer) match.get("winner_id");
        Integer currentId = currentFighterId;

        Label lblOpponent = new Label("vs " + opponentName);
        lblOpponent.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        String resultStyle = winnerId != null && winnerId.equals(currentId) 
            ? "-fx-text-fill: #00aa00; -fx-font-weight: bold;" 
            : "-fx-text-fill: #aa0000; -fx-font-weight: bold;";
        
        Label lblResult = new Label(result != null ? result.toUpperCase() : "N/A");
        lblResult.setStyle(resultStyle);

        Label lblDate = new Label(date != null ? date.toString() : "N/A");
        lblDate.setStyle("-fx-text-fill: #666; -fx-font-size: 12;");

        box.getChildren().addAll(lblOpponent, lblResult, lblDate);
        return box;
    }

    /**
     * Displays error message.
     */
    private void showError(String message) {
        Label errorLabel = new Label("ERROR: " + message);
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14;");
        recentMatchesContainer.getChildren().clear();
        recentMatchesContainer.getChildren().add(errorLabel);
    }

    private String normalizeText(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private void applyStatusStyle(String status) {
        String statusUpper = status != null ? status.toUpperCase() : "ACTIVE";
        String color = switch (statusUpper) {
            case "INACTIVE" -> "#888888";
            case "SUSPENDED" -> "#cc0000";
            default -> "#00aa00";
        };
        lblStatus.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
    }

    private void showEditFeedback(String message, boolean success) {
        if (lblEditFeedback == null) {
            return;
        }
        lblEditFeedback.setText(message);
        lblEditFeedback.setStyle(success
                ? "-fx-text-fill: #0a7f1f; -fx-font-size: 12; -fx-font-weight: bold;"
                : "-fx-text-fill: #b00020; -fx-font-size: 12; -fx-font-weight: bold;");
    }

    private void renderPhotoPreview(String photoUrl) {
        if (imgFighterPhoto == null || lblPhotoPlaceholder == null) {
            return;
        }

        imgFighterPhoto.setImage(null);
        imgFighterPhoto.setVisible(false);
        lblPhotoPlaceholder.setVisible(true);
        lblPhotoPlaceholder.setText(getNameInitials());

        String source = normalizeText(photoUrl);
        if (source == null) {
            showPhotoStatus("Using initials placeholder", true);
            return;
        }

        String imageSource = resolveImageSource(source);
        if (imageSource == null) {
            showPhotoStatus("Invalid image source", false);
            return;
        }

        try {
            Image image = getOrLoadImage(imageSource);
            if (image != null && !image.isError()) {
                imgFighterPhoto.setImage(image);
                imgFighterPhoto.setVisible(true);
                lblPhotoPlaceholder.setVisible(false);
                showPhotoStatus("Preview ready", true);
            } else {
                showPhotoStatus("Image failed to load", false);
            }
        } catch (Exception ignored) {
            // Keep placeholder visible if image cannot be loaded.
            showPhotoStatus("Image preview failed", false);
        }
    }

    private String getNameInitials() {
        String fullName = lblFighterName != null ? normalizeText(lblFighterName.getText()) : null;
        if (fullName == null) {
            return "NA";
        }

        String[] parts = fullName.split("\\s+");
        StringBuilder initials = new StringBuilder();
        for (String part : parts) {
            if (!part.isBlank()) {
                initials.append(Character.toUpperCase(part.charAt(0)));
                if (initials.length() == 2) {
                    break;
                }
            }
        }
        return initials.length() > 0 ? initials.toString() : "NA";
    }

    private boolean isValidPhotoSource(String source) {
        return resolveImageSource(normalizeText(source)) != null;
    }

    private String resolveImageSource(String source) {
        if (source == null) {
            return null;
        }

        String lower = source.toLowerCase();
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            if (!hasSupportedImageExtension(source)) {
                return null;
            }
            try {
                new URI(source);
                Path cachedPath = cacheRemoteImage(source);
                if (cachedPath == null || !Files.exists(cachedPath)) {
                    return null;
                }
                return cachedPath.toUri().toString();
            } catch (URISyntaxException e) {
                return null;
            }
        }

        if (lower.startsWith("file:")) {
            try {
                File file = new File(new URI(source));
                if (!file.exists() || !file.isFile() || !hasSupportedImageExtension(file.getName())) {
                    return null;
                }
                return file.toURI().toString();
            } catch (Exception e) {
                return null;
            }
        }

        File file = new File(source);
        if (!file.exists() || !file.isFile() || !hasSupportedImageExtension(file.getName())) {
            return null;
        }
        return file.toURI().toString();
    }

    private boolean hasSupportedImageExtension(String value) {
        String fileName = value;
        int queryIdx = fileName.indexOf('?');
        if (queryIdx >= 0) {
            fileName = fileName.substring(0, queryIdx);
        }
        String lower = fileName.toLowerCase();
        return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                || lower.endsWith(".gif") || lower.endsWith(".webp");
    }

    private Image getOrLoadImage(String imageSource) {
        synchronized (PHOTO_CACHE) {
            Image cached = PHOTO_CACHE.get(imageSource);
            if (cached != null) {
                return cached;
            }
        }

        Image loaded = new Image(imageSource, true);
        if (!loaded.isError()) {
            synchronized (PHOTO_CACHE) {
                PHOTO_CACHE.put(imageSource, loaded);
            }
        }
        return loaded;
    }

    private Path cacheRemoteImage(String remoteUrl) {
        try {
            Files.createDirectories(REMOTE_PHOTO_CACHE_DIR);
            Path target = getRemoteCachePath(remoteUrl);
            if (Files.exists(target) && Files.size(target) > 0) {
                return target;
            }

            try (InputStream in = new URL(remoteUrl).openStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return target;
        } catch (Exception e) {
            return null;
        }
    }

    private Path getRemoteCachePath(String remoteUrl) {
        String extension = extractExtension(remoteUrl);
        String fileName = hash(remoteUrl) + extension;
        return REMOTE_PHOTO_CACHE_DIR.resolve(fileName);
    }

    private String extractExtension(String value) {
        String normalized = value;
        int queryIdx = normalized.indexOf('?');
        if (queryIdx >= 0) {
            normalized = normalized.substring(0, queryIdx);
        }
        int dot = normalized.lastIndexOf('.');
        if (dot < 0) {
            return ".img";
        }
        return normalized.substring(dot).toLowerCase();
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes());
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return Integer.toHexString(value.hashCode());
        }
    }

    private void showPhotoStatus(String message, boolean success) {
        if (lblPhotoStatus == null) {
            return;
        }
        lblPhotoStatus.setText(message);
        lblPhotoStatus.setStyle(success
                ? "-fx-text-fill: #2f7d32; -fx-font-size: 11;"
                : "-fx-text-fill: #b00020; -fx-font-size: 11;");
    }
}

