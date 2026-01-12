package service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import model.Membership;

/**
 *
 * @author PC
 */
public interface MembershipService extends Remote {
    
    public Membership registerMembership(Membership membership) throws RemoteException;
    public Membership updateMembership(Membership membership) throws RemoteException;
    public Membership deleteMembership(Membership membership) throws RemoteException;
    public Membership findMembershipById(Integer membershipId) throws RemoteException;
    public List<Membership> findMembershipsByUserId(Integer userId) throws RemoteException;
    public List<Membership> findMembershipsByClubId(Integer clubId) throws RemoteException;
    public List<Membership> findAllMemberships() throws RemoteException;
    
}
