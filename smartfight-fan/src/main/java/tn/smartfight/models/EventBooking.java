package tn.smartfight.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class EventBooking {
    private int id;
    private int eventId;
    private int userId;
    private String bookingStatus;      // CONFIRMED | PENDING | CANCELLED
    private int ticketQuantity;
    private double totalPrice;
    private String ticketType;         // VIP | REGULAR | STANDING
    private LocalDate bookingDate;
    private String bookingReference;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public EventBooking() {}

    public EventBooking(int id, int eventId, int userId, String bookingStatus, int ticketQuantity,
                       double totalPrice, String ticketType, LocalDate bookingDate,
                       String bookingReference, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.eventId = eventId;
        this.userId = userId;
        this.bookingStatus = bookingStatus;
        this.ticketQuantity = ticketQuantity;
        this.totalPrice = totalPrice;
        this.ticketType = ticketType;
        this.bookingDate = bookingDate;
        this.bookingReference = bookingReference;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int getId()                     { return id; }
    public int getEventId()                { return eventId; }
    public int getUserId()                 { return userId; }
    public String getBookingStatus()       { return bookingStatus; }
    public int getTicketQuantity()         { return ticketQuantity; }
    public double getTotalPrice()          { return totalPrice; }
    public String getTicketType()          { return ticketType; }
    public LocalDate getBookingDate()      { return bookingDate; }
    public String getBookingReference()    { return bookingReference; }
    public LocalDateTime getCreatedAt()    { return createdAt; }
    public LocalDateTime getUpdatedAt()    { return updatedAt; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)                                      { this.id = id; }
    public void setEventId(int eventId)                            { this.eventId = eventId; }
    public void setUserId(int userId)                              { this.userId = userId; }
    public void setBookingStatus(String bookingStatus)             { this.bookingStatus = bookingStatus; }
    public void setTicketQuantity(int ticketQuantity)              { this.ticketQuantity = ticketQuantity; }
    public void setTotalPrice(double totalPrice)                   { this.totalPrice = totalPrice; }
    public void setTicketType(String ticketType)                   { this.ticketType = ticketType; }
    public void setBookingDate(LocalDate bookingDate)              { this.bookingDate = bookingDate; }
    public void setBookingReference(String bookingReference)        { this.bookingReference = bookingReference; }
    public void setCreatedAt(LocalDateTime createdAt)              { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)              { this.updatedAt = updatedAt; }

    // ── Helper Methods ───────────────────────────────────────────────────────
    public double getPricePerTicket() {
        return ticketQuantity > 0 ? totalPrice / ticketQuantity : 0;
    }

    public boolean isConfirmed() { return "CONFIRMED".equals(bookingStatus); }
    public boolean isCancelled() { return "CANCELLED".equals(bookingStatus); }

    @Override
    public String toString() {
        return String.format("%s - %d tickets (%s) - $%.2f", 
                            bookingReference, ticketQuantity, ticketType, totalPrice);
    }
}

