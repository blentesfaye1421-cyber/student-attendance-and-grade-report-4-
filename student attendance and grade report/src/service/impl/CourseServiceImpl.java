package service.impl;

import model.course;
import dao.courseDAO;
import service.CourseService;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class CourseServiceImpl extends UnicastRemoteObject implements CourseService {
    
    private courseDAO courseDAO;
    
    public CourseServiceImpl() throws RemoteException {
        super();
        courseDAO = new courseDAO();
        System.out.println("CourseServiceImpl initialized");
    }
    
    @Override
    public boolean addCourse(course course) throws RemoteException {
        System.out.println("Adding course: " + course.getCourseCode());
        return courseDAO.addCourse(course);
    }
    
    @Override
    public boolean updateCourse(course course) throws RemoteException {
        return courseDAO.updateCourse(course);
    }
    
    @Override
    public boolean deleteCourse(int courseId) throws RemoteException {
        return courseDAO.deleteCourse(courseId);
    }
    
    @Override
    public course getCourseById(int courseId) throws RemoteException {
        return courseDAO.getCourseById(courseId);
    }
    
    @Override
    public List<course> getAllCourses() throws RemoteException {
        return courseDAO.getAllCourses();
    }
    
    @Override
    public boolean assignTeacherToCourse(long teacherId, int courseId) throws RemoteException {
        return courseDAO.assignTeacherToCourse(teacherId, courseId);
    }
    
    @Override
    public int getTotalCourses() throws RemoteException {
        return courseDAO.getTotalCourses();
    }
}