package tn.smartfight.models;

import java.time.LocalDate;

public class FightResult {
    private int id;
    private int eventId;
    private String eventName;
    private int fighterRedId;
    private int fighterBlueId;
    private String fighterRedName;
    private String fighterBlueName;
    private String winnerName;
    private String method;     // KO | TKO | SUBMISSION | DECISION | DRAW | NO_CONTEST
    private Integer roundEnded;
    private String timeEnded;
    private LocalDate fightDate;
    private String videoLocalPath;
    private String videoUrl;

    public FightResult() {}

    // ── Getters ──────────────────────────────────────────────────────────────
    public int getId()               { return id; }
    public int getEventId()          { return eventId; }
    public String getEventName()     { return eventName; }
    public int getFighterRedId()     { return fighterRedId; }
    public int getFighterBlueId()    { return fighterBlueId; }
    public String getFighterRedName(){ return fighterRedName; }
    public String getFighterBlueName(){return fighterBlueName; }
    public String getWinnerName()    { return winnerName; }
    public String getMethod()        { return method; }
    public Integer getRoundEnded()   { return roundEnded; }
    public String getTimeEnded()     { return timeEnded; }
    public LocalDate getFightDate()  { return fightDate; }
    public String getVideoLocalPath(){ return videoLocalPath; }
    public String getVideoUrl()      { return videoUrl; }

    /** Short result summary */
    public String getSummary() {
        String winner = (winnerName != null) ? winnerName : "Draw";
        String rnd    = (roundEnded != null) ? " R" + roundEnded : "";
        String time   = (timeEnded  != null) ? " " + timeEnded   : "";
        return winner + " via " + method + rnd + time;
    }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)                       { this.id = id; }
    public void setEventId(int eventId)             { this.eventId = eventId; }
    public void setEventName(String eventName)      { this.eventName = eventName; }
    public void setFighterRedId(int fighterRedId)   { this.fighterRedId = fighterRedId; }
    public void setFighterBlueId(int fighterBlueId) { this.fighterBlueId = fighterBlueId; }
    public void setFighterRedName(String name)      { this.fighterRedName = name; }
    public void setFighterBlueName(String name)     { this.fighterBlueName = name; }
    public void setWinnerName(String winnerName)    { this.winnerName = winnerName; }
    public void setMethod(String method)            { this.method = method; }
    public void setRoundEnded(Integer roundEnded)   { this.roundEnded = roundEnded; }
    public void setTimeEnded(String timeEnded)      { this.timeEnded = timeEnded; }
    public void setFightDate(LocalDate fightDate)   { this.fightDate = fightDate; }
    public void setVideoLocalPath(String videoLocalPath) { this.videoLocalPath = videoLocalPath; }
    public void setVideoUrl(String videoUrl)        { this.videoUrl = videoUrl; }
}
