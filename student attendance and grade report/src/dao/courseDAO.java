package dao;

import model.course;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class courseDAO {
    
    // Add new course
   public boolean addCourse(course course) {
    String sql = "INSERT INTO courses (course_code, course_name, credits, department) VALUES (?, ?, ?, ?)";
    try (Connection conn = DBconnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, course.getCourseCode());
        pstmt.setString(2, course.getCourseName());
        pstmt.setInt(3, course.getCredits());
        pstmt.setString(4, course.getDepartment());
        return pstmt.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
    // Update course
    public boolean updateCourse(course course) {
        String sql = "UPDATE courses SET course_code=?, course_name=?, credits=?, department=?, teacher_id=? WHERE course_id=?";
        
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, course.getCourseCode());
            pstmt.setString(2, course.getCourseName());
            pstmt.setInt(3, course.getCredits());
            pstmt.setString(4, course.getDepartment());
            pstmt.setObject(5, course.getTeacherId() > 0 ? course.getTeacherId() : null);
            pstmt.setInt(6, course.getCourseId());
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Delete course
    public boolean deleteCourse(int courseId) {
        String sql = "DELETE FROM courses WHERE course_id=?";
        
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, courseId);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get course by ID
    public course getCourseById(int courseId) {
        String sql = "SELECT * FROM courses WHERE course_id=?";
        
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, courseId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractCourseFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // Get all courses
    public List<course> getAllCourses() {
        List<course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses ORDER BY course_id";
        
        try (Connection conn = DBconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                courses.add(extractCourseFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }
    
    // Get courses by department
    public List<course> getCoursesByDepartment(String department) {
        List<course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses WHERE department=? ORDER BY course_code";
        
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, department);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                courses.add(extractCourseFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }
    
    // Get courses by teacher
    public List<course> getCoursesByTeacher(int teacherId) {
        List<course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses WHERE teacher_id=? ORDER BY course_code";
        
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, teacherId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                courses.add(extractCourseFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }
    
    // Assign teacher to course
    public boolean assignTeacherToCourse(long teacherId, int courseId) {
        String sql = "UPDATE courses SET teacher_id=? WHERE course_id=?";
        
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, teacherId);
            pstmt.setInt(2, courseId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Remove teacher from course
    public boolean removeTeacherFromCourse(int courseId) {
        String sql = "UPDATE courses SET teacher_id=NULL WHERE course_id=?";
        
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, courseId);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Search courses
    public List<course> searchCourses(String keyword) {
        List<course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses WHERE course_code LIKE ? OR course_name LIKE ? OR department LIKE ?";
        
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                courses.add(extractCourseFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }
    
    // Get total courses count
//    public int getTotalCourses() {
//        String sql = "SELECT COUNT(*) FROM courses";
//        
//        try (Connection conn = DBconnection.getConnection();
//             Statement stmt = conn.createStatement();
//             ResultSet rs = stmt.executeQuery(sql)) {
//            
//            if (rs.next()) {
//                return rs.getInt(1);
//            }
//            
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return 0;
//    }
    
    // Helper method to extract course from ResultSet
    private course extractCourseFromResultSet(ResultSet rs) throws SQLException {
        course course = new course();
        course.setCourseId(rs.getInt("course_id"));
        course.setCourseCode(rs.getString("course_code"));
        course.setCourseName(rs.getString("course_name"));
        course.setCredits(rs.getInt("credits"));
        course.setDepartment(rs.getString("department"));
        
        long teacherId = rs.getLong("teacher_id");
        if (!rs.wasNull()) {
            course.setTeacherId(teacherId);
        }
        
        return course;
    }
    public int getTotalCourses() {
    String sql = "SELECT COUNT(*) FROM courses";
    try (Connection conn = DBconnection.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {
        if (rs.next()) {
            return rs.getInt(1);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0;
}
    // Add this method to courseDAO.java
public List<course> getCoursesByStudent(int studentId) {
    List<course> courses = new ArrayList<>();
    String sql = "SELECT c.* FROM courses c " +
                 "JOIN enrollments e ON c.course_id = e.course_id " +
                 "WHERE e.student_id = ?";
    try (Connection conn = DBconnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, studentId);
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) {
            courses.add(extractCourse(rs));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return courses;
}

// Also add extractCourse helper method if not exists
private course extractCourse(ResultSet rs) throws SQLException {
    course c = new course();
    c.setCourseId(rs.getInt("course_id"));
    c.setCourseCode(rs.getString("course_code"));
    c.setCourseName(rs.getString("course_name"));
    c.setCredits(rs.getInt("credits"));
    c.setDepartment(rs.getString("department"));
    c.setTeacherId(rs.getLong("teacher_id"));
    return c;
}
}