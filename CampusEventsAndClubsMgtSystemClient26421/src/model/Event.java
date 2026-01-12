package model;

import java.io.Serializable;
import java.sql.Time;
import java.util.Date;

/**
 *
 * @author PC
 */
public class Event implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Integer eventId;
    private String eventName;
    private String description;
    private Club club;
    private Date eventDate;
    private Time eventTime;
    private String venue;
    private Integer capacity;
    private String category;
    
    private User createdBy;
    private java.util.List<User> favoritedByUsers;
    
    public Event() {
    }
    
    public Event(Integer eventId, String eventName, String description, Club club,
                 Date eventDate, Time eventTime, String venue, Integer capacity, 
                 String category, User createdBy) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.description = description;
        this.club = club;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.venue = venue;
        this.capacity = capacity;
        this.category = category;
        this.createdBy = createdBy;
    }
    
    public Integer getEventId() {
        return eventId;
    }
    
    public void setEventId(Integer eventId) {
        this.eventId = eventId;
    }
    
    public String getEventName() {
        return eventName;
    }
    
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Club getClub() {
        return club;
    }
    
    public void setClub(Club club) {
        this.club = club;
    }
    
    public Date getEventDate() {
        return eventDate;
    }
    
    public void setEventDate(Date eventDate) {
        this.eventDate = eventDate;
    }
    
    public Time getEventTime() {
        return eventTime;
    }
    
    public void setEventTime(Time eventTime) {
        this.eventTime = eventTime;
    }
    
    public String getVenue() {
        return venue;
    }
    
    public void setVenue(String venue) {
        this.venue = venue;
    }
    
    public Integer getCapacity() {
        return capacity;
    }
    
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public User getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public java.util.List<User> getFavoritedByUsers() {
        return favoritedByUsers;
    }

    public void setFavoritedByUsers(java.util.List<User> favoritedByUsers) {
        this.favoritedByUsers = favoritedByUsers;
    }
    
    @Override
    public String toString() {
        return eventName;
    }
}
