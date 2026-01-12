package service.implementation;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.Transaction;
import model.User;
import service.UserService;
import util.HibernateUtil;

/**
 *
 * @author PC
 */
public class UserServiceImpl extends UnicastRemoteObject implements UserService {
    
    public UserServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public User registerUser(User user) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(user);
            tx.commit();
            
            // Sanitize collections (initially empty, but ensures type safety)
            user.setCreatedClubs(new java.util.ArrayList<>());
            user.setMemberships(new java.util.ArrayList<>());
            user.setFavoriteEvents(new java.util.ArrayList<>());
            
            return user;
        } catch (Exception ex) {
            if (tx != null) {
                tx.rollback();
            }
            ex.printStackTrace();
            throw new RemoteException("Registration/Save Error: " + ex.getMessage(), ex);
        } finally {
            session.close();
        }
    }

    @Override
    public User updateUser(User user) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.update(user);
            tx.commit();
            return user;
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
    public User deleteUser(User user) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.delete(user);
            tx.commit();
            return user;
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
    public User findUserById(Integer userId) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            User user = (User) session.get(User.class, userId);
            if (user != null) {
                user.setCreatedClubs(new java.util.ArrayList<>(user.getCreatedClubs()));
                user.setMemberships(new java.util.ArrayList<>(user.getMemberships()));
                user.setFavoriteEvents(new java.util.ArrayList<>(user.getFavoriteEvents()));
            }
            return user;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }
    
    @Override
    public User findUserByStudentId(String studentId) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM User u WHERE u.studentId = :studentId");
            query.setParameter("studentId", studentId);
            User user = (User) query.uniqueResult();
            if (user != null) {
                user.setCreatedClubs(new java.util.ArrayList<>(user.getCreatedClubs()));
                user.setMemberships(new java.util.ArrayList<>(user.getMemberships()));
                user.setFavoriteEvents(new java.util.ArrayList<>(user.getFavoriteEvents()));
            }
            return user;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public User login(String email, String password) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM User u WHERE u.email = :email AND u.password = :password");
            query.setParameter("email", email);
            query.setParameter("password", password);
            User user = (User) query.uniqueResult();
            if (user != null) {
                // deep sanitize
                // Avoid proxy issues
                user.setUserProfile(null);
                
                if (user.getCreatedClubs() != null) {
                    List<model.Club> clubs = new java.util.ArrayList<>(user.getCreatedClubs());
                    for (model.Club c : clubs) { c.setEvents(null); c.setCreatedBy(null); }
                    user.setCreatedClubs(clubs);
                }
                
                if (user.getMemberships() != null) {
                    List<model.Membership> mems = new java.util.ArrayList<>(user.getMemberships());
                    for(model.Membership m : mems) {
                        m.setUser(null); // break cycle
                        if(m.getClub() != null) {
                            m.getClub().setEvents(null);
                            m.getClub().setCreatedBy(null);
                        }
                    }
                    user.setMemberships(mems);
                }
                
                if (user.getFavoriteEvents() != null) {
                    List<model.Event> favs = new java.util.ArrayList<>(user.getFavoriteEvents());
                    for (model.Event e : favs) { e.setFavoritedByUsers(null); e.setCreatedBy(null); e.setClub(null); }
                    user.setFavoriteEvents(favs);
                }
            }
            return user;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public List<User> findAllUsers() throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("FROM User");
            List<User> users = query.list();
            if (users != null) {
                for (User user : users) {
                    // Safe cleanup of potential proxies
                    user.setUserProfile(null);
                    
                    // 1. Created Clubs
                    if (user.getCreatedClubs() != null) {
                        List<model.Club> clubs = new java.util.ArrayList<>(user.getCreatedClubs());
                        for (model.Club c : clubs) {
                            c.setEvents(null);
                            c.setCreatedBy(null);
                        }
                        user.setCreatedClubs(clubs);
                    } else {
                        user.setCreatedClubs(new java.util.ArrayList<>());
                    }

                    // 2. Memberships
                    if (user.getMemberships() != null) {
                        List<model.Membership> mems = new java.util.ArrayList<>(user.getMemberships());
                        for(model.Membership m : mems) {
                            m.setUser(null);
                            if(m.getClub() != null) {
                                m.getClub().setEvents(null);
                                m.getClub().setCreatedBy(null);
                            }
                        }
                        user.setMemberships(mems);
                    } else {
                        user.setMemberships(new java.util.ArrayList<>());
                    }

                    // 3. Favorite Events
                    if (user.getFavoriteEvents() != null) {
                        List<model.Event> favs = new java.util.ArrayList<>(user.getFavoriteEvents());
                        for (model.Event e : favs) {
                            e.setFavoritedByUsers(null);
                            e.setCreatedBy(null);
                            e.setClub(null);
                        }
                        user.setFavoriteEvents(favs);
                    } else {
                        user.setFavoriteEvents(new java.util.ArrayList<>());
                    }
                }
            }
            return users;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }


    // -----------------------------------------------------------
    // OTP / 2FA Implementation
    // -----------------------------------------------------------
    
    // In-memory storage for OTPs: Email -> OTP
    // For production, consider Redis or Database with expiration
    private static final java.util.Map<String, String> otpStorage = new java.util.HashMap<>();

    @Override
    public String generateAndSendOTP(String email) throws RemoteException {
        // 1. Check if email is valid (basic check or check DB if needed)
        if (email == null || email.trim().isEmpty()) {
            return "Invalid email address.";
        }

        // 2. Generate 6-digit OTP
        java.util.Random rnd = new java.util.Random();
        int info = 100000 + rnd.nextInt(900000);
        String otp = String.valueOf(info);

        // 3. Store OTP
        otpStorage.put(email, otp);
        System.out.println("DEBUG: OTP for " + email + " is " + otp);

        // 4. Send Email
        try {
            util.EmailService.sendEmail(email, "Your Login OTP", "Your One-Time Password (OTP) is: " + otp);
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error sending email: " + e.getMessage();
        }
    }

    @Override
    public boolean verifyOTP(String email, String otp) throws RemoteException {
        if (email == null || otp == null) return false;
        
        String storedOtp = otpStorage.get(email);
        
        if (storedOtp != null && storedOtp.equals(otp)) {
            // OTP matches
            otpStorage.remove(email); // One-time use
            return true;
        }
        
        return false;
    }
}
