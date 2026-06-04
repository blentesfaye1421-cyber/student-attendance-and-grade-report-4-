package client;

import model.user;
import service.*;
import javax.swing.*;
import java.awt.*;
public class mainGUI extends JFrame {
    
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    private AuthService authService;
    private StudentService studentService;
    private TeacherService teacherService;
    private AttendanceService attendanceService;
    private GradeService gradeService;
    private CourseService courseService;
    
    private user currentUser;
    
    private loginpanel loginPanel;
    private adminpanel adminPanel;
    private teacherpanel teacherPanel;
    private studentpanel studentPanel;
    
    public mainGUI() {
        setTitle("Student Attendance and Grade Result System");
        setSize(1300, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        loginPanel = new loginpanel(this);
        mainPanel.add(loginPanel, "LOGIN");
        
        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
        setVisible(true);
    }
    
    public void setServices(AuthService auth, StudentService student, TeacherService teacher, 
                           AttendanceService attendance, GradeService grade, CourseService course) {
        this.authService = auth;
        this.studentService = student;
        this.teacherService = teacher;
        this.attendanceService = attendance;
        this.gradeService = grade;
        this.courseService = course;
        
        System.out.println("All services received:");
        System.out.println("  AuthService: " + (auth != null));
        System.out.println("  StudentService: " + (student != null));
        System.out.println("  TeacherService: " + (teacher != null));
        System.out.println("  AttendanceService: " + (attendance != null));
        System.out.println("  GradeService: " + (grade != null));
        System.out.println("  CourseService: " + (course != null));
    }
    
    public void setCurrentUser(user user) {
        this.currentUser = user;
    }
    
    public void showDashboard(String role, user user) {
        if (role.equalsIgnoreCase("Admin")) {
            if (adminPanel != null) mainPanel.remove(adminPanel);
            adminPanel = new adminpanel(this, studentService, teacherService, attendanceService, 
                                        gradeService, courseService, user);
            mainPanel.add(adminPanel, "ADMIN");
            cardLayout.show(mainPanel, "ADMIN");
        } else if (role.equalsIgnoreCase("Teacher")) {
            if (teacherPanel != null) mainPanel.remove(teacherPanel);
            teacherPanel = new teacherpanel(this, teacherService, studentService, attendanceService, 
                                            gradeService, user);
            mainPanel.add(teacherPanel, "TEACHER");
            cardLayout.show(mainPanel, "TEACHER");
        } else if (role.equalsIgnoreCase("Student")) {
            if (studentPanel != null) mainPanel.remove(studentPanel);
            studentPanel = new studentpanel(this, studentService, attendanceService, gradeService, user);
            mainPanel.add(studentPanel, "STUDENT");
            cardLayout.show(mainPanel, "STUDENT");
        }
    }
    
    public void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", 
                "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            currentUser = null;
            cardLayout.show(mainPanel, "LOGIN");
        }
    }
    
    // Getters
    public StudentService getStudentService() { return studentService; }
    public TeacherService getTeacherService() { return teacherService; }
    public CourseService getCourseService() { return courseService; }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new mainGUI().setVisible(true);
        });
    }
}