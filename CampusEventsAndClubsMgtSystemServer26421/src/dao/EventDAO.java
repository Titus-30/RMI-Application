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
public class EventDAO {
    
    public model.Event createEvent(model.Event event) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        org.hibernate.Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(event);
            tx.commit();
            return event;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public model.Event updateEvent(model.Event event) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        org.hibernate.Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.update(event);
            tx.commit();
            return event;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public model.Event deleteEvent(model.Event event) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        org.hibernate.Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.delete(event);
            tx.commit();
            return event;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public java.util.List<model.Event> findAllEvents() {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createQuery("FROM Event").list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    public model.Event findEventById(Integer eventId) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return (model.Event) session.get(model.Event.class, eventId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }
    
    public java.util.List<model.Event> findEventsByClub(Integer clubId) {
        org.hibernate.Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            String hql = "FROM Event e WHERE e.clubId = :clubId";
            org.hibernate.Query query = session.createQuery(hql);
            query.setParameter("clubId", clubId);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }
}
