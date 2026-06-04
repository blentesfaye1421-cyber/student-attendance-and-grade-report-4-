package model;

import java.io.Serializable;

public class grade implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int gradeId;
    private int studentId;
    private int courseId;
    private String assessmentType;
    private String assessmentName;
    private double score;
    private double maxScore;
    private double weight;
    private String courseCode;
    private String courseName;
    private int credits;
    
    public grade() {}
    
    public int getGradeId() { return gradeId; }
    public void setGradeId(int gradeId) { this.gradeId = gradeId; }
    
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    
    public String getAssessmentType() { return assessmentType; }
    public void setAssessmentType(String assessmentType) { this.assessmentType = assessmentType; }
    
    public String getAssessmentName() { return assessmentName; }
    public void setAssessmentName(String assessmentName) { this.assessmentName = assessmentName; }
    
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    
    public double getMaxScore() { return maxScore; }
    public void setMaxScore(double maxScore) { this.maxScore = maxScore; }
    
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    
    public double getGradePoint() {
        double percentage = (score / maxScore) * 100;
        if (percentage >= 90) return 4.0;
        if (percentage >= 80) return 3.5;
        if (percentage >= 75) return 3.0;
        if (percentage >= 70) return 2.5;
        if (percentage >= 60) return 2.0;
        if (percentage >= 50) return 1.0;
        return 0.0;
    }
}