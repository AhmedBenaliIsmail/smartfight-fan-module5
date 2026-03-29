package tn.smartfight.controllers;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import tn.smartfight.models.Ranking;
import tn.smartfight.services.RankingService;

import java.util.List;

/**
 * Displays the fighter rankings table, filterable by discipline and season.
 * Supports social sharing of the current standings.
 */
public class RankingsController {

    // ── FXML Refs ─────────────────────────────────────────────────────────────
    @FXML private ComboBox<String>               cbDiscipline;
    @FXML private TableView<Ranking>             rankingsTable;
    @FXML private TableColumn<Ranking, String>   colRank;
    @FXML private TableColumn<Ranking, String>   colFighter;
    @FXML private TableColumn<Ranking, String>   colNickname;
    @FXML private TableColumn<Ranking, String>   colRecord;
    @FXML private TableColumn<Ranking, Double>   colPoints;
    @FXML private TableColumn<Ranking, String>   colWeightClass;
    @FXML private TableColumn<Ranking, String>   colDiscipline;
    @FXML private Button                         btnShare;
    @FXML private Label                          lblCount;

    // ── Services ──────────────────────────────────────────────────────────────
    private final RankingService rankingService = new RankingService();

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        setupTableColumns();

        // Load discipline filter options
        List<String> disciplines = rankingService.getDisciplineNamesInRankings();
        cbDiscipline.setItems(FXCollections.observableArrayList(disciplines));
        cbDiscipline.getSelectionModel().selectFirst();

        // Load rankings
        loadRankings();

        cbDiscipline.setOnAction(e -> loadRankings());
        btnShare.setOnAction(e -> shareRankings());

        // Row selection styling for top-3
        rankingsTable.setRowFactory(tv -> new TableRow<Ranking>() {
            @Override
            protected void updateItem(Ranking item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("rank-gold", "rank-silver", "rank-bronze");
                if (!empty && item != null) {
                    switch (item.getRankPosition()) {
                        case 1 -> getStyleClass().add("rank-gold");
                        case 2 -> getStyleClass().add("rank-silver");
                        case 3 -> getStyleClass().add("rank-bronze");
                    }
                }
            }
        });
    }

    // ── Table Setup ───────────────────────────────────────────────────────────

    private void setupTableColumns() {
        colRank.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getRankBadge()));

        colFighter.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getFighterName()));

        colNickname.setCellValueFactory(cell -> {
            String nick = cell.getValue().getFighterNickname();
            return new SimpleStringProperty(nick != null ? "\"" + nick + "\"" : "—");
        });

        colRecord.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getRecord()));

        colPoints.setCellValueFactory(cell ->
                new SimpleDoubleProperty(cell.getValue().getPoints()).asObject());

        colWeightClass.setCellValueFactory(cell -> {
            String wc = cell.getValue().getWeightClass();
            return new SimpleStringProperty(wc != null ? wc : "—");
        });

        colDiscipline.setCellValueFactory(cell -> {
            String d = cell.getValue().getDisciplineName();
            return new SimpleStringProperty(d != null ? d : "—");
        });

        // Center-align rank column
        colRank.setStyle("-fx-alignment: CENTER;");
        colPoints.setStyle("-fx-alignment: CENTER-RIGHT;");
    }

    // ── Data Loading ──────────────────────────────────────────────────────────

    private void loadRankings() {
        String discipline = cbDiscipline.getValue();
        List<Ranking> rankings = rankingService.getRankings(discipline);
        rankingsTable.setItems(FXCollections.observableArrayList(rankings));
        lblCount.setText(rankings.size() + " fighters ranked");
    }

    // ── Social Sharing ────────────────────────────────────────────────────────

    private void shareRankings() {
        String discipline = cbDiscipline.getValue();
        List<Ranking> rankings = rankingService.getRankings(discipline);

        if (rankings.isEmpty()) return;

        StringBuilder sb = new StringBuilder();
        sb.append("🏆 FightSphere AI — Current Rankings\n");
        if (discipline != null && !discipline.equals("All Disciplines")) {
            sb.append("🥊 Discipline: ").append(discipline).append("\n");
        }
        sb.append("─────────────────────────\n");

        for (Ranking r : rankings) {
            sb.append(String.format("%-5s %-22s %s pts   %s\n",
                    r.getRankBadge(),
                    r.getFighterName(),
                    String.format("%.0f", r.getPoints()),
                    r.getRecord()));
        }
        sb.append("\n#FightSphereAI #Rankings #Tunisia");

        ClipboardContent content = new ClipboardContent();
        content.putString(sb.toString());
        Clipboard.getSystemClipboard().setContent(content);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Shared!");
        alert.setHeaderText(null);
        alert.setContentText("Rankings copied to clipboard! 🏆");
        alert.show();
    }
}
