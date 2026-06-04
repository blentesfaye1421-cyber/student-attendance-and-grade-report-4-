package dao;

import model.student;
import model.user;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class studentDAO {
    
    // Add student
    public boolean addStudent(student student) {
        String sql = "INSERT INTO students (user_id, enrollment_number, department, year_of_study) VALUES (?, ?, ?, ?)";
        try (Connection conn =  DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, student.getUserId());
            pstmt.setString(2, student.getEnrollmentNumber());
            pstmt.setString(3, student.getDepartment());
            pstmt.setInt(4, student.getYearOfStudy());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Update student
    public boolean updateStudent(student student) {
        String sql = "UPDATE students SET enrollment_number=?, department=?, year_of_study=? WHERE student_id=?";
        try (Connection conn =  DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getEnrollmentNumber());
            pstmt.setString(2, student.getDepartment());
            pstmt.setInt(3, student.getYearOfStudy());
            pstmt.setInt(4, student.getStudentId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Delete student
    public boolean deleteStudent(int studentId) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn =  DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get student by ID
    public student getStudentById(int studentId) {
        String sql = "SELECT s.*, u.full_name FROM students s LEFT JOIN users u ON s.user_id = u.user_id WHERE s.student_id = ?";
        try (Connection conn =  DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractStudent(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // Get student by user ID
    public student getStudentByUserId(int userId) {
        String sql = "SELECT s.*, u.full_name FROM students s LEFT JOIN users u ON s.user_id = u.user_id WHERE s.user_id = ?";
        try (Connection conn =  DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractStudent(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // Get all students
    public List<student> getAllStudents() {
        List<student> students = new ArrayList<>();
        String sql = "SELECT s.*, u.full_name FROM students s LEFT JOIN users u ON s.user_id = u.user_id";
        try (Connection conn =  DBconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                students.add(extractStudent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }
    
    // Get students by course (using enrollments table)
    public List<student> getStudentsByCourse(int courseId) {
        List<student> students = new ArrayList<>();
        String sql = "SELECT s.*, u.full_name FROM students s " +
                     "JOIN enrollments e ON s.student_id = e.student_id " +
                     "JOIN users u ON s.user_id = u.user_id " +
                     "WHERE e.course_id = ?";
        try (Connection conn =  DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, courseId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                students.add(extractStudent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }
    
    // Enroll student in course
    public boolean enrollStudent(int studentId, int courseId) {
        String sql = "INSERT INTO enrollments (student_id, course_id, enrollment_date) VALUES (?, ?, CURDATE())";
        try (Connection conn =  DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Remove student from course
    public boolean removeStudentFromCourse(int studentId, int courseId) {
        String sql = "DELETE FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (Connection conn =  DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Check if student is enrolled in course
    public boolean isEnrolled(int studentId, int courseId) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (Connection conn =  DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Extract student from ResultSet
    private student extractStudent(ResultSet rs) throws SQLException {
        student s = new student();
        s.setStudentId(rs.getInt("student_id"));
        s.setUserId(rs.getInt("user_id"));
        s.setEnrollmentNumber(rs.getString("enrollment_number"));
        s.setDepartment(rs.getString("department"));
        s.setYearOfStudy(rs.getInt("year_of_study"));
        try {
            s.setFullName(rs.getString("full_name"));
        } catch (SQLException e) {
            s.setFullName("Unknown");
        }
        return s;
    }
}