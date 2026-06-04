package service;

import model.course;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface CourseService extends Remote {
    
    boolean addCourse(course course) throws RemoteException;
    
    boolean updateCourse(course course) throws RemoteException;
    
    boolean deleteCourse(int courseId) throws RemoteException;
    
    course getCourseById(int courseId) throws RemoteException;
    
    List<course> getAllCourses() throws RemoteException;
    
    boolean assignTeacherToCourse(long teacherId, int courseId) throws RemoteException;
    
    int getTotalCourses() throws RemoteException;  // Add this method
}