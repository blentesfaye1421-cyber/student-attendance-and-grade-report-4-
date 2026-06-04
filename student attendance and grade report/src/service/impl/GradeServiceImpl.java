package service.impl;

import model.*;
import dao.*;
import service.GradeService;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;

public class GradeServiceImpl extends UnicastRemoteObject implements GradeService {
    
    private GradeDAO gradeDAO;
    private courseDAO courseDAO;
    private studentDAO studentDAO;
    
    public GradeServiceImpl() throws RemoteException {
        super();
        gradeDAO = new GradeDAO();
        courseDAO = new courseDAO();
        studentDAO = new studentDAO();
    }
    
    @Override
    public boolean enterGrade(grade grade) throws RemoteException {
        return gradeDAO.enterGrade(grade);
    }
    
    @Override
    public boolean enterMultipleGrades(List<grade> grades) throws RemoteException {
        for (grade g : grades) {
            if (!gradeDAO.enterGrade(g)) return false;
        }
        return true;
    }
    @Override
public List<String> getMissingAssessments(int studentId, int courseId) throws RemoteException {
    List<String> missingAssessments = new ArrayList<>();
    List<grade> existingGrades = gradeDAO.getGradesByStudentAndCourse(studentId, courseId);
    
    // Expected assessment types
    String[] expectedAssessments = {"Quiz", "Homework", "Midterm", "Final"};
    
    for (String expected : expectedAssessments) {
        boolean found = false;
        for (grade g : existingGrades) {
            if (g.getAssessmentType() != null && g.getAssessmentType().equalsIgnoreCase(expected)) {
                found = true;
                break;
            }
        }
        if (!found) {
            missingAssessments.add(expected);
        }
    }
    return missingAssessments;
}
    
    @Override
    public List<grade> getGradesByStudentAndCourse(int studentId, int courseId) throws RemoteException {
        return gradeDAO.getGradesByStudentAndCourse(studentId, courseId);
    }
    
    @Override
    public double calculateCourseTotal(int studentId, int courseId) throws RemoteException {
        return gradeDAO.calculateCourseTotal(studentId, courseId);
    }
    
//    @Override
    public double calculateGPA(int studentId) throws RemoteException {
        List<course> courses = courseDAO.getCoursesByStudent(studentId);
        double totalPoints = 0;
        double totalCredits = 0;
        for (course c : courses) {
            double courseTotal = gradeDAO.calculateCourseTotal(studentId, c.getCourseId());
            double gradePoint = courseTotal / 20.0;
            totalPoints += gradePoint * c.getCredits();
            totalCredits += c.getCredits();
        }
        return totalCredits > 0 ? totalPoints / totalCredits : 0.0;
    }
    
   // @Override
    public Map<String, Object> getGradeReport(int studentId, int courseId) throws RemoteException {
        Map<String, Object> report = new HashMap<>();
        List<grade> grades = gradeDAO.getGradesByStudentAndCourse(studentId, courseId);
        double total = gradeDAO.calculateCourseTotal(studentId, courseId);
        report.put("grades", grades);
        report.put("total", total);
        report.put("gradePoint", total / 20.0);
        return report;
    }
    
  //  @Override
    public Map<Integer, Double> getAllStudentGrades(int courseId) throws RemoteException {
        List<student> students = studentDAO.getStudentsByCourse(courseId);
        Map<Integer, Double> grades = new HashMap<>();
        for (student s : students) {
            double total = gradeDAO.calculateCourseTotal(s.getStudentId(), courseId);
            grades.put(s.getStudentId(), total);
        }
        return grades;
    }
    
//    @Override
    public List<grade> getStudentAllGrades(int studentId) throws RemoteException {
        List<grade> allGrades = new ArrayList<>();
        List<course> courses = courseDAO.getCoursesByStudent(studentId);
        for (course c : courses) {
            allGrades.addAll(gradeDAO.getGradesByStudentAndCourse(studentId, c.getCourseId()));
        }
        return allGrades;
    }
    
    //@Override
    public boolean updateGrade(grade grade) throws RemoteException {
        return gradeDAO.updateGrade(grade);
    }
    
    @Override
    public boolean deleteGrade(int gradeId) throws RemoteException {
        return gradeDAO.deleteGrade(gradeId);
    }
    
  //  @Override
    public Map<String, Double> getCourseStatistics(int courseId) throws RemoteException {
        Map<String, Double> stats = new HashMap<>();
        List<student> students = studentDAO.getStudentsByCourse(courseId);
        double sum = 0;
        double max = 0;
        double min = 100;
        int count = 0;
        for (student s : students) {
            double total = gradeDAO.calculateCourseTotal(s.getStudentId(), courseId);
            sum += total;
            count++;
            max = Math.max(max, total);
            min = Math.min(min, total);
        }
        stats.put("average", count > 0 ? sum / count : 0);
        stats.put("highest", max);
        stats.put("lowest", min);
        return stats;
    }
    
    //@Override
    public List<grade> getGradesByCourse(int courseId) throws RemoteException {
        List<grade> allGrades = new ArrayList<>();
        List<student> students = studentDAO.getStudentsByCourse(courseId);
        for (student s : students) {
            allGrades.addAll(gradeDAO.getGradesByStudentAndCourse(s.getStudentId(), courseId));
        }
        return allGrades;
        
    }
    @Override
public boolean deleteGradesByCourse(int courseId) throws RemoteException {
    return gradeDAO.deleteGradesByCourse(courseId);
}
   // @Override
    public boolean publishGrades(int courseId) throws RemoteException {
        return gradeDAO.publishGrades(courseId);
    }
    
    @Override
    public Map<String, Integer> getGradeDistribution(int courseId) throws RemoteException {
        Map<String, Integer> distribution = new HashMap<>();
        distribution.put("A", 0);
        distribution.put("B", 0);
        distribution.put("C", 0);
        distribution.put("D", 0);
        distribution.put("F", 0);
        List<student> students = studentDAO.getStudentsByCourse(courseId);
        for (student s : students) {
            double total = gradeDAO.calculateCourseTotal(s.getStudentId(), courseId);
            String grade = getLetterGrade(total);
            distribution.put(grade, distribution.getOrDefault(grade, 0) + 1);
        }
        return distribution;
    }
    
    @Override
    public String exportGradesToCSV(int courseId) throws RemoteException {
        StringBuilder csv = new StringBuilder();
        csv.append("Student ID,Name,Total Score,Grade\n");
        List<student> students = studentDAO.getStudentsByCourse(courseId);
        for (student s : students) {
            double total = gradeDAO.calculateCourseTotal(s.getStudentId(), courseId);
            csv.append(s.getStudentId()).append(",");
            csv.append(s.getFullName()).append(",");
            csv.append(total).append(",");
            csv.append(getLetterGrade(total)).append("\n");
        }
        return csv.toString();
    }
    
    @Override
    public String generateGradeReport(int courseId) throws RemoteException {
        StringBuilder report = new StringBuilder();
        report.append("=== COURSE GRADE REPORT ===\n\n");
        List<student> students = studentDAO.getStudentsByCourse(courseId);
        for (student s : students) {
            double total = gradeDAO.calculateCourseTotal(s.getStudentId(), courseId);
            report.append("Student: ").append(s.getFullName()).append("\n");
            report.append("ID: ").append(s.getStudentId()).append("\n");
            report.append("Total Score: ").append(String.format("%.2f", total)).append("\n");
            report.append("Grade: ").append(getLetterGrade(total)).append("\n");
            report.append("------------------------\n");
        }
        return report.toString();
    }
    
    private String getLetterGrade(double score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }
}