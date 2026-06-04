package service.impl;

import model.attendance;
import model.course;
import model.student;
import dao.atendanceDAO;
import dao.courseDAO;
import dao.studentDAO;
import service.AttendanceService;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.*;

public class AttendanceServiceImpl extends UnicastRemoteObject implements AttendanceService {
    
    private atendanceDAO attendanceDAO;
    private courseDAO courseDAO;
    private studentDAO studentDAO;
    
    public AttendanceServiceImpl() throws RemoteException {
        super();
        attendanceDAO = new atendanceDAO();
        courseDAO = new courseDAO();
        studentDAO = new studentDAO();
    }
    
    @Override
    public boolean markAttendance(attendance attendance) throws RemoteException {
        return attendanceDAO.markAttendance(attendance);
    }
    


    @Override
    public boolean markMultipleAttendance(List<attendance> attendanceList) throws RemoteException {
        if (attendanceList == null || attendanceList.isEmpty()) return false;

        System.out.println("📌 Saving " + attendanceList.size() + " attendance records");

        try {
            int courseId = attendanceList.get(0).getCourseId();
            LocalDate date = attendanceList.get(0).getDate();

            // Prevent duplicates
            attendanceDAO.deleteAttendanceByCourseAndDate(courseId, date);

            for (attendance a : attendanceList) {
                if (!attendanceDAO.markAttendance(a)) {
                    System.err.println("❌ Failed for student: " + a.getStudentId());
                    return false;
                }
            }
            System.out.println("✅ Attendance saved successfully for " + attendanceList.size() + " students");
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public List<attendance> getAttendanceByStudent(int studentId) throws RemoteException {
        return attendanceDAO.getAttendanceByStudent(studentId);
    }
    
    @Override
    public List<attendance> getAttendanceByCourse(int courseId) throws RemoteException {
        return attendanceDAO.getAttendanceByCourseAndDate(courseId, LocalDate.now());
    }
    
    @Override
    public List<attendance> getAttendanceByCourseAndDate(int courseId, LocalDate date) throws RemoteException {
        return attendanceDAO.getAttendanceByCourseAndDate(courseId, date);
    }
    
    @Override
    public double getAttendancePercentage(int studentId, int courseId) throws RemoteException {
        return attendanceDAO.getAttendancePercentage(studentId, courseId);
    }
    
    @Override
    public Map<String, Double> getAttendanceSummary(int studentId) throws RemoteException {
        return attendanceDAO.getAttendanceSummary(studentId);
    }
    
    @Override
    public List<student> getStudentsWithLowAttendance(int courseId, double threshold) throws RemoteException {
        List<student> students = studentDAO.getStudentsByCourse(courseId);
        List<student> lowAttendanceStudents = new ArrayList<>();
        for (student s : students) {
            double percentage = attendanceDAO.getAttendancePercentage(s.getStudentId(), courseId);
            if (percentage < threshold) {
                lowAttendanceStudents.add(s);
            }
        }
        return lowAttendanceStudents;
    }
    
    @Override
    public Map<String, Double> getCourseAttendanceStatistics(int courseId) throws RemoteException {
        Map<String, Double> stats = new HashMap<>();
        List<student> students = studentDAO.getStudentsByCourse(courseId);
        double totalPercentage = 0;
        int count = 0;
        double highest = 0;
        double lowest = 100;
        
        for (student s : students) {
            double percentage = attendanceDAO.getAttendancePercentage(s.getStudentId(), courseId);
            totalPercentage += percentage;
            count++;
            highest = Math.max(highest, percentage);
            lowest = Math.min(lowest, percentage);
        }
        
        stats.put("average", count > 0 ? totalPercentage / count : 0);
        stats.put("highest", highest);
        stats.put("lowest", lowest);
        return stats;
    }
    
    @Override
    public boolean updateAttendance(attendance attendance) throws RemoteException {
        return attendanceDAO.updateAttendance(attendance);
    }
    
    @Override
    public boolean deleteAttendance(int attendanceId) throws RemoteException {
        return attendanceDAO.deleteAttendance(attendanceId);
    }
    
    @Override
    public List<attendance> getAttendanceByStudentAndCourse(int studentId, int courseId) throws RemoteException {
        List<attendance> allAttendance = attendanceDAO.getAttendanceByStudent(studentId);
        List<attendance> filtered = new ArrayList<>();
        for (attendance a : allAttendance) {
            if (a.getCourseId() == courseId) {
                filtered.add(a);
            }
        }
        return filtered;
    }
    
    @Override
    public String getAttendanceStatus(int studentId, int courseId) throws RemoteException {
        double percentage = attendanceDAO.getAttendancePercentage(studentId, courseId);
        if (percentage >= 75) {
            return "Good";
        } else if (percentage >= 50) {
            return "Warning";
        } else {
            return "Critical";
        }
    }


    @Override
    public double calculateAttendancePoints(int studentId, int courseId, double weight) throws RemoteException {
        double percentage = attendanceDAO.getAttendancePercentage(studentId, courseId);
        return (percentage / 100.0) * weight;
    }
}