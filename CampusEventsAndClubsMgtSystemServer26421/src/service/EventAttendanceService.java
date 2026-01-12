package service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import model.EventAttendance;

/**
 *
 * @author PC
 */
public interface EventAttendanceService extends Remote {
    
    public EventAttendance recordAttendance(EventAttendance attendance) throws RemoteException;
    public EventAttendance updateAttendance(EventAttendance attendance) throws RemoteException;
    public List<EventAttendance> findAttendanceByEventId(Integer eventId) throws RemoteException;
    public List<EventAttendance> findAttendanceByUserId(Integer userId) throws RemoteException;
    public List<EventAttendance> findAllEventAttendances() throws RemoteException;
    public EventAttendance findEventAttendanceById(Integer attendanceId) throws RemoteException;
    public EventAttendance deleteEventAttendance(EventAttendance attendance) throws RemoteException;
    public EventAttendance createEventAttendance(EventAttendance attendance) throws RemoteException;
    
}
