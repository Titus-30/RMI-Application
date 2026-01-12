package service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import model.Event;

/**
 *
 * @author PC
 */
public interface EventService extends Remote {
    
    public Event createEvent(Event event) throws RemoteException;
    public Event updateEvent(Event event) throws RemoteException;
    public Event deleteEvent(Event event) throws RemoteException;
    public Event findEventById(Integer eventId) throws RemoteException;
    public List<Event> findAllEvents() throws RemoteException;
    public List<Event> findEventsByClubId(Integer clubId) throws RemoteException;
    
}
