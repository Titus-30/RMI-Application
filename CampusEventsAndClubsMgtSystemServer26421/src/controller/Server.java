package controller;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import service.implementation.ClubServiceImpl;
import service.implementation.EventAttendanceServiceImpl;
import service.implementation.EventServiceImpl;
import service.implementation.MembershipServiceImpl;
import service.implementation.UserServiceImpl;

/**
 *
 * @author PC
 */
public class Server {
    
    public static void main(String[] args) {
        try {
            // Set RMI hostname to avoid connection issues (optional but good practice)
            System.setProperty("java.rmi.server.hostname", "127.0.0.1");
            
            // Create RMI Registry on port 3000
            Registry registry = LocateRegistry.createRegistry(3000);
            
            // Bind Services
            registry.rebind("userService", new UserServiceImpl());
            registry.rebind("clubService", new ClubServiceImpl());
            registry.rebind("eventService", new EventServiceImpl());
            registry.rebind("membershipService", new MembershipServiceImpl());
            registry.rebind("eventAttendanceService", new EventAttendanceServiceImpl());
            
            System.out.println("Server is running on port 3000");
            
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
