package tn.smartfight.models;

public class Ranking {
    private int id;
    private int rankPosition;
    private double points;
    private String season;
    private String fighterName;
    private String fighterNickname;
    private String disciplineName;
    private String weightClass;
    private String record;      // W-L-D
    private int fighterId;

    public Ranking() {}

    // ── Getters ──────────────────────────────────────────────────────────────
    public int getId()                 { return id; }
    public int getRankPosition()       { return rankPosition; }
    public double getPoints()          { return points; }
    public String getSeason()          { return season; }
    public String getFighterName()     { return fighterName; }
    public String getFighterNickname() { return fighterNickname; }
    public String getDisciplineName()  { return disciplineName; }
    public String getWeightClass()     { return weightClass; }
    public String getRecord()          { return record; }
    public int getFighterId()          { return fighterId; }

    /** Rank badge: 🥇 🥈 🥉 or # */
    public String getRankBadge() {
        return switch (rankPosition) {
            case 1 -> "#1 🥇";
            case 2 -> "#2 🥈";
            case 3 -> "#3 🥉";
            default -> "#" + rankPosition;
        };
    }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)                           { this.id = id; }
    public void setRankPosition(int rankPosition)       { this.rankPosition = rankPosition; }
    public void setPoints(double points)                { this.points = points; }
    public void setSeason(String season)                { this.season = season; }
    public void setFighterName(String fighterName)      { this.fighterName = fighterName; }
    public void setFighterNickname(String nickname)     { this.fighterNickname = nickname; }
    public void setDisciplineName(String disciplineName){ this.disciplineName = disciplineName; }
    public void setWeightClass(String weightClass)      { this.weightClass = weightClass; }
    public void setRecord(String record)                { this.record = record; }
    public void setFighterId(int fighterId)             { this.fighterId = fighterId; }
}
