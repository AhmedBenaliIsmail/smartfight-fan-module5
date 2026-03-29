package tn.smartfight.models;

import java.time.LocalDate;

public class Event {
    private int id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;      // SCHEDULED | ONGOING | COMPLETED | CANCELLED
    private String visibility;  // PUBLIC | PRIVATE
    private int capacity;
    private String venueName;
    private String venueCity;
    private String disciplineName;

    public Event() {}

    public Event(int id, String name, String description, LocalDate startDate, LocalDate endDate,
                 String status, String visibility, int capacity, String venueName, String venueCity,
                 String disciplineName) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.visibility = visibility;
        this.capacity = capacity;
        this.venueName = venueName;
        this.venueCity = venueCity;
        this.disciplineName = disciplineName;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int getId()               { return id; }
    public String getName()          { return name; }
    public String getDescription()   { return description; }
    public LocalDate getStartDate()  { return startDate; }
    public LocalDate getEndDate()    { return endDate; }
    public String getStatus()        { return status; }
    public String getVisibility()    { return visibility; }
    public int getCapacity()         { return capacity; }
    public String getVenueName()     { return venueName; }
    public String getVenueCity()     { return venueCity; }
    public String getDisciplineName(){ return disciplineName; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)                      { this.id = id; }
    public void setName(String name)               { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setStartDate(LocalDate startDate)  { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate)      { this.endDate = endDate; }
    public void setStatus(String status)           { this.status = status; }
    public void setVisibility(String visibility)   { this.visibility = visibility; }
    public void setCapacity(int capacity)          { this.capacity = capacity; }
    public void setVenueName(String venueName)     { this.venueName = venueName; }
    public void setVenueCity(String venueCity)     { this.venueCity = venueCity; }
    public void setDisciplineName(String d)        { this.disciplineName = d; }

    @Override
    public String toString() { return name; }
}
