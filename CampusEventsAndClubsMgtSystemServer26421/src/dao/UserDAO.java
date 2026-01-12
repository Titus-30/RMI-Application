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
public class UserDAO {
    
    public model.User registerUser(model.User user) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        org.hibernate.Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(user);
            tx.commit();
            return user;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public model.User login(String email, String password) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            String hql = "FROM User u WHERE u.email = :email AND u.password = :password";
            org.hibernate.Query query = session.createQuery(hql);
            query.setParameter("email", email);
            query.setParameter("password", password);
            return (model.User) query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public java.util.List<model.User> findAllUsers() {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createQuery("FROM User").list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }
}
