package tn.smartfight.models;

public class PerformanceScore {
    private int id;
    private int fighterId;
    private double score;
    private double aggression;
    private double defense;
    private double technique;
    private double experience;

    public PerformanceScore() {}

    public PerformanceScore(int fighterId, double score, double aggression,
                            double defense, double technique, double experience) {
        this.fighterId = fighterId;
        this.score = score;
        this.aggression = aggression;
        this.defense = defense;
        this.technique = technique;
        this.experience = experience;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int getId()           { return id; }
    public int getFighterId()    { return fighterId; }
    public double getScore()     { return score; }
    public double getAggression(){ return aggression; }
    public double getDefense()   { return defense; }
    public double getTechnique() { return technique; }
    public double getExperience(){ return experience; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)                  { this.id = id; }
    public void setFighterId(int fighterId)    { this.fighterId = fighterId; }
    public void setScore(double score)         { this.score = score; }
    public void setAggression(double v)        { this.aggression = v; }
    public void setDefense(double v)           { this.defense = v; }
    public void setTechnique(double v)         { this.technique = v; }
    public void setExperience(double v)        { this.experience = v; }
}
