package service;

import model.grade;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

public interface GradeService extends Remote {
    
    boolean enterGrade(grade grade) throws RemoteException;
boolean deleteGradesByCourse(int courseId) throws RemoteException;
    boolean enterMultipleGrades(List<grade> grades) throws RemoteException;
    
    List<grade> getGradesByStudentAndCourse(int studentId, int courseId) throws RemoteException;
    
    double calculateCourseTotal(int studentId, int courseId) throws RemoteException;
    
    double calculateGPA(int studentId) throws RemoteException;
    
    Map<String, Object> getGradeReport(int studentId, int courseId) throws RemoteException;
    
    Map<Integer, Double> getAllStudentGrades(int courseId) throws RemoteException;
    
    List<grade> getStudentAllGrades(int studentId) throws RemoteException;
    
    boolean updateGrade(grade grade) throws RemoteException;
    
    boolean deleteGrade(int gradeId) throws RemoteException;
    
    Map<String, Double> getCourseStatistics(int courseId) throws RemoteException;
    
    List<grade> getGradesByCourse(int courseId) throws RemoteException;
    
    boolean publishGrades(int courseId) throws RemoteException;
    
    Map<String, Integer> getGradeDistribution(int courseId) throws RemoteException;
    
    String exportGradesToCSV(int courseId) throws RemoteException;
    
    String generateGradeReport(int courseId) throws RemoteException;
    
    // Add this method
    List<String> getMissingAssessments(int studentId, int courseId) throws RemoteException;
}