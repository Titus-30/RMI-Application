package service.implementation;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.Transaction;
import model.EventAttendance;
import service.EventAttendanceService;
import util.HibernateUtil;

/**
 *
 * @author PC
 */
public class EventAttendanceServiceImpl extends UnicastRemoteObject implements EventAttendanceService {
    
    public EventAttendanceServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public EventAttendance createEventAttendance(EventAttendance attendance) throws RemoteException {
        return recordAttendance(attendance);
    }

    @Override
    public EventAttendance recordAttendance(EventAttendance attendance) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(attendance);
            tx.commit();
            return attendance;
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
    public EventAttendance updateAttendance(EventAttendance attendance) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.update(attendance);
            tx.commit();
            return attendance;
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
    public List<EventAttendance> findAttendanceByEventId(Integer eventId) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM EventAttendance ea WHERE ea.event.eventId = :eventId");
            query.setParameter("eventId", eventId);
            List<EventAttendance> list = query.list();
            for (EventAttendance ea : list) {
                if (ea.getUser() != null) {
                    ea.getUser().setCreatedClubs(null);
                    ea.getUser().setMemberships(null);
                    ea.getUser().setFavoriteEvents(null);
                    ea.getUser().setUserProfile(null);
                }
                if (ea.getEvent() != null) {
                    ea.getEvent().setFavoritedByUsers(null);
                    ea.getEvent().setCreatedBy(null);
                    ea.getEvent().setClub(null);
                }
            }
            return list;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public List<EventAttendance> findAllEventAttendances() throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM EventAttendance");
            List<EventAttendance> list = query.list();
             for (EventAttendance ea : list) {
                if (ea.getUser() != null) {
                    ea.getUser().setCreatedClubs(null);
                    ea.getUser().setMemberships(null);
                    ea.getUser().setFavoriteEvents(null);
                    ea.getUser().setUserProfile(null);
                }
                if (ea.getEvent() != null) {
                    ea.getEvent().setFavoritedByUsers(null);
                    ea.getEvent().setCreatedBy(null);
                    ea.getEvent().setClub(null);
                }
            }
            return list;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public EventAttendance findEventAttendanceById(Integer attendanceId) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            EventAttendance ea = (EventAttendance) session.get(EventAttendance.class, attendanceId);
            if (ea != null) {
                if (ea.getUser() != null) {
                    ea.getUser().setCreatedClubs(null);
                    ea.getUser().setMemberships(null);
                    ea.getUser().setFavoriteEvents(null);
                    ea.getUser().setUserProfile(null);
                }
                if (ea.getEvent() != null) {
                    ea.getEvent().setFavoritedByUsers(null);
                    ea.getEvent().setCreatedBy(null);
                    ea.getEvent().setClub(null);
                }
            }
            return ea;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public EventAttendance deleteEventAttendance(EventAttendance attendance) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.delete(attendance);
            tx.commit();
            return attendance;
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
    public List<EventAttendance> findAttendanceByUserId(Integer userId) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM EventAttendance ea WHERE ea.user.userId = :userId");
            query.setParameter("userId", userId);
            List<EventAttendance> list = query.list();
             for (EventAttendance ea : list) {
                if (ea.getUser() != null) {
                    ea.getUser().setCreatedClubs(null);
                    ea.getUser().setMemberships(null);
                    ea.getUser().setFavoriteEvents(null);
                    ea.getUser().setUserProfile(null);
                }
                if (ea.getEvent() != null) {
                    ea.getEvent().setFavoritedByUsers(null);
                    ea.getEvent().setCreatedBy(null);
                    ea.getEvent().setClub(null);
                }
            }
            return list;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }
}
