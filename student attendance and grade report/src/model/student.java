package model;

import java.io.Serializable;

public class student implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int studentId;
    private int userId;
    private String enrollmentNumber;
    private String department;
    private int yearOfStudy;
    private String semester;
    private String fullName;  // Add this field
    
    // Constructors
    public student() {}
    
    public student(int studentId, int userId, String enrollmentNumber, String department, int yearOfStudy) {
        this.studentId = studentId;
        this.userId = userId;
        this.enrollmentNumber = enrollmentNumber;
        this.department = department;
        this.yearOfStudy = yearOfStudy;
    }
    
    // Getters and Setters
    public int getStudentId() { 
        return studentId; 
    }
    
    public void setStudentId(int studentId) { 
        this.studentId = studentId; 
    }
    
    public int getUserId() { 
        return userId; 
    }
    
    public void setUserId(int userId) { 
        this.userId = userId; 
    }
    
    public String getEnrollmentNumber() { 
        return enrollmentNumber; 
    }
    
    public void setEnrollmentNumber(String enrollmentNumber) { 
        this.enrollmentNumber = enrollmentNumber; 
    }
    
    public String getDepartment() { 
        return department; 
    }
    
    public void setDepartment(String department) { 
        this.department = department; 
    }
    
    public int getYearOfStudy() { 
        return yearOfStudy; 
    }
    
    public void setYearOfStudy(int yearOfStudy) { 
        this.yearOfStudy = yearOfStudy; 
    }
    
    public String getSemester() { 
        return semester; 
    }
    
    public void setSemester(String semester) { 
        this.semester = semester; 
    }
    
    // Add these methods for fullName
    public String getFullName() { 
        return fullName; 
    }
    
    public void setFullName(String fullName) { 
        this.fullName = fullName; 
    }
}