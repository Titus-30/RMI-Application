package service.implementation;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.Transaction;
import model.Membership;
import service.MembershipService;
import util.HibernateUtil;

/**
 *
 * @author PC
 */
public class MembershipServiceImpl extends UnicastRemoteObject implements MembershipService {
    
    public MembershipServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public Membership registerMembership(Membership membership) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(membership);
            tx.commit();
            return membership;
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
    public Membership updateMembership(Membership membership) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.update(membership);
            tx.commit();
            return membership;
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
    public Membership deleteMembership(Membership membership) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.delete(membership);
            tx.commit();
            return membership;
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
    public Membership findMembershipById(Integer membershipId) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Membership m = (Membership) session.get(Membership.class, membershipId);
            if (m != null) {
                if (m.getUser() != null) {
                    m.getUser().setCreatedClubs(null);
                    m.getUser().setMemberships(null);
                    m.getUser().setFavoriteEvents(null);
                    m.getUser().setUserProfile(null);
                }
                if (m.getClub() != null) {
                    m.getClub().setEvents(null);
                    m.getClub().setCreatedBy(null);
                }
            }
            return m;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public List<Membership> findMembershipsByUserId(Integer userId) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM Membership m WHERE m.user.userId = :userId");
            query.setParameter("userId", userId);
            List<Membership> list = query.list();
            for (Membership m : list) {
                if (m.getUser() != null) {
                    m.getUser().setCreatedClubs(null);
                    m.getUser().setMemberships(null);
                    m.getUser().setFavoriteEvents(null);
                    m.getUser().setUserProfile(null);
                }
                if (m.getClub() != null) {
                    m.getClub().setEvents(null);
                    m.getClub().setCreatedBy(null);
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
    public List<Membership> findMembershipsByClubId(Integer clubId) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM Membership m WHERE m.club.clubId = :clubId");
            query.setParameter("clubId", clubId);
            List<Membership> list = query.list();
            for (Membership m : list) {
                if (m.getUser() != null) {
                    m.getUser().setCreatedClubs(null);
                    m.getUser().setMemberships(null);
                    m.getUser().setFavoriteEvents(null);
                    m.getUser().setUserProfile(null);
                }
                if (m.getClub() != null) {
                    m.getClub().setEvents(null);
                    m.getClub().setCreatedBy(null);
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
    public List<Membership> findAllMemberships() throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM Membership");
            List<Membership> list = query.list();
            for (Membership m : list) {
                if (m.getUser() != null) {
                    m.getUser().setCreatedClubs(null);
                    m.getUser().setMemberships(null);
                    m.getUser().setFavoriteEvents(null);
                    m.getUser().setUserProfile(null);
                }
                if (m.getClub() != null) {
                    m.getClub().setEvents(null);
                    m.getClub().setCreatedBy(null);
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
