package service;

import model.user;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AuthService extends Remote {
    
    // Login - returns user object if credentials are valid
    user login(String username, String password) throws RemoteException;
    
    // Change password for a user
    boolean changePassword(int userId, String oldPassword, String newPassword) throws RemoteException;
    
    // Logout user
    boolean logout(int userId) throws RemoteException;
    
    // Check if user is authenticated (by token/session)
    boolean isAuthenticated(String token) throws RemoteException;
    
    // Get current user by ID
    user getCurrentUser(int userId) throws RemoteException;
}