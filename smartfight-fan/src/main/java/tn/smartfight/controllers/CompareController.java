package tn.smartfight.controllers;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import tn.smartfight.models.Fighter;
import tn.smartfight.models.PerformanceScore;
import tn.smartfight.services.FighterService;

import java.util.List;

public class CompareController {

    @FXML private ComboBox<Fighter> cbFighter1;
    @FXML private ComboBox<Fighter> cbFighter2;
    @FXML private Button            btnCompare;
    @FXML private Button            btnShare;
    @FXML private VBox              compareContainer;
    @FXML private Label             lblWinProb1;
    @FXML private Label             lblWinProb2;
    @FXML private HBox              winProbBar;

    private final FighterService fighterService = new FighterService();
    private Fighter fighter1, fighter2;
    private PerformanceScore ps1, ps2;

    @FXML
    public void initialize() {
        List<Fighter> fighters = fighterService.getAllActiveFighters();
        cbFighter1.getItems().addAll(fighters);
        cbFighter2.getItems().addAll(fighters);

        btnCompare.setOnAction(e -> runComparison());
        btnShare.setOnAction(e -> shareComparison());
        btnShare.setDisable(true);

        if (fighters.size() >= 2) {
            cbFighter1.getSelectionModel().select(0);
            cbFighter2.getSelectionModel().select(1);
        }

        Label hint = new Label("Select two fighters above and click  ⚔  Compare");
        hint.getStyleClass().add("empty-label");
        hint.setStyle("-fx-font-size: 15px; -fx-padding: 60px;");
        compareContainer.setAlignment(Pos.CENTER);
        compareContainer.getChildren().add(hint);
    }

    private void runComparison() {
        fighter1 = cbFighter1.getValue();
        fighter2 = cbFighter2.getValue();
        if (fighter1 == null || fighter2 == null) { showAlert("Please select two fighters."); return; }
        if (fighter1.getId() == fighter2.getId()) { showAlert("Please select two different fighters."); return; }
        ps1 = fighterService.getPerformanceScore(fighter1.getId());
        ps2 = fighterService.getPerformanceScore(fighter2.getId());
        buildCompareUI();
        btnShare.setDisable(false);
    }

    private void buildCompareUI() {
        compareContainer.getChildren().clear();
        compareContainer.setAlignment(Pos.TOP_CENTER);
        compareContainer.setSpacing(2);

        compareContainer.getChildren().add(buildHeader());
        compareContainer.getChildren().add(buildSectionLabel("PERFORMANCE STATS"));

        // Use the LARGER of the two values as max so bars are relative to each other
        double fpiMax   = Math.max(ps1.getScore(),             Math.max(ps2.getScore(),             1));
        double aggMax   = Math.max(ps1.getAggression(),        Math.max(ps2.getAggression(),        1));
        double defMax   = Math.max(ps1.getDefense(),           Math.max(ps2.getDefense(),           1));
        double techMax  = Math.max(ps1.getTechnique(),         Math.max(ps2.getTechnique(),         1));
        double expMax   = Math.max(ps1.getExperience(),        Math.max(ps2.getExperience(),        1));
        double fightMax = Math.max(fighter1.getTotalFights(),  Math.max(fighter2.getTotalFights(),  1));
        double wr1 = fighter1.getTotalFights() > 0 ? (fighter1.getWins() * 100.0 / fighter1.getTotalFights()) : 0;
        double wr2 = fighter2.getTotalFights() > 0 ? (fighter2.getWins() * 100.0 / fighter2.getTotalFights()) : 0;

        compareContainer.getChildren().addAll(
                buildStatRow("FPI Score",    ps1.getScore(),             ps2.getScore(),             fpiMax),
                buildStatRow("Aggression",   ps1.getAggression(),        ps2.getAggression(),        aggMax),
                buildStatRow("Defense",      ps1.getDefense(),           ps2.getDefense(),           defMax),
                buildStatRow("Technique",    ps1.getTechnique(),         ps2.getTechnique(),         techMax),
                buildStatRow("Experience",   ps1.getExperience(),        ps2.getExperience(),        expMax),
                buildStatRow("Total Fights", fighter1.getTotalFights(),  fighter2.getTotalFights(),  fightMax),
                buildStatRow("Win Rate %",   wr1,                        wr2,                        100)
        );

        compareContainer.getChildren().add(buildSectionLabel("WIN PROBABILITY  (AI Estimate)"));
        compareContainer.getChildren().add(buildWinProbSection());
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private HBox buildHeader() {
        HBox header = new HBox(0);
        header.setAlignment(Pos.CENTER);

        VBox leftCard  = buildFighterCard(fighter1, ps1, true);
        VBox rightCard = buildFighterCard(fighter2, ps2, false);

        VBox vsBox = new VBox();
        vsBox.setAlignment(Pos.CENTER);
        vsBox.setMinWidth(70);
        vsBox.setMaxWidth(70);
        Label vs = new Label("VS");
        vs.getStyleClass().add("vs-label");
        vsBox.getChildren().add(vs);

        HBox.setHgrow(leftCard,  Priority.ALWAYS);
        HBox.setHgrow(rightCard, Priority.ALWAYS);
        header.getChildren().addAll(leftCard, vsBox, rightCard);
        return header;
    }

    private VBox buildFighterCard(Fighter f, PerformanceScore ps, boolean isLeft) {
        VBox box = new VBox(5);
        box.setPadding(new Insets(18, 22, 18, 22));
        box.getStyleClass().addAll("fighter-header-card", isLeft ? "corner-red" : "corner-blue");
        box.setAlignment(isLeft ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        Label name = new Label(f.getFullName());
        name.getStyleClass().add("fighter-name");
        name.setWrapText(true);

        Label nick = new Label(f.getNickname() != null && !f.getNickname().isBlank()
                ? "\"" + f.getNickname() + "\"" : "");
        nick.getStyleClass().add("fighter-nickname");

        Label record = new Label("Record:  " + f.getRecord());
        Label nation = new Label("🌍  " + ns(f.getNationality()));
        Label weight = new Label("⚖  "  + ns(f.getWeightClass()));
        Label age    = new Label("Age:  " + (f.getAge() > 0 ? f.getAge() : "—"));
        for (Label l : new Label[]{record, nation, weight, age}) l.getStyleClass().add("fighter-meta");

        Label fpi = new Label(String.format("FPI:  %.1f", ps.getScore()));
        fpi.getStyleClass().add("fpi-badge");

        box.getChildren().addAll(name, nick, record, nation, weight, age, fpi);
        return box;
    }

    // ── Section Label ─────────────────────────────────────────────────────────

    private Label buildSectionLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("section-header");
        l.setMaxWidth(Double.MAX_VALUE);
        l.setAlignment(Pos.CENTER);
        l.setPadding(new Insets(12, 0, 4, 0));
        return l;
    }

    // ── Stat Row  ─────────────────────────────────────────────────────────────
    // Uses ProgressBar (0.0–1.0) — impossible to overflow the layout

    private HBox buildStatRow(String label, double val1, double val2, double maxVal) {
        HBox row = new HBox(8);
        row.getStyleClass().add("stat-row");
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(7, 20, 7, 20));

        double ratio1 = maxVal > 0 ? Math.min(val1 / maxVal, 1.0) : 0;
        double ratio2 = maxVal > 0 ? Math.min(val2 / maxVal, 1.0) : 0;

        // Left value label
        Label lv = new Label(fmt(val1));
        lv.getStyleClass().add("stat-value-left");
        lv.setMinWidth(46);
        lv.setAlignment(Pos.CENTER_RIGHT);

        // Left bar (flipped so it grows from center → left)
        ProgressBar barLeft = new ProgressBar(ratio1);
        barLeft.setMaxWidth(Double.MAX_VALUE);
        barLeft.setPrefHeight(14);
        barLeft.getStyleClass().addAll("progress-bar-custom", "bar-red");
        barLeft.setScaleX(-1);   // mirror so it fills right-to-left
        HBox.setHgrow(barLeft, Priority.ALWAYS);

        // Center label
        Label statLabel = new Label(label);
        statLabel.getStyleClass().add("stat-label");
        statLabel.setMinWidth(100);
        statLabel.setMaxWidth(100);
        statLabel.setAlignment(Pos.CENTER);

        // Right bar
        ProgressBar barRight = new ProgressBar(ratio2);
        barRight.setMaxWidth(Double.MAX_VALUE);
        barRight.setPrefHeight(14);
        barRight.getStyleClass().addAll("progress-bar-custom", "bar-blue");
        HBox.setHgrow(barRight, Priority.ALWAYS);

        // Right value label
        Label rv = new Label(fmt(val2));
        rv.getStyleClass().add("stat-value-right");
        rv.setMinWidth(46);
        rv.setAlignment(Pos.CENTER_LEFT);

        row.getChildren().addAll(lv, barLeft, statLabel, barRight, rv);
        return row;
    }

    // ── Win Probability ───────────────────────────────────────────────────────

    private VBox buildWinProbSection() {
        VBox section = new VBox(14);
        section.getStyleClass().add("win-prob-section");
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(20));

        double totalFpi = ps1.getScore() + ps2.getScore();
        double prob1 = totalFpi > 0 ? (ps1.getScore() / totalFpi) * 100 : 50;
        double expTotal = fighter1.getTotalFights() + fighter2.getTotalFights();
        if (expTotal > 0) {
            double adj = ((double) fighter1.getTotalFights() / expTotal) * 10 - 5;
            prob1 = Math.min(90, Math.max(10, prob1 + adj));
        }
        double prob2 = 100 - prob1;

        // Names + probability values
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER);

        Label name1  = new Label(fighter1.getFullName());  name1.getStyleClass().add("prob-name-red");
        Label pval1  = new Label(String.format("%.0f – %.0f%%", prob1 - 3, prob1 + 3)); pval1.getStyleClass().add("prob-value-red");
        Label mid    = new Label("vs");                    mid.getStyleClass().add("stat-label");
        Label pval2  = new Label(String.format("%.0f – %.0f%%", prob2 - 3, prob2 + 3)); pval2.getStyleClass().add("prob-value-blue");
        Label name2  = new Label(fighter2.getFullName());  name2.getStyleClass().add("prob-name-blue");
        row.getChildren().addAll(name1, pval1, mid, pval2, name2);

        // Two ProgressBars side-by-side as the probability bar
        HBox barBox = new HBox(2);
        barBox.setAlignment(Pos.CENTER);
        barBox.setMaxWidth(400);

        ProgressBar pb1 = new ProgressBar(1.0);
        pb1.setPrefWidth(prob1 * 4);
        pb1.setPrefHeight(26);
        pb1.getStyleClass().addAll("progress-bar-custom", "bar-red");

        ProgressBar pb2 = new ProgressBar(1.0);
        pb2.setPrefWidth(prob2 * 4);
        pb2.setPrefHeight(26);
        pb2.getStyleClass().addAll("progress-bar-custom", "bar-blue");

        barBox.getChildren().addAll(pb1, pb2);

        Label disclaimer = new Label("ℹ  Informational estimate only — based on FPI scores and fight experience.");
        disclaimer.getStyleClass().add("disclaimer");
        disclaimer.setWrapText(true);
        disclaimer.setAlignment(Pos.CENTER);

        section.getChildren().addAll(row, barBox, disclaimer);
        return section;
    }

    // ── Social Sharing ────────────────────────────────────────────────────────

    private void shareComparison() {
        if (fighter1 == null || fighter2 == null) return;
        double total = ps1.getScore() + ps2.getScore();
        double p1 = total > 0 ? (ps1.getScore() / total) * 100 : 50;
        double p2 = 100 - p1;

        StringBuilder sb = new StringBuilder();
        sb.append("🥊 Fighter Comparison — FightSphere AI\n\n");
        sb.append("🔴 ").append(fighter1).append("\n   Record: ").append(fighter1.getRecord())
                .append(" | FPI: ").append(String.format("%.1f", ps1.getScore())).append("\n\n");
        sb.append("🔵 ").append(fighter2).append("\n   Record: ").append(fighter2.getRecord())
                .append(" | FPI: ").append(String.format("%.1f", ps2.getScore())).append("\n\n");
        sb.append(String.format("Win Probability:  %s %.0f–%.0f%%  vs  %s %.0f–%.0f%%\n",
                fighter1.getFullName(), p1-3, p1+3, fighter2.getFullName(), p2-3, p2+3));
        sb.append("\n#FightSphereAI #FighterComparison #Tunisia");

        ClipboardContent cc = new ClipboardContent();
        cc.putString(sb.toString());
        Clipboard.getSystemClipboard().setContent(cc);
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null); a.setContentText("Comparison copied to clipboard! 🥊"); a.show();
    }

    private String fmt(double v) { return (v == Math.floor(v)) ? String.valueOf((int) v) : String.format("%.1f", v); }
    private String ns(String s)  { return s != null ? s : "—"; }
    private void showAlert(String msg) { Alert a = new Alert(Alert.AlertType.WARNING); a.setHeaderText(null); a.setContentText(msg); a.show(); }
}