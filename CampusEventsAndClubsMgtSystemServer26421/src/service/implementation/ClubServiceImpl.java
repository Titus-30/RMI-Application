package service.implementation;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.Transaction;
import model.Club;
import service.ClubService;
import util.HibernateUtil;

/**
 *
 * @author PC
 */
public class ClubServiceImpl extends UnicastRemoteObject implements ClubService {
    
    public ClubServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public Club createClub(Club club) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(club);
            tx.commit();
            return club;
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
    public Club updateClub(Club club) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.update(club);
            tx.commit();
            return club;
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
    public Club deleteClub(Club club) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.delete(club);
            tx.commit();
            return club;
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
    public Club findClubById(Integer clubId) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Club club = (Club) session.get(Club.class, clubId);
            if (club != null) {
                if (club.getEvents() != null) {
                    List<model.Event> safeEvents = new java.util.ArrayList<>(club.getEvents());
                    for (model.Event e : safeEvents) {
                         e.setFavoritedByUsers(null);
                         e.setCreatedBy(null);
                         e.setClub(null);
                    }
                    club.setEvents(safeEvents);
                }
                if (club.getCreatedBy() != null) {
                    model.User creator = club.getCreatedBy();
                    creator.setCreatedClubs(null);
                    creator.setMemberships(null);
                    creator.setFavoriteEvents(null);
                    creator.setUserProfile(null);
                }
            }
            return club;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public List<Club> findAllClubs() throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM Club");
            List<Club> clubs = query.list();
            if (clubs != null) {
                for (Club club : clubs) {
                    // Deep Sanitize Events
                    if (club.getEvents() != null) {
                        List<model.Event> safeEvents = new java.util.ArrayList<>(club.getEvents());
                        for (model.Event e : safeEvents) {
                             e.setFavoritedByUsers(null);
                             e.setCreatedBy(null);
                             e.setClub(null);
                        }
                        club.setEvents(safeEvents);
                    }
                    // Deep Sanitize CreatedBy User
                    if (club.getCreatedBy() != null) {
                        model.User creator = club.getCreatedBy();
                        creator.setCreatedClubs(null); // Stop recursion
                        creator.setMemberships(null);
                        creator.setFavoriteEvents(null);
                        creator.setUserProfile(null);
                    }
                }
            }
            return clubs;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public Club approveClub(Integer clubId, String comment) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Club club = (Club) session.get(Club.class, clubId);
            if (club != null) {
                club.setApprovalStatus("Approved");
                // Comment can be logged or stored if a field exists, currently just changing status
                session.update(club);
            }
            tx.commit();
            return club;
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
    public Club rejectClub(Integer clubId, String comment) throws RemoteException {
         Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Club club = (Club) session.get(Club.class, clubId);
            if (club != null) {
                club.setApprovalStatus("Rejected");
                session.update(club);
            }
            tx.commit();
            return club;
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
    public List<Club> getPendingClubs() throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM Club c WHERE c.approvalStatus = 'Pending'");
            List<Club> clubs = query.list();
            if (clubs != null) {
                for (Club club : clubs) {
                    if (club.getEvents() != null) {
                        List<model.Event> safeEvents = new java.util.ArrayList<>(club.getEvents());
                        for (model.Event e : safeEvents) {
                             e.setFavoritedByUsers(null);
                             e.setCreatedBy(null);
                             e.setClub(null);
                        }
                        club.setEvents(safeEvents);
                    }
                     if (club.getCreatedBy() != null) {
                        model.User creator = club.getCreatedBy();
                        creator.setCreatedClubs(null);
                        creator.setMemberships(null);
                        creator.setFavoriteEvents(null);
                        creator.setUserProfile(null);
                    }
                }
            }
            return clubs;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }
}
