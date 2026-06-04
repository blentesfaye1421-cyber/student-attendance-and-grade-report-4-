package model;

import java.io.Serializable;
import java.time.LocalDate;

public class teacher implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int teacherId;
    private int userId;
    private String teacherCode;
    private String department;
    private String qualification;
    private LocalDate hireDate;
    private String fullName;
    
    public teacher() {
        this.hireDate = LocalDate.now(); // Default hire date
    }
    
    public teacher(int teacherId, int userId, String teacherCode, String department) {
        this.teacherId = teacherId;
        this.userId = userId;
        this.teacherCode = teacherCode;
        this.department = department;
        this.hireDate = LocalDate.now();
    }
    
    // Getters and Setters
    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getTeacherCode() { return teacherCode; }
    public void setTeacherCode(String teacherCode) { this.teacherCode = teacherCode; }
    
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
    
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
}