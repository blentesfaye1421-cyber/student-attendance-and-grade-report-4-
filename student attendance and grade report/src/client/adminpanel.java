package client;

import model.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.rmi.RemoteException;
import java.util.List;
import service.*;

public class adminpanel extends JPanel {

    // ── Palette (matches teacherpanel) ──────────────────────────────────────
    private static final Color C_BG      = new Color(15,  23,  42);
    private static final Color C_SIDEBAR = new Color(20,  30,  48);
    private static final Color C_CARD    = new Color(30,  41,  59);
    private static final Color C_BORDER  = new Color(51,  65,  85);
    private static final Color C_TEXT    = new Color(248, 250, 252);
    private static final Color C_MUTED   = new Color(148, 163, 184);
    private static final Color C_ACCENT  = new Color(99,  102, 241);
    private static final Color C_GREEN   = new Color(34,  197, 94);
    private static final Color C_RED     = new Color(239, 68,  68);
    private static final Color C_AMBER   = new Color(245, 158, 11);
    private static final Color C_PURPLE  = new Color(168, 85,  247);
    private static final Color C_CYAN    = new Color(6,   182, 212);

    // ── Services ────────────────────────────────────────────────────────────
    private StudentService studentService;
    private TeacherService teacherService;
    private AttendanceService attendanceService;
    private GradeService gradeService;
    private CourseService courseService;
    private mainGUI parent;
    private user currentUser;

    // ── Table models ────────────────────────────────────────────────────────
    private DefaultTableModel studentTableModel;
    private JTable studentTable;
    private DefaultTableModel teacherTableModel;
    private JTable teacherTable;
    private DefaultTableModel courseTableModel;
    private JTable courseTable;
    private CardLayout cardLayout;
    private JPanel contentPanel;

    // ════════════════════════════════════════════════════════════════════════
    // CONSTRUCTOR
    // ════════════════════════════════════════════════════════════════════════
    public adminpanel(mainGUI parent, StudentService studentService, TeacherService teacherService,
                      AttendanceService attendanceService, GradeService gradeService,
                      CourseService courseService, user user) {
        this.parent = parent;
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.attendanceService = attendanceService;
        this.gradeService = gradeService;
        this.courseService = courseService;
        this.currentUser = user;

        setLayout(new BorderLayout());
        setBackground(C_BG);

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        loadData();
    }

    // ════════════════════════════════════════════════════════════════════════
    // HEADER
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(C_SIDEBAR);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setBackground(C_SIDEBAR);
        JLabel icon = new JLabel("🛡️");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(C_TEXT);
        left.add(icon);
        left.add(title);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setBackground(C_SIDEBAR);
        JLabel userLbl = new JLabel("👤  " + currentUser.getFullName());
        userLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLbl.setForeground(C_MUTED);
        JButton logoutBtn = makeBtn("Logout", C_RED);
        logoutBtn.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                parent.logout();
        });
        right.add(userLbl);
        right.add(logoutBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ════════════════════════════════════════════════════════════════════════
    // MAIN LAYOUT
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(C_BG);
        main.add(createSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(C_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        contentPanel.add(createStudentPanel(), "students");
        contentPanel.add(createTeacherPanel(), "teachers");
        contentPanel.add(createCoursePanel(),  "courses");
        contentPanel.add(createReportPanel(),  "reports");

        main.add(contentPanel, BorderLayout.CENTER);
        return main;
    }

    // ════════════════════════════════════════════════════════════════════════
    // SIDEBAR
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(C_SIDEBAR);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, C_BORDER),
                BorderFactory.createEmptyBorder(24, 12, 24, 12)
        ));
        sidebar.setPreferredSize(new Dimension(210, 0));

        JLabel nav = new JLabel("NAVIGATION");
        nav.setFont(new Font("Segoe UI", Font.BOLD, 10));
        nav.setForeground(C_MUTED);
        nav.setAlignmentX(Component.LEFT_ALIGNMENT);
        nav.setBorder(BorderFactory.createEmptyBorder(0, 8, 12, 0));
        sidebar.add(nav);

        Object[][] items = {
                {"🎓  Students",  "students", C_GREEN},
                {"👨‍🏫  Teachers",  "teachers", C_ACCENT},
                {"📚  Courses",   "courses",  C_PURPLE},
                {"📈  Reports",   "reports",  C_AMBER}
        };

        JButton[] buttons = new JButton[items.length];
        for (int i = 0; i < items.length; i++) {
            final int fi = i;
            JButton btn = new JButton((String) items[i][0]);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            btn.setForeground(C_MUTED);
            btn.setBackground(C_SIDEBAR);
            btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setMaximumSize(new Dimension(190, 42));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            Color accent = (Color) items[i][2];
            buttons[i] = btn;

            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    if (!btn.getForeground().equals(accent)) {
                        btn.setBackground(C_CARD);
                        btn.setForeground(C_TEXT);
                    }
                }
                public void mouseExited(MouseEvent e) {
                    if (!btn.getForeground().equals(accent)) {
                        btn.setBackground(C_SIDEBAR);
                        btn.setForeground(C_MUTED);
                    }
                }
            });

            btn.addActionListener(e -> {
                cardLayout.show(contentPanel, (String) items[fi][1]);
                for (JButton b : buttons) {
                    b.setBackground(C_SIDEBAR);
                    b.setForeground(C_MUTED);
                    b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                }
                btn.setBackground(accent.darker().darker());
                btn.setForeground(accent);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            });

            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        }

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    // ════════════════════════════════════════════════════════════════════════
    // STUDENT PANEL
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(C_BG);
        panel.add(sectionHeader("🎓  Student Management", C_GREEN), BorderLayout.NORTH);

        JButton addBtn    = makeBtn("➕  Add",            C_GREEN);
        JButton updateBtn = makeBtn("✏️  Update",         C_ACCENT);
        JButton deleteBtn = makeBtn("🗑️  Delete",         C_RED);
        JButton enrollBtn = makeBtn("📘  Enroll to Course", C_CYAN);
        JButton refreshBtn = makeBtn("🔄  Refresh",        C_MUTED);

        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        enrollBtn.addActionListener(e -> enrollStudentToCourse());
        refreshBtn.addActionListener(e -> loadStudents());

        panel.add(toolbar(addBtn, updateBtn, deleteBtn, enrollBtn, refreshBtn), BorderLayout.CENTER);

        String[] cols = {"ID", "Enrollment No.", "Full Name", "Department", "Year"};
        studentTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        studentTable = makeTable(studentTableModel);
        panel.add(styledScroll(studentTable), BorderLayout.SOUTH);
        return panel;
    }

    // ════════════════════════════════════════════════════════════════════════
    // TEACHER PANEL
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createTeacherPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(C_BG);
        panel.add(sectionHeader("👨‍🏫  Teacher Management", C_ACCENT), BorderLayout.NORTH);

        JButton addBtn    = makeBtn("➕  Add",    C_GREEN);
        JButton updateBtn = makeBtn("✏️  Update", C_ACCENT);
        JButton deleteBtn = makeBtn("🗑️  Delete", C_RED);
        JButton refreshBtn = makeBtn("🔄  Refresh", C_MUTED);

        addBtn.addActionListener(e -> addTeacher());
        updateBtn.addActionListener(e -> updateTeacher());
        deleteBtn.addActionListener(e -> deleteTeacher());
        refreshBtn.addActionListener(e -> loadTeachers());

        panel.add(toolbar(addBtn, updateBtn, deleteBtn, refreshBtn), BorderLayout.CENTER);

        String[] cols = {"ID", "Code", "Full Name", "Department", "Qualification"};
        teacherTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        teacherTable = makeTable(teacherTableModel);
        panel.add(styledScroll(teacherTable), BorderLayout.SOUTH);
        return panel;
    }

    // ════════════════════════════════════════════════════════════════════════
    // COURSE PANEL
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createCoursePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(C_BG);
        panel.add(sectionHeader("📚  Course Management", C_PURPLE), BorderLayout.NORTH);

        JButton addBtn    = makeBtn("➕  Add",           C_GREEN);
        JButton updateBtn = makeBtn("✏️  Update",        C_ACCENT);
        JButton deleteBtn = makeBtn("🗑️  Delete",        C_RED);
        JButton assignBtn = makeBtn("👤  Assign Teacher", C_PURPLE);
        JButton refreshBtn = makeBtn("🔄  Refresh",      C_MUTED);

        addBtn.addActionListener(e -> addCourse());
        updateBtn.addActionListener(e -> updateCourse());
        deleteBtn.addActionListener(e -> deleteCourse());
        assignBtn.addActionListener(e -> assignTeacher());
        refreshBtn.addActionListener(e -> loadCourses());

        panel.add(toolbar(addBtn, updateBtn, deleteBtn, assignBtn, refreshBtn), BorderLayout.CENTER);

        String[] cols = {"ID", "Code", "Course Name", "Credits", "Department", "Teacher"};
        courseTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        courseTable = makeTable(courseTableModel);
        panel.add(styledScroll(courseTable), BorderLayout.SOUTH);
        return panel;
    }

    // ════════════════════════════════════════════════════════════════════════
    // REPORTS PANEL
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(C_BG);
        panel.add(sectionHeader("📈  System Reports", C_AMBER), BorderLayout.NORTH);

        JTextArea area = new JTextArea("Click 'Generate Report' to see a system overview.");
        area.setEditable(false);
        area.setFont(new Font("JetBrains Mono", Font.PLAIN, 12));
        area.setBackground(C_CARD);
        area.setForeground(C_TEXT);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(C_BORDER));
        scroll.getViewport().setBackground(C_CARD);
        panel.add(scroll, BorderLayout.CENTER);

        JButton genBtn = makeBtn("📊  Generate Report", C_AMBER);
        genBtn.addActionListener(e -> {
            try {
                StringBuilder sb = new StringBuilder();
                String line = "═".repeat(60);
                sb.append(line).append("\n  SYSTEM OVERVIEW REPORT\n").append(line).append("\n\n");
                sb.append("  Generated: ").append(new java.util.Date()).append("\n\n");

                List<student> students = studentService.getAllStudents();
                sb.append("  STUDENTS (").append(students.size()).append(" total):\n");
                sb.append("  " + "─".repeat(40)).append("\n");
                for (student s : students)
                    sb.append(String.format("  %-10s  %s%n", s.getEnrollmentNumber(),
                            s.getFullName() != null ? s.getFullName() : "N/A"));

                List<teacher> teachers = teacherService.getAllTeachers();
                sb.append("\n  TEACHERS (").append(teachers.size()).append(" total):\n");
                sb.append("  " + "─".repeat(40)).append("\n");
                for (teacher t : teachers)
                    sb.append(String.format("  %-10s  %s  (%s)%n",
                            t.getTeacherCode(),
                            t.getFullName() != null ? t.getFullName() : "N/A",
                            t.getDepartment()));

                List<course> courses = courseService.getAllCourses();
                sb.append("\n  COURSES (").append(courses.size()).append(" total):\n");
                sb.append("  " + "─".repeat(40)).append("\n");
                for (course c : courses)
                    sb.append(String.format("  %-8s  %s  (%d cr)%n",
                            c.getCourseCode(), c.getCourseName(), c.getCredits()));

                sb.append("\n").append(line).append("\n");
                area.setText(sb.toString());
                area.setCaretPosition(0);
            } catch (Exception ex) {
                area.setText("Error generating report: " + ex.getMessage());
            }
        });

        panel.add(toolbar(genBtn), BorderLayout.SOUTH);
        return panel;
    }

    // ════════════════════════════════════════════════════════════════════════
    // DATA LOADING
    // ════════════════════════════════════════════════════════════════════════
    private void loadData() { loadStudents(); loadTeachers(); loadCourses(); }

    private void loadStudents() {
        new SwingWorker<List<student>, Void>() {
            protected List<student> doInBackground() throws Exception { return studentService.getAllStudents(); }
            protected void done() {
                try {
                    studentTableModel.setRowCount(0);
                    for (student s : get()) {
                        String name = s.getFullName();
                        if (name == null || name.isBlank()) {
                            try { user u = studentService.getUserById(s.getUserId()); if (u != null) name = u.getFullName(); } catch (Exception ex) {}
                        }
                        studentTableModel.addRow(new Object[]{s.getStudentId(), s.getEnrollmentNumber(), name, s.getDepartment(), s.getYearOfStudy()});
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    private void loadTeachers() {
        new SwingWorker<List<teacher>, Void>() {
            protected List<teacher> doInBackground() throws Exception { return teacherService.getAllTeachers(); }
            protected void done() {
                try {
                    teacherTableModel.setRowCount(0);
                    for (teacher t : get()) {
                        String name = t.getFullName();
                        if (name == null || name.isBlank()) {
                            try { user u = teacherService.getUserById(t.getUserId()); if (u != null) name = u.getFullName(); } catch (Exception ex) {}
                        }
                        teacherTableModel.addRow(new Object[]{t.getTeacherId(), t.getTeacherCode(), name, t.getDepartment(), t.getQualification()});
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    private void loadCourses() {
        if (courseService == null) return;
        new SwingWorker<List<course>, Void>() {
            protected List<course> doInBackground() throws Exception { return courseService.getAllCourses(); }
            protected void done() {
                try {
                    courseTableModel.setRowCount(0);
                    for (course c : get()) {
                        String teacherName = "Unassigned";
                        if (c.getTeacherId() > 0) {
                            try {
                                teacher t = teacherService.getTeacherById(c.getTeacherId());
                                if (t != null) teacherName = t.getFullName() != null ? t.getFullName() : t.getTeacherCode();
                            } catch (Exception ex) {}
                        }
                        courseTableModel.addRow(new Object[]{c.getCourseId(), c.getCourseCode(), c.getCourseName(), c.getCredits(), c.getDepartment(), teacherName});
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    // ════════════════════════════════════════════════════════════════════════
    // CRUD ACTIONS — STUDENT
    // ════════════════════════════════════════════════════════════════════════
    private void addStudent() {
        JDialog dlg = styledDialog("Add New Student", 440, 420);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(C_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints g = formGbc();

        JTextField nameF  = styledField(); JTextField userF  = styledField();
        JPasswordField passF = styledPass(); JTextField enrollF = styledField();
        JTextField deptF  = styledField(); JTextField yearF  = styledField();

        addRow(form, g, 0, "Full Name",    nameF);
        addRow(form, g, 1, "Username",     userF);
        addRow(form, g, 2, "Password",     passF);
        addRow(form, g, 3, "Enrollment No",enrollF);
        addRow(form, g, 4, "Department",   deptF);
        addRow(form, g, 5, "Year",         yearF);

        JButton save = makeBtn("✅  Save", C_GREEN);
        JButton cancel = makeBtn("Cancel", C_MUTED);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRow.setBackground(C_CARD);
        btnRow.add(save); btnRow.add(cancel);
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
        form.add(btnRow, g);

        save.addActionListener(e -> {
            try {
                user u = new user();
                u.setUsername(userF.getText().trim()); u.setPassword(new String(passF.getPassword()));
                u.setRole("Student"); u.setFullName(nameF.getText().trim());
                student s = new student();
                s.setEnrollmentNumber(enrollF.getText().trim()); s.setDepartment(deptF.getText().trim());
                s.setYearOfStudy(Integer.parseInt(yearF.getText().trim()));
                if (studentService.addStudent(s, u)) {
                    JOptionPane.showMessageDialog(dlg, "✅ Student added!"); dlg.dispose(); loadStudents();
                } else { JOptionPane.showMessageDialog(dlg, "Failed to add student."); }
            } catch (Exception ex) { JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage()); }
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.add(form); dlg.setVisible(true);
    }

    private void updateStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }
        int id = (int) studentTableModel.getValueAt(row, 0);
        String dept = JOptionPane.showInputDialog(this, "New department:");
        if (dept != null && !dept.isBlank()) {
            try {
                student s = studentService.getStudentById(id);
                s.setDepartment(dept.trim()); studentService.updateStudent(s);
                loadStudents(); JOptionPane.showMessageDialog(this, "✅ Updated!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        }
    }

    private void deleteStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }
        int id = (int) studentTableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete this student?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { studentService.deleteStudent(id); loadStudents(); JOptionPane.showMessageDialog(this, "✅ Deleted!"); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        }
    }

    private void enrollStudentToCourse() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student from the table first.");
            return;
        }

        int studentId      = (int)    studentTableModel.getValueAt(row, 0);
        String studentName = (String) studentTableModel.getValueAt(row, 2);
        String enrollNo    = (String) studentTableModel.getValueAt(row, 1);

        List<course> courses;
        try {
            courses = courseService.getAllCourses();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load courses: " + ex.getMessage());
            return;
        }
        if (courses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No courses exist yet. Add a course first.");
            return;
        }

        // ── Build dialog ──────────────────────────────────────────────────
        JDialog dlg = styledDialog("Enroll Student into Course", 560, 440);
        dlg.setLayout(new BorderLayout());

        JLabel titleLbl = new JLabel(
                "  Enrolling:  " + studentName + "  (" + enrollNo + ")", JLabel.LEFT);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setForeground(C_CYAN);
        titleLbl.setOpaque(true);
        titleLbl.setBackground(C_CARD);
        titleLbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        dlg.add(titleLbl, BorderLayout.NORTH);

        // Course table
        String[] cCols = {"Code", "Course Name", "Credits", "Department", "Teacher"};
        DefaultTableModel courseModel = new DefaultTableModel(cCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (course c : courses) {
            String tName = "Unassigned";
            if (c.getTeacherId() > 0) {
                try {
                    teacher t = teacherService.getTeacherById(c.getTeacherId());
                    if (t != null) tName = t.getFullName() != null ? t.getFullName() : t.getTeacherCode();
                } catch (Exception ignored) {}
            }
            courseModel.addRow(new Object[]{
                    c.getCourseCode(), c.getCourseName(), c.getCredits(), c.getDepartment(), tName
            });
        }
        JTable pickerTable = makeTable(courseModel);
        pickerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JLabel hint = new JLabel("  Select a course and click Enroll.", JLabel.LEFT);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        hint.setForeground(C_MUTED);
        hint.setBorder(BorderFactory.createEmptyBorder(6, 14, 8, 14));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(C_CARD);
        center.add(styledScroll(pickerTable), BorderLayout.CENTER);
        center.add(hint, BorderLayout.SOUTH);
        center.setBorder(BorderFactory.createEmptyBorder(12, 14, 0, 14));
        dlg.add(center, BorderLayout.CENTER);

        // Buttons
        JButton enrollBtn2 = makeBtn("📘  Enroll", C_CYAN);
        JButton cancelBtn  = makeBtn("Cancel",     C_MUTED);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnRow.setBackground(C_CARD);
        btnRow.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));
        btnRow.add(cancelBtn);
        btnRow.add(enrollBtn2);
        dlg.add(btnRow, BorderLayout.SOUTH);

        enrollBtn2.addActionListener(e -> {
            int sel = pickerTable.getSelectedRow();
            if (sel < 0) {
                JOptionPane.showMessageDialog(dlg, "Please select a course from the list.");
                return;
            }
            course chosen = courses.get(sel);
            try {
                boolean ok = studentService.enrollStudentToCourse(studentId, chosen.getCourseId());
                if (ok) {
                    JOptionPane.showMessageDialog(dlg,
                            "✅  " + studentName + " has been enrolled in\n"
                                    + chosen.getCourseCode() + " — " + chosen.getCourseName());
                    dlg.dispose();
                } else {
                    JOptionPane.showMessageDialog(dlg,
                            "Enrollment failed. The student may already be enrolled in this course.",
                            "Already Enrolled", JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancelBtn.addActionListener(e -> dlg.dispose());
        dlg.setVisible(true);
    }

    // ════════════════════════════════════════════════════════════════════════
    // CRUD ACTIONS — TEACHER
    // ════════════════════════════════════════════════════════════════════════
    private void addTeacher() {
        JDialog dlg = styledDialog("Add New Teacher", 440, 420);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(C_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints g = formGbc();

        JTextField nameF  = styledField(); JTextField userF = styledField();
        JPasswordField passF = styledPass(); JTextField codeF = styledField();
        JTextField deptF  = styledField(); JTextField qualF = styledField();

        addRow(form, g, 0, "Full Name",    nameF);
        addRow(form, g, 1, "Username",     userF);
        addRow(form, g, 2, "Password",     passF);
        addRow(form, g, 3, "Teacher Code", codeF);
        addRow(form, g, 4, "Department",   deptF);
        addRow(form, g, 5, "Qualification",qualF);

        JButton save = makeBtn("✅  Save", C_GREEN);
        JButton cancel = makeBtn("Cancel", C_MUTED);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRow.setBackground(C_CARD);
        btnRow.add(save); btnRow.add(cancel);
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
        form.add(btnRow, g);

        save.addActionListener(e -> {
            try {
                user u = new user();
                u.setUsername(userF.getText().trim()); u.setPassword(new String(passF.getPassword()));
                u.setRole("Teacher"); u.setFullName(nameF.getText().trim());
                teacher t = new teacher();
                t.setTeacherCode(codeF.getText().trim()); t.setDepartment(deptF.getText().trim());
                t.setQualification(qualF.getText().trim());
                if (teacherService.addTeacher(t, u)) {
                    JOptionPane.showMessageDialog(dlg, "✅ Teacher added!"); dlg.dispose(); loadTeachers();
                } else { JOptionPane.showMessageDialog(dlg, "Failed to add teacher."); }
            } catch (Exception ex) { JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage()); }
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.add(form); dlg.setVisible(true);
    }

    private void updateTeacher() {
        int row = teacherTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a teacher first."); return; }
        int id = (int) teacherTableModel.getValueAt(row, 0);
        String dept = JOptionPane.showInputDialog(this, "New department:");
        if (dept != null && !dept.isBlank()) {
            try {
                teacher t = teacherService.getTeacherById(id);
                t.setDepartment(dept.trim()); teacherService.updateTeacher(t);
                loadTeachers(); JOptionPane.showMessageDialog(this, "✅ Updated!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        }
    }

    private void deleteTeacher() {
        int row = teacherTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a teacher first."); return; }
        int id = (int) teacherTableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete this teacher?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { teacherService.deleteTeacher(id); loadTeachers(); JOptionPane.showMessageDialog(this, "✅ Deleted!"); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // CRUD ACTIONS — COURSE
    // ════════════════════════════════════════════════════════════════════════
    private void addCourse() {
        JDialog dlg = styledDialog("Add New Course", 400, 340);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(C_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints g = formGbc();

        JTextField codeF = styledField(); JTextField nameF = styledField();
        JTextField credF = styledField(); JTextField deptF = styledField();

        addRow(form, g, 0, "Course Code", codeF);
        addRow(form, g, 1, "Course Name", nameF);
        addRow(form, g, 2, "Credits",     credF);
        addRow(form, g, 3, "Department",  deptF);

        JButton save = makeBtn("✅  Save", C_GREEN);
        JButton cancel = makeBtn("Cancel", C_MUTED);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRow.setBackground(C_CARD);
        btnRow.add(save); btnRow.add(cancel);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2;
        form.add(btnRow, g);

        save.addActionListener(e -> {
            try {
                course c = new course();
                c.setCourseCode(codeF.getText().trim().toUpperCase());
                c.setCourseName(nameF.getText().trim());
                c.setCredits(Integer.parseInt(credF.getText().trim()));
                c.setDepartment(deptF.getText().trim());
                if (courseService.addCourse(c)) {
                    JOptionPane.showMessageDialog(dlg, "✅ Course added!"); dlg.dispose(); loadCourses();
                } else { JOptionPane.showMessageDialog(dlg, "Failed to add course."); }
            } catch (Exception ex) { JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage()); }
        });
        cancel.addActionListener(e -> dlg.dispose());
        dlg.add(form); dlg.setVisible(true);
    }

    private void updateCourse() {
        int row = courseTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a course first."); return; }
        int id = (int) courseTableModel.getValueAt(row, 0);
        String newName = JOptionPane.showInputDialog(this, "New course name:");
        if (newName != null && !newName.isBlank()) {
            try {
                course c = courseService.getCourseById(id);
                c.setCourseName(newName.trim()); courseService.updateCourse(c);
                loadCourses(); JOptionPane.showMessageDialog(this, "✅ Updated!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        }
    }

    private void deleteCourse() {
        int row = courseTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a course first."); return; }
        int id = (int) courseTableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete this course?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { courseService.deleteCourse(id); loadCourses(); JOptionPane.showMessageDialog(this, "✅ Deleted!"); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        }
    }

    private void assignTeacher() {
        int row = courseTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a course first."); return; }
        int courseId = (int) courseTableModel.getValueAt(row, 0);
        try {
            List<teacher> teachers = teacherService.getAllTeachers();
            if (teachers.isEmpty()) { JOptionPane.showMessageDialog(this, "No teachers available."); return; }

            String[] names = new String[teachers.size()];
            long[] ids = new long[teachers.size()];
            for (int i = 0; i < teachers.size(); i++) {
                teacher t = teachers.get(i);
                names[i] = t.getTeacherCode() + " — " + (t.getFullName() != null ? t.getFullName() : "N/A");
                ids[i] = t.getTeacherId();
            }

            String choice = (String) JOptionPane.showInputDialog(this, "Select teacher to assign:",
                    "Assign Teacher", JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
            if (choice != null) {
                for (int i = 0; i < names.length; i++) {
                    if (names[i].equals(choice)) {
                        courseService.assignTeacherToCourse(ids[i], courseId);
                        JOptionPane.showMessageDialog(this, "✅ Teacher assigned!"); loadCourses(); break;
                    }
                }
            }
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
    }

    // ════════════════════════════════════════════════════════════════════════
    // UI HELPERS
    // ════════════════════════════════════════════════════════════════════════
    private JButton makeBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    private JTable makeTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(C_ACCENT.darker());
        table.setSelectionForeground(Color.WHITE);
        table.setBackground(Color.WHITE);
        table.setForeground(new Color(15, 23, 42));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 12));
        th.setBackground(new Color(30, 41, 59));
        th.setForeground(new Color(148, 163, 184));
        th.setPreferredSize(new Dimension(0, 40));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, C_ACCENT));
        return table;
    }

    private JScrollPane styledScroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(C_BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    private JPanel sectionHeader(String text, Color accent) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setBackground(C_BG);
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lbl.setForeground(accent);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        p.add(lbl);
        return p;
    }

    private JPanel toolbar(JButton... btns) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        p.setBackground(C_BG);
        for (JButton b : btns) p.add(b);
        return p;
    }

    // Dialog helpers
    private JDialog styledDialog(String title, int w, int h) {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), title, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(w, h);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(C_CARD);
        return dlg;
    }

    private GridBagConstraints formGbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        return g;
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridwidth = 1;
        g.gridx = 0; g.gridy = row;
        JLabel lbl = new JLabel(label + ":");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(C_MUTED);
        p.add(lbl, g);
        g.gridx = 1;
        p.add(field, g);
    }

    private JTextField styledField() {
        JTextField f = new JTextField(16);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(C_SIDEBAR);
        f.setForeground(C_TEXT);
        f.setCaretColor(C_TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private JPasswordField styledPass() {
        JPasswordField f = new JPasswordField(16);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(C_SIDEBAR);
        f.setForeground(C_TEXT);
        f.setCaretColor(C_TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return f;
    }
}

