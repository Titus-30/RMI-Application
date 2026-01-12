package service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import model.Club;

/**
 *
 * @author PC
 */
public interface ClubService extends Remote {
    
    public Club createClub(Club club) throws RemoteException;
    public Club updateClub(Club club) throws RemoteException;
    public Club deleteClub(Club club) throws RemoteException;
    public Club findClubById(Integer clubId) throws RemoteException;
    public List<Club> findAllClubs() throws RemoteException;
    public Club approveClub(Integer clubId, String comment) throws RemoteException; // Comment might be logged or used 
    public Club rejectClub(Integer clubId, String comment) throws RemoteException;
    public List<Club> getPendingClubs() throws RemoteException;
    
}
