package server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import service.impl.*;

public class servermain {
    
    public static void main(String[] args) {
        try {
            System.setProperty("java.rmi.server.hostname", "127.0.0.1");
            
            Registry registry = LocateRegistry.createRegistry(1099);
            System.out.println("✅ RMI Registry started on port 1099");
            
            AuthServiceImpl authService = new AuthServiceImpl();
            StudentServiceImpl studentService = new StudentServiceImpl();
            TeacherServiceImpl teacherService = new TeacherServiceImpl();
            AttendanceServiceImpl attendanceService = new AttendanceServiceImpl();
            GradeServiceImpl gradeService = new GradeServiceImpl();
            CourseServiceImpl courseService = new CourseServiceImpl();
            
            registry.rebind("AuthService", authService);
            registry.rebind("StudentService", studentService);
            registry.rebind("TeacherService", teacherService);
            registry.rebind("AttendanceService", attendanceService);
            registry.rebind("GradeService", gradeService);
            registry.rebind("CourseService", courseService);
            
            System.out.println("=".repeat(50));
            System.out.println("✅ All Services are running on 127.0.0.1:1099:");
            System.out.println("   📡 AuthService");
            System.out.println("   📡 StudentService");
            System.out.println("   📡 TeacherService");
            System.out.println("   📡 AttendanceService");
            System.out.println("   📡 GradeService");
            System.out.println("   📡 CourseService");
            System.out.println("=".repeat(50));
            System.out.println("Server ready for client connections!");
            
        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}