/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package dao;

/**
 *
 * @author PC
 */
public class ClubDAO {
    
    public model.Club createClub(model.Club club) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        org.hibernate.Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(club);
            tx.commit();
            return club;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public model.Club updateClub(model.Club club) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        org.hibernate.Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.update(club);
            tx.commit();
            return club;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public model.Club deleteClub(model.Club club) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        org.hibernate.Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.delete(club);
            tx.commit();
            return club;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public java.util.List<model.Club> findAllClubs() {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createQuery("FROM Club").list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public model.Club findClubById(Integer clubId) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return (model.Club) session.get(model.Club.class, clubId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }
}
