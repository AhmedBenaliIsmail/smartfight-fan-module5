package tn.smartfight.models;

public class JudgeScore {
    private int id;
    private int fightResultId;
    private String judgeName;
    private int scoreRed;
    private int scoreBlue;

    public JudgeScore() {}

    public JudgeScore(int id, int fightResultId, String judgeName, int scoreRed, int scoreBlue) {
        this.id = id;
        this.fightResultId = fightResultId;
        this.judgeName = judgeName;
        this.scoreRed = scoreRed;
        this.scoreBlue = scoreBlue;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int getId()                 { return id; }
    public int getFightResultId()      { return fightResultId; }
    public String getJudgeName()       { return judgeName; }
    public int getScoreRed()           { return scoreRed; }
    public int getScoreBlue()          { return scoreBlue; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)                           { this.id = id; }
    public void setFightResultId(int fightResultId)     { this.fightResultId = fightResultId; }
    public void setJudgeName(String judgeName)          { this.judgeName = judgeName; }
    public void setScoreRed(int scoreRed)               { this.scoreRed = scoreRed; }
    public void setScoreBlue(int scoreBlue)             { this.scoreBlue = scoreBlue; }

    // ── Decision Helper ──────────────────────────────────────────────────────
    public String getDecision() {
        if (scoreRed > scoreBlue) return "RED";
        if (scoreBlue > scoreRed) return "BLUE";
        return "DRAW";
    }

    @Override
    public String toString() {
        return String.format("%s: RED %d - %d BLUE", judgeName, scoreRed, scoreBlue);
    }
}

