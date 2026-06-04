package service.impl;

import model.*;
import dao.*;
import service.StudentService;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Map;

public class StudentServiceImpl extends UnicastRemoteObject implements StudentService {
    
    private studentDAO studentDAO;
    private userDAO userDAO;
    private courseDAO courseDAO;
    private GradeDAO gradeDAO;
    private atendanceDAO attendanceDAO;
    
    public StudentServiceImpl() throws RemoteException {
        super();
        studentDAO = new studentDAO();
        userDAO = new userDAO();
        courseDAO = new courseDAO();
        gradeDAO = new GradeDAO();
        attendanceDAO = new atendanceDAO();
    }
    
    @Override
    public boolean addStudent(student student, user user) throws RemoteException {
        int userId = userDAO.createUser(user);
        if (userId == -1) return false;
        student.setUserId(userId);
        return studentDAO.addStudent(student);
    }
    
    @Override
    public boolean updateStudent(student student) throws RemoteException {
        return studentDAO.updateStudent(student);
    }
    
    @Override
    public boolean deleteStudent(int studentId) throws RemoteException {
        student s = studentDAO.getStudentById(studentId);
        if (s != null) {
            userDAO.deleteUser(s.getUserId());
            return studentDAO.deleteStudent(studentId);
        }
        return false;
    }
    
   @Override
public List<student> getAllStudents() throws RemoteException {
    List<student> students = studentDAO.getAllStudents();
    for (student s : students) {
        try {
            user u = userDAO.getUserById(s.getUserId());
            if (u != null) {
                s.setFullName(u.getFullName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    return students;
}
  @Override
public boolean enrollStudentToCourse(int studentId, int courseId) throws RemoteException {
    return studentDAO.enrollStudent(studentId, courseId);
}  
    @Override
    public student getStudentById(int studentId) throws RemoteException {
        student s = studentDAO.getStudentById(studentId);
        if (s != null) {
            user u = userDAO.getUserById(s.getUserId());
            if (u != null) {
                s.setFullName(u.getFullName());
            }
        }
        return s;
    }
    
    @Override
    public student getStudentByUserId(int userId) throws RemoteException {
        return studentDAO.getStudentByUserId(userId);
    }
    
    @Override
    public List<student> getStudentsByCourse(int courseId) throws RemoteException {
        return studentDAO.getStudentsByCourse(courseId);
    }
    
    @Override
    public double getStudentGPA(int studentId) throws RemoteException {
        List<course> courses = courseDAO.getCoursesByStudent(studentId);
        double totalPoints = 0;
        double totalCredits = 0;
        for (course c : courses) {
            double courseTotal = gradeDAO.calculateCourseTotal(studentId, c.getCourseId());
            double gradePoint = courseTotal / 20.0; // Simple conversion
            totalPoints += gradePoint * c.getCredits();
            totalCredits += c.getCredits();
        }
        return totalCredits > 0 ? totalPoints / totalCredits : 0.0;
    }
    
    @Override
    public Map<String, Double> getAttendanceSummary(int studentId) throws RemoteException {
        return attendanceDAO.getAttendanceSummary(studentId);
    }
    
    @Override
    public Map<String, Object> getGradeSummary(int studentId) throws RemoteException {
        Map<String, Object> summary = new java.util.HashMap<>();
        List<course> courses = courseDAO.getCoursesByStudent(studentId);
        java.util.Map<String, Double> grades = new java.util.HashMap<>();
        for (course c : courses) {
            double total = gradeDAO.calculateCourseTotal(studentId, c.getCourseId());
            grades.put(c.getCourseName(), total);
        }
        summary.put("grades", grades);
        summary.put("gpa", getStudentGPA(studentId));
        return summary;
    }
    
    @Override
    public List<course> getStudentCourses(int studentId) throws RemoteException {
        return courseDAO.getCoursesByStudent(studentId);
    }
    
    @Override
    public boolean canGraduate(int studentId) throws RemoteException {
        double gpa = getStudentGPA(studentId);
        return gpa >= 2.0;
    }
    
    @Override
    public String getAcademicStanding(int studentId) throws RemoteException {
        double gpa = getStudentGPA(studentId);
        if (gpa >= 3.5) return "Honors";
        if (gpa >= 2.0) return "Good Standing";
        if (gpa >= 1.0) return "Probation";
        return "Suspended";
    }
    
   @Override
public course getCourseById(int courseId) throws RemoteException {
    return courseDAO.getCourseById(courseId);
}
    @Override
    public user getUserById(int userId) throws RemoteException {
        return userDAO.getUserById(userId);
    }
}