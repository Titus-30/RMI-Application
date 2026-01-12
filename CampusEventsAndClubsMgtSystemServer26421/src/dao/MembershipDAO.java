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
public class MembershipDAO {
    
    public model.Membership registerMembership(model.Membership membership) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        org.hibernate.Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(membership);
            tx.commit();
            return membership;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public model.Membership deleteMembership(model.Membership membership) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        org.hibernate.Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.delete(membership);
            tx.commit();
            return membership;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public java.util.List<model.Membership> findAllMemberships() {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createQuery("FROM Membership").list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public model.Membership findMembershipById(Integer membershipId) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return (model.Membership) session.get(model.Membership.class, membershipId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }
}
