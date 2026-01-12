package model;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 *
 * @author PC
 */
@Entity
@Table(name = "event_attendance")
public class EventAttendance implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "attendance_id")
    private Integer attendanceId;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;
    
    @Column(name = "rsvp_status")
    private String rsvpStatus; // Going, Maybe, Not_Going
    
    @Column(name = "rsvp_date")
    @Temporal(TemporalType.DATE)
    private Date rsvpDate;
    
    private Boolean attended;

    public EventAttendance() {
    }

    public EventAttendance(Integer attendanceId, User user, Event event, String rsvpStatus, Date rsvpDate, Boolean attended) {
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
