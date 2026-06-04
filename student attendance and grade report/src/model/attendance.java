package model;

import java.io.Serializable;
import java.time.LocalDate;

public class attendance implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int attendanceId;
    private int studentId;
    private int courseId;
    private LocalDate date;
    private String status;
    private long markedBy;
    private String courseName;
    
    public attendance() {}
    
    public int getAttendanceId() { return attendanceId; }
    public void setAttendanceId(int attendanceId) { this.attendanceId = attendanceId; }
    
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public long getMarkedBy() { return markedBy; }
    public void setMarkedBy(long markedBy) { this.markedBy = markedBy; }
    
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
}