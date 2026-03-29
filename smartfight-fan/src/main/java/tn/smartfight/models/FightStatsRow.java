package tn.smartfight.models;

public class FightStatsRow {
    private int fightResultId;
    private String fightLabel;
    private int fighterId;
    private String fighterName;
    private String corner;
    private int strikesLanded;
    private int strikesThrown;
    private int takedowns;
    private int submissions;
    private int knockdowns;

    public int getFightResultId() {
        return fightResultId;
    }

    public void setFightResultId(int fightResultId) {
        this.fightResultId = fightResultId;
    }

    public String getFightLabel() {
        return fightLabel;
    }

    public void setFightLabel(String fightLabel) {
        this.fightLabel = fightLabel;
    }

    public int getFighterId() {
        return fighterId;
    }

    public void setFighterId(int fighterId) {
        this.fighterId = fighterId;
    }

    public String getFighterName() {
        return fighterName;
    }

    public void setFighterName(String fighterName) {
        this.fighterName = fighterName;
    }

    public String getCorner() {
        return corner;
    }

    public void setCorner(String corner) {
        this.corner = corner;
    }

    public int getStrikesLanded() {
        return strikesLanded;
    }

    public void setStrikesLanded(int strikesLanded) {
        this.strikesLanded = strikesLanded;
    }

    public int getStrikesThrown() {
        return strikesThrown;
    }

    public void setStrikesThrown(int strikesThrown) {
        this.strikesThrown = strikesThrown;
    }

    public int getTakedowns() {
        return takedowns;
    }

    public void setTakedowns(int takedowns) {
        this.takedowns = takedowns;
    }

    public int getSubmissions() {
        return submissions;
    }

    public void setSubmissions(int submissions) {
        this.submissions = submissions;
    }

    public int getKnockdowns() {
        return knockdowns;
    }

    public void setKnockdowns(int knockdowns) {
        this.knockdowns = knockdowns;
    }

    public double getStrikeAccuracy() {
        if (strikesThrown <= 0) {
            return 0.0;
        }
        return (strikesLanded * 100.0) / strikesThrown;
    }
}

