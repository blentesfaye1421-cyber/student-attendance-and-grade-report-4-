package service.impl;

import model.user;
import dao.userDAO;
import service.AuthService;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class AuthServiceImpl extends UnicastRemoteObject implements AuthService {
    
    private userDAO userDAO;
    
    public AuthServiceImpl() throws RemoteException {
        super();
        userDAO = new userDAO();
    }
    
    @Override
    public user login(String username, String password) throws RemoteException {
        System.out.println("Login attempt: " + username);
        return userDAO.getUserByUsernameAndPassword(username, password);
    }
    
    @Override
    public boolean changePassword(int userId, String oldPassword, String newPassword) throws RemoteException {
        user u = userDAO.getUserById(userId);
        if (u != null && u.getPassword().equals(oldPassword)) {
            u.setPassword(newPassword);
            return userDAO.updateUser(u);
        }
        return false;
    }
    
    @Override
    public boolean logout(int userId) throws RemoteException {
        System.out.println("User " + userId + " logged out");
        return true;
    }
    
    @Override
    public boolean isAuthenticated(String token) throws RemoteException {
        return token != null && !token.isEmpty();
    }
    
    @Override
    public user getCurrentUser(int userId) throws RemoteException {
        return userDAO.getUserById(userId);
    }
}