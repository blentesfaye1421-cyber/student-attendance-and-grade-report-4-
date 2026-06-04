package service;

import model.attendance;
import model.student;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AttendanceService extends Remote {
    
    boolean markAttendance(attendance attendance) throws RemoteException;
    
    boolean markMultipleAttendance(List<attendance> attendanceList) throws RemoteException;
    
    List<attendance> getAttendanceByStudent(int studentId) throws RemoteException;
    
    List<attendance> getAttendanceByCourse(int courseId) throws RemoteException;
    
    List<attendance> getAttendanceByCourseAndDate(int courseId, LocalDate date) throws RemoteException;
    
    double getAttendancePercentage(int studentId, int courseId) throws RemoteException;
    
    Map<String, Double> getAttendanceSummary(int studentId) throws RemoteException;
    
    List<student> getStudentsWithLowAttendance(int courseId, double threshold) throws RemoteException;
    
    Map<String, Double> getCourseAttendanceStatistics(int courseId) throws RemoteException;
    
    boolean updateAttendance(attendance attendance) throws RemoteException;
    
    boolean deleteAttendance(int attendanceId) throws RemoteException;
    
    List<attendance> getAttendanceByStudentAndCourse(int studentId, int courseId) throws RemoteException;

    // This returns String (e.g., "Good", "Warning", "Critical")
    String getAttendanceStatus(int studentId, int courseId) throws RemoteException;
    
    double calculateAttendancePoints(int studentId, int courseId, double weight) throws RemoteException;
}