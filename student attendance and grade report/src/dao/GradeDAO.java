package dao;

import model.grade;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GradeDAO {
    
    // Add grade
    public boolean enterGrade(grade grade) {
        String sql = "INSERT INTO grades (student_id, course_id, assessment_type, assessment_name, score, max_score, weight) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, grade.getStudentId());
            pstmt.setInt(2, grade.getCourseId());
            pstmt.setString(3, grade.getAssessmentType());
            pstmt.setString(4, grade.getAssessmentName());
            pstmt.setDouble(5, grade.getScore());
            pstmt.setDouble(6, grade.getMaxScore());
            pstmt.setDouble(7, grade.getWeight());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get grades by student and course
    public List<grade> getGradesByStudentAndCourse(int studentId, int courseId) {
        List<grade> grades = new ArrayList<>();
        String sql = "SELECT * FROM grades WHERE student_id = ? AND course_id = ?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                grades.add(extractGrade(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return grades;
    }
    
    // Calculate course total
    public double calculateCourseTotal(int studentId, int courseId) {
        String sql = "SELECT SUM((score / max_score) * weight) as total FROM grades WHERE student_id = ? AND course_id = ?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
    
    // Update grade
    public boolean updateGrade(grade grade) {
        String sql = "UPDATE grades SET score=?, max_score=?, weight=? WHERE grade_id=?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, grade.getScore());
            pstmt.setDouble(2, grade.getMaxScore());
            pstmt.setDouble(3, grade.getWeight());
            pstmt.setInt(4, grade.getGradeId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Delete grade
    public boolean deleteGrade(int gradeId) {
        String sql = "DELETE FROM grades WHERE grade_id = ?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, gradeId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Publish grades (set a flag)
    public boolean publishGrades(int courseId) {
        String sql = "UPDATE grades SET is_published = true WHERE course_id = ?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, courseId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean deleteGradesByCourse(int courseId) {
    String sql = "DELETE FROM grades WHERE course_id = ?";
    try (Connection conn = DBconnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, courseId);
        return pstmt.executeUpdate() >= 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
    
    private grade extractGrade(ResultSet rs) throws SQLException {
        grade g = new grade();
        g.setGradeId(rs.getInt("grade_id"));
        g.setStudentId(rs.getInt("student_id"));
        g.setCourseId(rs.getInt("course_id"));
        g.setAssessmentType(rs.getString("assessment_type"));
        g.setAssessmentName(rs.getString("assessment_name"));
        g.setScore(rs.getDouble("score"));
        g.setMaxScore(rs.getDouble("max_score"));
        g.setWeight(rs.getDouble("weight"));
        return g;
    }
}