package dao;

import model.teacher;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class teacherDAO {

    public teacher getTeacherById(long teacherId) {
        String sql = "SELECT t.*, u.full_name FROM teachers t LEFT JOIN users u ON t.user_id = u.user_id WHERE t.teacher_id = ?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, teacherId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return extractTeacher(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public teacher getTeacherByUserId(long userId) {
        String sql = "SELECT t.*, u.full_name FROM teachers t LEFT JOIN users u ON t.user_id = u.user_id WHERE t.user_id = ?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return extractTeacher(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<teacher> getAllTeachers() {
        List<teacher> list = new ArrayList<>();
        String sql = "SELECT t.*, u.full_name FROM teachers t LEFT JOIN users u ON t.user_id = u.user_id";
        try (Connection conn = DBconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(extractTeacher(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean addTeacher(teacher t) {
        String sql = "INSERT INTO teachers (user_id, teacher_code, department, qualification, hire_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, t.getUserId());
            pstmt.setString(2, t.getTeacherCode());
            pstmt.setString(3, t.getDepartment());
            pstmt.setString(4, t.getQualification());
            
            java.time.LocalDate hireDate = t.getHireDate();
            if (hireDate == null) {
                hireDate = java.time.LocalDate.now();
            }
            pstmt.setDate(5, java.sql.Date.valueOf(hireDate));
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
        return false;
    }

    public boolean updateTeacher(teacher t) {
        String sql = "UPDATE teachers SET teacher_code=?, department=?, qualification=?, hire_date=? WHERE teacher_id=?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, t.getTeacherCode());
            pstmt.setString(2, t.getDepartment());
            pstmt.setString(3, t.getQualification());
            
            java.time.LocalDate hireDate = t.getHireDate();
            if (hireDate == null) {
                hireDate = java.time.LocalDate.now();
            }
            pstmt.setDate(4, java.sql.Date.valueOf(hireDate));
            pstmt.setLong(5, t.getTeacherId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deleteTeacher(long teacherId) {
        String sql = "DELETE FROM teachers WHERE teacher_id = ?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, teacherId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int getTotalTeachers() {
        String sql = "SELECT COUNT(*) FROM teachers";
        try (Connection conn = DBconnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private teacher extractTeacher(ResultSet rs) throws SQLException {
        teacher t = new teacher();
        t.setTeacherId(rs.getInt("teacher_id"));
        t.setUserId(rs.getInt("user_id"));
        t.setTeacherCode(rs.getString("teacher_code"));
        t.setDepartment(rs.getString("department"));
        t.setQualification(rs.getString("qualification"));
        
        // Handle nullable hire_date
        Date sqlDate = rs.getDate("hire_date");
        if (sqlDate != null) {
            t.setHireDate(sqlDate.toLocalDate());
        } else {
            t.setHireDate(java.time.LocalDate.now());
        }
        
        // Set full name from joined users table
        try {
            t.setFullName(rs.getString("full_name"));
        } catch (SQLException e) {
            // Column might not exist
        }
        
        return t;
    }
}