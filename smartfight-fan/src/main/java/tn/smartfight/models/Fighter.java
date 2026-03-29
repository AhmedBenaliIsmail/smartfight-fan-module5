package tn.smartfight.models;

import java.time.LocalDate;
import java.time.Period;

public class Fighter {
    private int id;
    private String firstName;
    private String lastName;
    private String nickname;
    private LocalDate dateOfBirth;
    private String nationality;
    private String photoUrl;
    private String weightClass;
    private int wins;
    private int losses;
    private int draws;
    private String status;

    public Fighter() {}

    public Fighter(int id, String firstName, String lastName, String nickname,
                   LocalDate dateOfBirth, String nationality, String weightClass,
                   int wins, int losses, int draws, String status) {
        this(id, firstName, lastName, nickname, dateOfBirth, nationality, null, weightClass, wins, losses, draws, status);
    }

    public Fighter(int id, String firstName, String lastName, String nickname,
                   LocalDate dateOfBirth, String nationality, String photoUrl, String weightClass,
                   int wins, int losses, int draws, String status) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.nickname = nickname;
        this.dateOfBirth = dateOfBirth;
        this.nationality = nationality;
        this.photoUrl = photoUrl;
        this.weightClass = weightClass;
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
        this.status = status;
    }

    /** Returns age in years, or -1 if DOB is null. */
    public int getAge() {
        if (dateOfBirth == null) return -1;
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    /** Total professional fights */
    public int getTotalFights() { return wins + losses + draws; }

    /** Win rate as 0-100 percentage string */
    public String getWinRate() {
        int total = getTotalFights();
        if (total == 0) return "N/A";
        return String.format("%.0f%%", (wins * 100.0) / total);
    }

    /** Short display: "W-L-D" */
    public String getRecord() {
        return wins + "-" + losses + "-" + draws;
    }

    /** Full name */
    public String getFullName() { return firstName + " " + lastName; }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int getId()                { return id; }
    public String getFirstName()      { return firstName; }
    public String getLastName()       { return lastName; }
    public String getNickname()       { return nickname; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getNationality()    { return nationality; }
    public String getPhotoUrl()       { return photoUrl; }
    public String getWeightClass()    { return weightClass; }
    public int getWins()              { return wins; }
    public int getLosses()            { return losses; }
    public int getDraws()             { return draws; }
    public String getStatus()         { return status; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)                        { this.id = id; }
    public void setFirstName(String firstName)       { this.firstName = firstName; }
    public void setLastName(String lastName)         { this.lastName = lastName; }
    public void setNickname(String nickname)         { this.nickname = nickname; }
    public void setDateOfBirth(LocalDate dob)        { this.dateOfBirth = dob; }
    public void setNationality(String nationality)   { this.nationality = nationality; }
    public void setPhotoUrl(String photoUrl)         { this.photoUrl = photoUrl; }
    public void setWeightClass(String weightClass)   { this.weightClass = weightClass; }
    public void setWins(int wins)                    { this.wins = wins; }
    public void setLosses(int losses)                { this.losses = losses; }
    public void setDraws(int draws)                  { this.draws = draws; }
    public void setStatus(String status)             { this.status = status; }

    @Override
    public String toString() {
        String nick = (nickname != null && !nickname.isEmpty()) ? " \"" + nickname + "\"" : "";
        return getFullName() + nick;
    }
}
