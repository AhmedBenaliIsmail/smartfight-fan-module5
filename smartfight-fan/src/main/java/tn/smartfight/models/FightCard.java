package tn.smartfight.models;

/**
 * Represents a single accepted matchup (match_proposal) displayed on a fight card.
 */
public class FightCard {
    private int matchId;
    private int eventId;
    private String eventName;

    // Red corner
    private int fighter1Id;
    private String fighter1Name;
    private String fighter1Nickname;
    private String fighter1Record;      // W-L-D
    private String fighter1WeightClass;

    // Blue corner
    private int fighter2Id;
    private String fighter2Name;
    private String fighter2Nickname;
    private String fighter2Record;
    private String fighter2WeightClass;

    private double compatibility;       // AI match score 0-100
    private String status;              // ACCEPTED / PENDING / REJECTED
    private String notes;

    public FightCard() {}

    // ── Getters ──────────────────────────────────────────────────────────────
    public int getMatchId()              { return matchId; }
    public int getEventId()              { return eventId; }
    public String getEventName()         { return eventName; }
    public int getFighter1Id()           { return fighter1Id; }
    public String getFighter1Name()      { return fighter1Name; }
    public String getFighter1Nickname()  { return fighter1Nickname; }
    public String getFighter1Record()    { return fighter1Record; }
    public String getFighter1WeightClass(){ return fighter1WeightClass; }
    public int getFighter2Id()           { return fighter2Id; }
    public String getFighter2Name()      { return fighter2Name; }
    public String getFighter2Nickname()  { return fighter2Nickname; }
    public String getFighter2Record()    { return fighter2Record; }
    public String getFighter2WeightClass(){ return fighter2WeightClass; }
    public double getCompatibility()     { return compatibility; }
    public String getStatus()            { return status; }
    public String getNotes()             { return notes; }

    /** Human-readable quality label based on AI compatibility score */
    public String getCompatibilityLabel() {
        if (compatibility >= 80) return "EXCELLENT";
        if (compatibility >= 60) return "ACCEPTABLE";
        return "RISKY";
    }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setMatchId(int matchId)                        { this.matchId = matchId; }
    public void setEventId(int eventId)                        { this.eventId = eventId; }
    public void setEventName(String eventName)                 { this.eventName = eventName; }
    public void setFighter1Id(int fighter1Id)                  { this.fighter1Id = fighter1Id; }
    public void setFighter1Name(String fighter1Name)           { this.fighter1Name = fighter1Name; }
    public void setFighter1Nickname(String fighter1Nickname)   { this.fighter1Nickname = fighter1Nickname; }
    public void setFighter1Record(String fighter1Record)       { this.fighter1Record = fighter1Record; }
    public void setFighter1WeightClass(String wc)             { this.fighter1WeightClass = wc; }
    public void setFighter2Id(int fighter2Id)                  { this.fighter2Id = fighter2Id; }
    public void setFighter2Name(String fighter2Name)           { this.fighter2Name = fighter2Name; }
    public void setFighter2Nickname(String fighter2Nickname)   { this.fighter2Nickname = fighter2Nickname; }
    public void setFighter2Record(String fighter2Record)       { this.fighter2Record = fighter2Record; }
    public void setFighter2WeightClass(String wc)             { this.fighter2WeightClass = wc; }
    public void setCompatibility(double compatibility)         { this.compatibility = compatibility; }
    public void setStatus(String status)                       { this.status = status; }
    public void setNotes(String notes)                         { this.notes = notes; }
}
