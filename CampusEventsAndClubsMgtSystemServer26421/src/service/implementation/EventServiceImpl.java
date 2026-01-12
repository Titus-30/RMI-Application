package service.implementation;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.Transaction;
import model.Event;
import service.EventService;
import util.HibernateUtil;

/**
 *
 * @author PC
 */
public class EventServiceImpl extends UnicastRemoteObject implements EventService {
    
    public EventServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public Event createEvent(Event event) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(event);
            tx.commit();
            return event;
        } catch (Exception ex) {
            if (tx != null) {
                tx.rollback();
            }
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public Event updateEvent(Event event) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.update(event);
            tx.commit();
            return event;
        } catch (Exception ex) {
            if (tx != null) {
                tx.rollback();
            }
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public Event deleteEvent(Event event) throws RemoteException {
         Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.delete(event);
            tx.commit();
            return event;
        } catch (Exception ex) {
            if (tx != null) {
                tx.rollback();
            }
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public Event findEventById(Integer eventId) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Event event = (Event) session.get(Event.class, eventId);
            if (event != null) {
                if (event.getFavoritedByUsers() != null) {
                    List<model.User> safeUsers = new java.util.ArrayList<>(event.getFavoritedByUsers());
                     for (model.User u : safeUsers) {
                        u.setCreatedClubs(null);
                        u.setMemberships(null);
                        u.setFavoriteEvents(null);
                        u.setUserProfile(null);
                    }
                    event.setFavoritedByUsers(safeUsers);
                }
                if (event.getCreatedBy() != null) {
                    model.User creator = event.getCreatedBy();
                    creator.setCreatedClubs(null);
                    creator.setMemberships(null);
                    creator.setFavoriteEvents(null);
                }
                if (event.getClub() != null) {
                     event.getClub().setEvents(null);
                     event.getClub().setCreatedBy(null);
                }
            }
            return event;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public List<Event> findAllEvents() throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM Event");
            List<Event> events = query.list();
            if (events != null) {
                for (Event event : events) {
                    if (event.getFavoritedByUsers() != null) {
                        List<model.User> safeUsers = new java.util.ArrayList<>(event.getFavoritedByUsers());
                         for (model.User u : safeUsers) {
                            u.setCreatedClubs(null);
                            u.setMemberships(null);
                            u.setFavoriteEvents(null);
                            u.setUserProfile(null);
                        }
                        event.setFavoritedByUsers(safeUsers);
                    }
                    // Also sanitize CreatedBy and Club ref just in case
                    if (event.getCreatedBy() != null) {
                        model.User creator = event.getCreatedBy();
                        creator.setCreatedClubs(null);
                        creator.setMemberships(null);
                        creator.setFavoriteEvents(null);
                    }
                    if (event.getClub() != null) {
                        event.getClub().setEvents(null);
                        event.getClub().setCreatedBy(null);
                    }
                }
            }
            return events;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public List<Event> findEventsByClubId(Integer clubId) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM Event e WHERE e.club.clubId = :clubId");
            query.setParameter("clubId", clubId);
            List<Event> events = query.list();
            if (events != null) {
                for (Event event : events) {
                    if (event.getFavoritedByUsers() != null) {
                        List<model.User> safeUsers = new java.util.ArrayList<>(event.getFavoritedByUsers());
                         for (model.User u : safeUsers) {
                            u.setCreatedClubs(null);
                            u.setMemberships(null);
                            u.setFavoriteEvents(null);
                            u.setUserProfile(null);
                        }
                        event.setFavoritedByUsers(safeUsers);
                    }
                    if (event.getCreatedBy() != null) {
                        model.User creator = event.getCreatedBy();
                        creator.setCreatedClubs(null);
                        creator.setMemberships(null);
                        creator.setFavoriteEvents(null);
                    }
                    if (event.getClub() != null) {
                        event.getClub().setEvents(null);
                        event.getClub().setCreatedBy(null);
                    }
                }
            }
            return events;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }
}
