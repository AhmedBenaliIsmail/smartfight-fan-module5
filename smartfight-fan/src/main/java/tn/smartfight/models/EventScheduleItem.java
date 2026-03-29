package tn.smartfight.models;

import java.time.LocalDateTime;

public class EventScheduleItem {
    private int id;
    private int eventId;
    private String title;
    private LocalDateTime scheduledTime;
    private int durationMin;
    private String notes;

    public EventScheduleItem() {}

    public EventScheduleItem(int id, int eventId, String title, LocalDateTime scheduledTime, 
                            int durationMin, String notes) {
        this.id = id;
        this.eventId = eventId;
        this.title = title;
        this.scheduledTime = scheduledTime;
        this.durationMin = durationMin;
        this.notes = notes;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int getId()                  { return id; }
    public int getEventId()             { return eventId; }
    public String getTitle()            { return title; }
    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public int getDurationMin()         { return durationMin; }
    public String getNotes()            { return notes; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)                              { this.id = id; }
    public void setEventId(int eventId)                    { this.eventId = eventId; }
    public void setTitle(String title)                     { this.title = title; }
    public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; }
    public void setDurationMin(int durationMin)            { this.durationMin = durationMin; }
    public void setNotes(String notes)                     { this.notes = notes; }

    @Override
    public String toString() {
        return String.format("%s (%d min)", title, durationMin);
    }
}

