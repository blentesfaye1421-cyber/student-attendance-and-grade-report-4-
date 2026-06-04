package service;

import model.course;
import model.student;
import model.teacher;
import model.user;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface TeacherService extends Remote {
user getUserById(int userId) throws RemoteException;
    // Teacher CRUD
    teacher getTeacherById(long teacherId) throws RemoteException;
    teacher getTeacherByUserId(long userId) throws RemoteException;
    List<teacher> getAllTeachers() throws RemoteException;
    boolean addTeacher(teacher teacher, user user) throws RemoteException;
    boolean updateTeacher(teacher teacher) throws RemoteException;
    boolean deleteTeacher(long teacherId) throws RemoteException;

    // Course related
    List<course> getCoursesByTeacher(long teacherId) throws RemoteException;
    List<student> getStudentsByCourse(int courseId) throws RemoteException;

    // Statistics
    int getTotalTeachers() throws RemoteException;
}