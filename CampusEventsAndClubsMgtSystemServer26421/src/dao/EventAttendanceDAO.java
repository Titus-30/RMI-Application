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
public class EventAttendanceDAO {
    
    public model.EventAttendance recordAttendance(model.EventAttendance attendance) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        org.hibernate.Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(attendance);
            tx.commit();
            return attendance;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public model.EventAttendance updateAttendance(model.EventAttendance attendance) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        org.hibernate.Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.update(attendance);
            tx.commit();
            return attendance;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public model.EventAttendance deleteAttendance(model.EventAttendance attendance) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        org.hibernate.Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.delete(attendance);
            tx.commit();
            return attendance;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public java.util.List<model.EventAttendance> findAllEventAttendances() {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createQuery("FROM EventAttendance").list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public model.EventAttendance findEventAttendanceById(Integer attendanceId) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return (model.EventAttendance) session.get(model.EventAttendance.class, attendanceId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }
}
