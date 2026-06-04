
package service;
import model.student;
import model.user;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;
import model.course;
public interface StudentService extends Remote {
    
    // ========== STUDENT MANAGEMENT ==========
    user getUserById(int userId) throws RemoteException;
   
    boolean addStudent(student student, user user) throws RemoteException;
    
  
    boolean updateStudent(student student) throws RemoteException;
       
boolean enrollStudentToCourse(int studentId, int courseId) throws RemoteException;
     
    boolean deleteStudent(int studentId) throws RemoteException;
    
    List<student> getAllStudents() throws RemoteException;
   
    student getStudentById(int studentId) throws RemoteException;
    
   
    student getStudentByUserId(int userId) throws RemoteException;
    
   
    List<student> getStudentsByCourse(int courseId) throws RemoteException;
    
    // ========== STUDENT ACADEMIC INFO ==========
    
  
    double getStudentGPA(int studentId) throws RemoteException;
    
   
    Map<String, Double> getAttendanceSummary(int studentId) throws RemoteException;
    
   
    Map<String, Object> getGradeSummary(int studentId) throws RemoteException;
    
  
  List<course>getStudentCourses(int studentId) throws RemoteException;
    
    
    boolean canGraduate(int studentId) throws RemoteException;
    
    /**
     * Get student's academic standing
     * Business Logic: Good Standing, Probation, Suspension based on GPA
     */
    String getAcademicStanding(int studentId) throws RemoteException;
    course getCourseById(int courseId) throws RemoteException;
}