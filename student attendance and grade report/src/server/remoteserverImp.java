package server;

import model.*;
import dao.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.*;

public class remoteserverImp extends UnicastRemoteObject implements RemoteService {
    
    private userDAO userDAO;
    private studentDAO studentDAO;
    private teacherDAO teacherDAO;
    private courseDAO courseDAO;
    private atendanceDAO attendanceDAO;   // ✅ fixed spelling
    private GradeDAO gradeDAO;
    private enrollmentDAO enrollmentDAO;
    
    public remoteserverImp() throws RemoteException {
        super();
        userDAO = new userDAO();
        studentDAO = new studentDAO();
        teacherDAO = new teacherDAO();
        courseDAO = new courseDAO();
        attendanceDAO = new atendanceDAO();   // ✅ fixed
        gradeDAO = new GradeDAO();
        enrollmentDAO = new enrollmentDAO();
        System.out.println("Server Implementation initialized");
    }
    
    // ========== AUTHENTICATION ==========
    @Override
    public user login(String username, String password) throws RemoteException {
        return userDAO.getUserByUsernameAndPassword(username, password);
    }
    
    @Override
    public user getUserById(int userId) throws RemoteException {
        return userDAO.getUserById(userId);
    }
    
    // ========== STUDENT MANAGEMENT ==========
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
        return studentDAO.getAllStudents();
    }
    
    @Override
    public student getStudentById(int studentId) throws RemoteException {
        return studentDAO.getStudentById(studentId);
    }
    
    @Override
    public student getStudentByUserId(int userId) throws RemoteException {
        return studentDAO.getStudentByUserId(userId);
    }
    
    // ========== TEACHER MANAGEMENT ==========
    @Override
    public boolean addTeacher(teacher teacher, user user) throws RemoteException {
        int userId = userDAO.createUser(user);
        if (userId == -1) return false;
        teacher.setUserId(userId);
        return teacherDAO.addTeacher(teacher);
    }
    
    @Override
    public boolean updateTeacher(teacher teacher) throws RemoteException {
        return teacherDAO.updateTeacher(teacher);
    }
    
    @Override
    public boolean deleteTeacher(int teacherId) throws RemoteException {
        teacher t = teacherDAO.getTeacherById(teacherId);
        if (t != null) {
            userDAO.deleteUser(t.getUserId());
            return teacherDAO.deleteTeacher(teacherId);
        }
        return false;
    }
    
    @Override
    public List<teacher> getAllTeachers() throws RemoteException {
        return teacherDAO.getAllTeachers();
    }
    
    @Override
    public teacher getTeacherById(int teacherId) throws RemoteException {
        return teacherDAO.getTeacherById(teacherId);
    }
    
    @Override
    public teacher getTeacherByUserId(int userId) throws RemoteException {
        return teacherDAO.getTeacherByUserId(userId);
    }
    
    // ========== COURSE MANAGEMENT ==========
    @Override
    public boolean addCourse(course course) throws RemoteException {
        return courseDAO.addCourse(course);
    }
    
    @Override
    public boolean updateCourse(course course) throws RemoteException {
        // Implement if needed
        return false;
    }
    
    @Override
    public boolean deleteCourse(int courseId) throws RemoteException {
        return courseDAO.deleteCourse(courseId);
    }
    
    @Override
    public List<course> getAllCourses() throws RemoteException {
        return courseDAO.getAllCourses();
    }
    
    @Override
    public course getCourseById(int courseId) throws RemoteException {
        return courseDAO.getCourseById(courseId);
    }
    
    // ========== ASSIGNMENTS & ENROLLMENTS ==========
    @Override
    public boolean assignTeacherToCourse(int teacherId, int courseId) throws RemoteException {
        return courseDAO.assignTeacherToCourse(teacherId, courseId);
    }
    
    @Override
    public boolean enrollStudentToCourse(int studentId, int courseId) throws RemoteException {
        return enrollmentDAO.enrollStudent(studentId, courseId);
    }
    
    @Override
    public boolean removeStudentFromCourse(int studentId, int courseId) throws RemoteException {
        return enrollmentDAO.removeStudentFromCourse(studentId, courseId);
    }
    
    @Override
    public List<student> getStudentsByCourse(int courseId) throws RemoteException {
        return studentDAO.getStudentsByCourse(courseId);
    }
    
    @Override
    public List<course> getCoursesByStudent(int studentId) throws RemoteException {
        return courseDAO.getCoursesByStudent(studentId);
    }
    
    @Override
    public List<course> getCoursesByTeacher(int teacherId) throws RemoteException {
        return courseDAO.getCoursesByTeacher(teacherId);
    }
    
    // ========== ATTENDANCE ==========
    @Override
    public boolean markAttendance(attendance attendance) throws RemoteException {
        return attendanceDAO.markAttendance(attendance);
    }
    
    @Override
    public boolean markMultipleAttendance(List<attendance> attendanceList) throws RemoteException {
        // Implement batch insert in attendanceDAO if not existing
        for (attendance a : attendanceList) {
            if (!attendanceDAO.markAttendance(a)) return false;
        }
        return true;
    }
    
    @Override
    public List<attendance> getAttendanceByStudent(int studentId) throws RemoteException {
        return attendanceDAO.getAttendanceByStudent(studentId);
    }
    
    @Override
    public double getAttendancePercentage(int studentId, int courseId) throws RemoteException {
        return attendanceDAO.getAttendancePercentage(studentId, courseId);
    }
    
    // ========== GRADES ==========
    @Override
    public boolean enterGrade(grade grade) throws RemoteException {
        return gradeDAO.enterGrade(grade);
    }
    
    @Override
    public boolean enterMultipleGrades(List<grade> grades) throws RemoteException {
        // Batch insert – implement in GradeDAO or loop
        for (grade g : grades) {
            if (!gradeDAO.enterGrade(g)) return false;
        }
        return true;
    }
    
    @Override
    public List<grade> getGradesByStudentAndCourse(int studentId, int courseId) throws RemoteException {
        return gradeDAO.getGradesByStudentAndCourse(studentId, courseId);
    }
    
    @Override
    public double calculateCourseTotal(int studentId, int courseId) throws RemoteException {
        return gradeDAO.calculateCourseTotal(studentId, courseId);
    }
    
    @Override
    public double getMyOverallGPA(int studentId) throws RemoteException {
        List<course> courses = courseDAO.getCoursesByStudent(studentId);
        double totalPoints = 0;
        double totalCredits = 0;
        
        for (course c : courses) {
            double courseTotal = gradeDAO.calculateCourseTotal(studentId, c.getCourseId());
            // Convert percentage score to grade point (assuming 100-point scale)
            double gradePoint = scoreToGradePoint(courseTotal);
            totalPoints += gradePoint * c.getCredits();
            totalCredits += c.getCredits();
        }
        return (totalCredits > 0) ? totalPoints / totalCredits : 0.0;
    }
    
    // Helper method to convert percentage (0-100) to grade point (0-4.0)
    private double scoreToGradePoint(double score) {
        if (score >= 90) return 4.0;
        if (score >= 80) return 3.5;
        if (score >= 75) return 3.0;
        if (score >= 70) return 2.5;
        if (score >= 60) return 2.0;
        if (score >= 50) return 1.0;
        return 0.0;
    }
    
    // ========== STUDENT VIEWS (used by studentpanel) ==========
    @Override
    public List<course> viewMyCourses(int studentId) throws RemoteException {
        return courseDAO.getCoursesByStudent(studentId);
    }
    
    @Override
    public Map<String, Double> viewAttendanceSummary(int studentId) throws RemoteException {
        Map<String, Double> summary = new HashMap<>();
        List<course> courses = courseDAO.getCoursesByStudent(studentId);
        for (course c : courses) {
            double percent = attendanceDAO.getAttendancePercentage(studentId, c.getCourseId());
            summary.put(c.getCourseName(), percent);
        }
        return summary;
    }
    
    @Override
    public Map<String, Double> viewGradeSummary(int studentId) throws RemoteException {
        Map<String, Double> summary = new HashMap<>();
        List<course> courses = courseDAO.getCoursesByStudent(studentId);
        for (course c : courses) {
            double total = gradeDAO.calculateCourseTotal(studentId, c.getCourseId());
            summary.put(c.getCourseName(), total);
        }
        return summary;
    }
    
    // ========== REPORTS ==========
    @Override
    public Map<String, Integer> getSystemStatistics() throws RemoteException {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("totalStudents", studentDAO.getAllStudents().size());
        stats.put("totalTeachers", teacherDAO.getAllTeachers().size());
        stats.put("totalCourses", courseDAO.getAllCourses().size());
        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getClassPerformanceReport(int courseId) throws RemoteException {
        List<Map<String, Object>> report = new ArrayList<>();
        List<student> students = studentDAO.getStudentsByCourse(courseId);
        for (student s : students) {
            Map<String, Object> row = new HashMap<>();
            row.put("student", s);
            row.put("total", gradeDAO.calculateCourseTotal(s.getStudentId(), courseId));
            row.put("attendance", attendanceDAO.getAttendancePercentage(s.getStudentId(), courseId));
            report.add(row);
        }
        return report;
    }
}