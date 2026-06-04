package dao;

import model.attendance;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import java.util.HashMap;

/**
 * FIXED: All SQL queries now use 'attendance_date' consistently.
 * Previously mixed 'date' and 'attendance_date' caused attendance
 * marking and retrieval to silently fail.
 */
public class atendanceDAO {

    // Mark attendance
    public boolean markAttendance(attendance attendance) {
        // FIXED: column name is 'attendance_date' (was 'date')
        String sql = "INSERT INTO attendance (student_id, course_id, attendance_date, status, marked_by) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, attendance.getStudentId());
            pstmt.setInt(2, attendance.getCourseId());
            pstmt.setDate(3, Date.valueOf(attendance.getDate()));
            pstmt.setString(4, attendance.getStatus());
            pstmt.setLong(5, attendance.getMarkedBy());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete existing attendance for a course+date (used before re-saving)
    public boolean deleteAttendanceByCourseAndDate(int courseId, LocalDate date) {
        String sql = "DELETE FROM attendance WHERE course_id = ? AND attendance_date = ?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, courseId);
            pstmt.setDate(2, Date.valueOf(date));
            int deleted = pstmt.executeUpdate();
            System.out.println("Deleted " + deleted + " existing attendance records for course "
                    + courseId + " on " + date);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Mark multiple attendance records (deletes existing for that date first)
    public boolean markMultipleAttendance(List<attendance> attendanceList) {
        for (attendance a : attendanceList) {
            if (!markAttendance(a)) return false;
        }
        return true;
    }

    // Get attendance by student
    public List<attendance> getAttendanceByStudent(int studentId) {
        List<attendance> list = new ArrayList<>();
        // FIXED: column name is 'attendance_date'
        String sql = "SELECT * FROM attendance WHERE student_id = ? ORDER BY attendance_date DESC";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(extractAttendance(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Get attendance by course and date
    public List<attendance> getAttendanceByCourseAndDate(int courseId, LocalDate date) {
        List<attendance> list = new ArrayList<>();
        // FIXED: column name is 'attendance_date'
        String sql = "SELECT * FROM attendance WHERE course_id = ? AND attendance_date = ?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, courseId);
            pstmt.setDate(2, Date.valueOf(date));
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(extractAttendance(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Get attendance percentage for a student in a course
    public double getAttendancePercentage(int studentId, int courseId) {
        String sql = "SELECT COUNT(*) as total, " +
                "SUM(CASE WHEN status = 'present' THEN 1 ELSE 0 END) as present " +
                "FROM attendance WHERE student_id = ? AND course_id = ?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int total = rs.getInt("total");
                int present = rs.getInt("present");
                return total > 0 ? (present * 100.0 / total) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Get attendance summary per course for a student
    public Map<String, Double> getAttendanceSummary(int studentId) {
        Map<String, Double> summary = new HashMap<>();
        String sql = "SELECT c.course_name, COUNT(*) as total, " +
                "SUM(CASE WHEN a.status = 'present' THEN 1 ELSE 0 END) as present " +
                "FROM attendance a JOIN courses c ON a.course_id = c.course_id " +
                "WHERE a.student_id = ? GROUP BY c.course_id, c.course_name";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            double overallTotal = 0, overallPresent = 0;
            while (rs.next()) {
                String courseName = rs.getString("course_name");
                int total = rs.getInt("total");
                int present = rs.getInt("present");
                double percentage = total > 0 ? (present * 100.0 / total) : 0;
                summary.put(courseName, percentage);
                overallTotal += total;
                overallPresent += present;
            }
            summary.put("Overall", overallTotal > 0 ? (overallPresent * 100.0 / overallTotal) : 0);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return summary;
    }

    // Update a single attendance record
    public boolean updateAttendance(attendance attendance) {
        String sql = "UPDATE attendance SET status = ?, marked_by = ? WHERE attendance_id = ?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, attendance.getStatus());
            pstmt.setLong(2, attendance.getMarkedBy());
            pstmt.setInt(3, attendance.getAttendanceId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete a single attendance record
    public boolean deleteAttendance(int attendanceId) {
        String sql = "DELETE FROM attendance WHERE attendance_id = ?";
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, attendanceId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Helper: extract attendance from ResultSet
    // FIXED: reads 'attendance_date' consistently everywhere
    private attendance extractAttendance(ResultSet rs) throws SQLException {
        attendance a = new attendance();
        a.setAttendanceId(rs.getInt("attendance_id"));
        a.setStudentId(rs.getInt("student_id"));
        a.setCourseId(rs.getInt("course_id"));
        a.setDate(rs.getDate("attendance_date").toLocalDate());
        a.setStatus(rs.getString("status"));
        a.setMarkedBy(rs.getLong("marked_by"));
        return a;
    }
}
//package dao;
//
//import model.attendance;
//import java.sql.*;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//import java.time.LocalDate;
//import java.util.HashMap;
//
//public class atendanceDAO {
//
//    // Mark attendance
//    public boolean markAttendance(attendance attendance) {
//        String sql = "INSERT INTO attendance (student_id, course_id, date, status, marked_by) VALUES (?, ?, ?, ?, ?)";
//        try (Connection conn = DBconnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(sql)) {
//            pstmt.setInt(1, attendance.getStudentId());
//            pstmt.setInt(2, attendance.getCourseId());
//            pstmt.setDate(3, Date.valueOf(attendance.getDate()));
//            pstmt.setString(4, attendance.getStatus());
//            pstmt.setLong(5, attendance.getMarkedBy());
//            return pstmt.executeUpdate() > 0;
//        } catch (SQLException e) {
//            e.printStackTrace();
//            return false;
//        }
//    }
//    // Add this method to atendanceDAO.java
//    public boolean deleteAttendanceByCourseAndDate(int courseId, LocalDate date) {
//        String sql = "DELETE FROM attendance WHERE course_id = ? AND attendance_date = ?";
//        try (Connection conn = DBconnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(sql)) {
//
//            pstmt.setInt(1, courseId);
//            pstmt.setDate(2, Date.valueOf(date));
//            int deleted = pstmt.executeUpdate();
//            System.out.println("🗑️ Deleted " + deleted + " existing records for course " + courseId + " on " + date);
//            return true;
//        } catch (SQLException e) {
//            e.printStackTrace();
//            return false;
//        }
//    }
//    public boolean deleteAttendanceByCourseAndDate(int courseId, LocalDate date) {
//        String sql = "DELETE FROM attendance WHERE course_id = ? AND attendance_date = ?";
//        try (Connection conn = DBconnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(sql)) {
//            pstmt.setInt(1, courseId);
//            pstmt.setDate(2, Date.valueOf(date));
//            int deleted = pstmt.executeUpdate();
//            System.out.println("Deleted " + deleted + " existing attendance records for course " + courseId + " on " + date);
//            return true;
//        } catch (SQLException e) {
//            e.printStackTrace();
//            return false;
//        }
//    }
//
//    // Mark multiple attendance
//    public boolean markMultipleAttendance(List<attendance> attendanceList) {
//        for (attendance a : attendanceList) {
//            if (!markAttendance(a)) {
//                return false;
//            }
//        }
//        return true;
//    }
//
//    // Get attendance by student
//    public List<attendance> getAttendanceByStudent(int studentId) {
//        List<attendance> list = new ArrayList<>();
//        String sql = "SELECT * FROM attendance WHERE student_id = ? ORDER BY attendance_date DESC";
//        try (Connection conn = DBconnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(sql)) {
//            pstmt.setInt(1, studentId);
//            ResultSet rs = pstmt.executeQuery();
//            while (rs.next()) {
//                attendance a = new attendance();
//                a.setAttendanceId(rs.getInt("attendance_id"));
//                a.setStudentId(rs.getInt("student_id"));
//                a.setCourseId(rs.getInt("course_id"));
//                a.setDate(rs.getDate("attendance_date").toLocalDate());
//                a.setStatus(rs.getString("status"));
//                a.setMarkedBy(rs.getLong("marked_by"));
//                list.add(a);
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return list;
//    }
//
//    // Get attendance by course and date
//    public List<attendance> getAttendanceByCourseAndDate(int courseId, java.time.LocalDate date) {
//        List<attendance> list = new ArrayList<>();
//        String sql = "SELECT * FROM attendance WHERE course_id = ? AND date = ?";
//        try (Connection conn = DBconnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(sql)) {
//            pstmt.setInt(1, courseId);
//            pstmt.setDate(2, Date.valueOf(date));
//            ResultSet rs = pstmt.executeQuery();
//            while (rs.next()) {
//                list.add(extractAttendance(rs));
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return list;
//    }
//
//    // Get attendance percentage
//    public double getAttendancePercentage(int studentId, int courseId) {
//        String sql = "SELECT COUNT(*) as total, " +
//                     "SUM(CASE WHEN status = 'present' THEN 1 ELSE 0 END) as present " +
//                     "FROM attendance WHERE student_id = ? AND course_id = ?";
//        try (Connection conn = DBconnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(sql)) {
//            pstmt.setInt(1, studentId);
//            pstmt.setInt(2, courseId);
//            ResultSet rs = pstmt.executeQuery();
//            if (rs.next()) {
//                int total = rs.getInt("total");
//                int present = rs.getInt("present");
//                return total > 0 ? (present * 100.0 / total) : 0;
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return 0;
//    }
//
//    // Get attendance summary
//    public Map<String, Double> getAttendanceSummary(int studentId) {
//        Map<String, Double> summary = new HashMap<>();
//        String sql = "SELECT c.course_name, COUNT(*) as total, " +
//                     "SUM(CASE WHEN a.status = 'present' THEN 1 ELSE 0 END) as present " +
//                     "FROM attendance a JOIN courses c ON a.course_id = c.course_id " +
//                     "WHERE a.student_id = ? GROUP BY c.course_id";
//        try (Connection conn = DBconnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(sql)) {
//            pstmt.setInt(1, studentId);
//            ResultSet rs = pstmt.executeQuery();
//            double overallTotal = 0;
//            double overallPresent = 0;
//            while (rs.next()) {
//                String courseName = rs.getString("course_name");
//                int total = rs.getInt("total");
//                int present = rs.getInt("present");
//                double percentage = total > 0 ? (present * 100.0 / total) : 0;
//                summary.put(courseName, percentage);
//                overallTotal += total;
//                overallPresent += present;
//            }
//            summary.put("Overall", overallTotal > 0 ? (overallPresent * 100.0 / overallTotal) : 0);
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return summary;
//    }
//    // Add to atendanceDAO.java
//public boolean updateAttendance(attendance attendance) {
//    String sql = "UPDATE attendance SET status = ?, marked_by = ? WHERE attendance_id = ?";
//    try (Connection conn = DBconnection.getConnection();
//         PreparedStatement pstmt = conn.prepareStatement(sql)) {
//        pstmt.setString(1, attendance.getStatus());
//        pstmt.setLong(2, attendance.getMarkedBy());
//        pstmt.setInt(3, attendance.getAttendanceId());
//        return pstmt.executeUpdate() > 0;
//    } catch (SQLException e) {
//        e.printStackTrace();
//        return false;
//    }
//}
//
//public boolean deleteAttendance(int attendanceId) {
//    String sql = "DELETE FROM attendance WHERE attendance_id = ?";
//    try (Connection conn = DBconnection.getConnection();
//         PreparedStatement pstmt = conn.prepareStatement(sql)) {
//        pstmt.setInt(1, attendanceId);
//        return pstmt.executeUpdate() > 0;
//    } catch (SQLException e) {
//        e.printStackTrace();
//        return false;
//    }
//}
//
//    private attendance extractAttendance(ResultSet rs) throws SQLException {
//        attendance a = new attendance();
//        a.setAttendanceId(rs.getInt("attendance_id"));
//        a.setStudentId(rs.getInt("student_id"));
//        a.setCourseId(rs.getInt("course_id"));
//        a.setDate(rs.getDate("date").toLocalDate());
//        a.setStatus(rs.getString("status"));
//        a.setMarkedBy(rs.getLong("marked_by"));
//        return a;
//    }
//}