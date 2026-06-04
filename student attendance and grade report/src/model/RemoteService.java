package model;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;

public interface RemoteService extends Remote {
    
    // Authentication
    user login(String username, String password) throws RemoteException;
    user getUserById(int userId) throws RemoteException;
    
    // Student Management
    boolean addStudent(student student, user user) throws RemoteException;
    boolean updateStudent(student student) throws RemoteException;
    boolean deleteStudent(int studentId) throws RemoteException;
    List<student> getAllStudents() throws RemoteException;
    student getStudentById(int studentId) throws RemoteException;
    student getStudentByUserId(int userId) throws RemoteException;
    
    // Teacher Management
    boolean addTeacher(teacher teacher, user user) throws RemoteException;
    boolean updateTeacher(teacher teacher) throws RemoteException;
    boolean deleteTeacher(int teacherId) throws RemoteException;
    List<teacher> getAllTeachers() throws RemoteException;
    teacher getTeacherById(int teacherId) throws RemoteException;
    teacher getTeacherByUserId(int userId) throws RemoteException;
    
    // Course Management
    boolean addCourse(course course) throws RemoteException;
    boolean updateCourse(course course) throws RemoteException;
    boolean deleteCourse(int courseId) throws RemoteException;
    List<course> getAllCourses() throws RemoteException;
    course getCourseById(int courseId) throws RemoteException;
    
    // Assignments
    boolean assignTeacherToCourse(int teacherId, int courseId) throws RemoteException;
    boolean enrollStudentToCourse(int studentId, int courseId) throws RemoteException;
    boolean removeStudentFromCourse(int studentId, int courseId) throws RemoteException;
    List<student> getStudentsByCourse(int courseId) throws RemoteException;
    List<course> getCoursesByStudent(int studentId) throws RemoteException;
    List<course> getCoursesByTeacher(int teacherId) throws RemoteException;
    
    // Attendance
    boolean markAttendance(attendance attendance) throws RemoteException;
    boolean markMultipleAttendance(List<attendance> attendanceList) throws RemoteException;
    List<attendance> getAttendanceByStudent(int studentId) throws RemoteException;
    double getAttendancePercentage(int studentId, int courseId) throws RemoteException;
    
    // Grades
    boolean enterGrade(grade grade) throws RemoteException;
    boolean enterMultipleGrades(List<grade> grades) throws RemoteException;
    List<grade> getGradesByStudentAndCourse(int studentId, int courseId) throws RemoteException;
    double calculateCourseTotal(int studentId, int courseId) throws RemoteException;
    double getMyOverallGPA(int studentId) throws RemoteException;
    
    // Student Views
    List<course> viewMyCourses(int studentId) throws RemoteException;
    Map<String, Double> viewAttendanceSummary(int studentId) throws RemoteException;
    Map<String, Double> viewGradeSummary(int studentId) throws RemoteException;
    
    // Reports
    Map<String, Integer> getSystemStatistics() throws RemoteException;
    List<Map<String, Object>> getClassPerformanceReport(int courseId) throws RemoteException;
}