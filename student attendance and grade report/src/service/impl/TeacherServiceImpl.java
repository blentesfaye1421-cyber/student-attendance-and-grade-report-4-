package service.impl;

import model.course;
import model.student;
import model.teacher;
import model.user;
import service.TeacherService;
import dao.teacherDAO;
import dao.courseDAO;
import dao.studentDAO;
import dao.userDAO;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class TeacherServiceImpl extends UnicastRemoteObject implements TeacherService {

    private teacherDAO teacherDAO;
    private courseDAO courseDAO;
    private studentDAO studentDAO;
    private userDAO userDAO;

    public TeacherServiceImpl() throws RemoteException {
        super();
        teacherDAO = new teacherDAO();
        courseDAO = new courseDAO();
        studentDAO = new studentDAO();
        userDAO = new userDAO();
    }

    @Override
    public teacher getTeacherById(long teacherId) throws RemoteException {
        return teacherDAO.getTeacherById(teacherId);
    }

    @Override
    public teacher getTeacherByUserId(long userId) throws RemoteException {
        return teacherDAO.getTeacherByUserId(userId);
    }

    @Override
    public List<teacher> getAllTeachers() throws RemoteException {
        return teacherDAO.getAllTeachers();
    }

    @Override
    public boolean addTeacher(teacher teacher, user user) throws RemoteException {
        // First insert user, then teacher
        
int userId = userDAO.createUser(user);
        if (userId > 0) {
            teacher.setUserId(userId);
            return teacherDAO.addTeacher(teacher);
        }
        return false;
    }

    @Override
    public boolean updateTeacher(teacher teacher) throws RemoteException {
        return teacherDAO.updateTeacher(teacher);
    }

    @Override
    public boolean deleteTeacher(long teacherId) throws RemoteException {
        teacher t = teacherDAO.getTeacherById(teacherId);
        if (t != null) {
            userDAO.deleteUser(t.getUserId());
            return teacherDAO.deleteTeacher(teacherId);
        }
        return false;
    }

    @Override
    public List<course> getCoursesByTeacher(long teacherId) throws RemoteException {
        return courseDAO.getCoursesByTeacher((int) teacherId);
    }

    @Override
    public List<student> getStudentsByCourse(int courseId) throws RemoteException {
        return studentDAO.getStudentsByCourse(courseId);
    }

    @Override
    public int getTotalTeachers() throws RemoteException {
        return teacherDAO.getTotalTeachers();
    }
    @Override
public user getUserById(int userId) throws RemoteException {
    return userDAO.getUserById(userId);
}
}
