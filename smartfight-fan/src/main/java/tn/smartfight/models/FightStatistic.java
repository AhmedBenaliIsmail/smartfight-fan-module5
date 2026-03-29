package tn.smartfight.models;

public class FightStatistic {
    private int id;
    private int fightResultId;
    private int fighterId;
    private int strikesLanded;
    private int strikesThrown;
    private int takedowns;
    private int submissions;
    private int knockdowns;

    public FightStatistic() {}

    public FightStatistic(int id, int fightResultId, int fighterId, int strikesLanded,
                         int strikesThrown, int takedowns, int submissions, int knockdowns) {
        this.id = id;
        this.fightResultId = fightResultId;
        this.fighterId = fighterId;
        this.strikesLanded = strikesLanded;
        this.strikesThrown = strikesThrown;
        this.takedowns = takedowns;
        this.submissions = submissions;
        this.knockdowns = knockdowns;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int getId()                 { return id; }
    public int getFightResultId()      { return fightResultId; }
    public int getFighterId()          { return fighterId; }
    public int getStrikesLanded()      { return strikesLanded; }
    public int getStrikesThrown()      { return strikesThrown; }
    public int getTakedowns()          { return takedowns; }
    public int getSubmissions()        { return submissions; }
    public int getKnockdowns()         { return knockdowns; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)                           { this.id = id; }
    public void setFightResultId(int fightResultId)     { this.fightResultId = fightResultId; }
    public void setFighterId(int fighterId)             { this.fighterId = fighterId; }
    public void setStrikesLanded(int strikesLanded)     { this.strikesLanded = strikesLanded; }
    public void setStrikesThrown(int strikesThrown)     { this.strikesThrown = strikesThrown; }
    public void setTakedowns(int takedowns)             { this.takedowns = takedowns; }
    public void setSubmissions(int submissions)         { this.submissions = submissions; }
    public void setKnockdowns(int knockdowns)           { this.knockdowns = knockdowns; }

    // ── Calculation Methods ────────────────────────────────────────────────────
    public double getStrikeAccuracy() {
        if (strikesThrown == 0) return 0;
        return (strikesLanded * 100.0) / strikesThrown;
    }

    @Override
    public String toString() {
        return String.format("Stats(Fighter:%d, Strikes:%d/%d, TD:%d, Sub:%d)", 
                             fighterId, strikesLanded, strikesThrown, takedowns, submissions);
    }
}

