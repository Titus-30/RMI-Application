package model;

import java.io.Serializable;
import java.util.Date;

/**
 *
 * @author PC
 */
public class EventAttendance implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Integer attendanceId;
    private User user;
    private Event event;
    private String rsvpStatus; // Going, Maybe, Not_Going
    private Date rsvpDate;
    private Boolean attended;
    
    public EventAttendance() {
    }
    
    public EventAttendance(Integer attendanceId, User user, Event event,
                          String rsvpStatus, Date rsvpDate, Boolean attended) {
        this.attendanceId = attendanceId;
        this.user = user;
        this.event = event;
        this.rsvpStatus = rsvpStatus;
        this.rsvpDate = rsvpDate;
        this.attended = attended;
    }
    
    public Integer getAttendanceId() {
        return attendanceId;
    }
    
    public void setAttendanceId(Integer attendanceId) {
        this.attendanceId = attendanceId;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Event getEvent() {
        return event;
    }
    
    public void setEvent(Event event) {
        this.event = event;
    }
    
    public String getRsvpStatus() {
        return rsvpStatus;
    }
    
    public void setRsvpStatus(String rsvpStatus) {
        this.rsvpStatus = rsvpStatus;
    }
    
    public Date getRsvpDate() {
        return rsvpDate;
    }
    
    public void setRsvpDate(Date rsvpDate) {
        this.rsvpDate = rsvpDate;
    }
    
    public Boolean getAttended() {
        return attended;
    }
    
    public void setAttended(Boolean attended) {
        this.attended = attended;
    }
    
}
