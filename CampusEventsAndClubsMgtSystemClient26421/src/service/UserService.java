package service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import model.User;

/**
 *
 * @author PC
 */
public interface UserService extends Remote {
    
    public User registerUser(User user) throws RemoteException;
    public User updateUser(User user) throws RemoteException;
    public User deleteUser(User user) throws RemoteException;
    public User findUserById(Integer userId) throws RemoteException;
    public User findUserByStudentId(String studentId) throws RemoteException;
    public User login(String email, String password) throws RemoteException;
    public List<User> findAllUsers() throws RemoteException;
    
    // OTP / 2FA methods
    public String generateAndSendOTP(String email) throws RemoteException;
    public boolean verifyOTP(String email, String otp) throws RemoteException;
    
}
