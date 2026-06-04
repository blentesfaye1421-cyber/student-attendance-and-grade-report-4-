package client;

import model.*;
import service.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;

public class studentpanel extends JPanel {

    // ── Palette (matches the rest of the app) ───────────────────────────────
    private static final Color C_BG      = new Color(15,  23,  42);   // slate-900
    private static final Color C_SIDEBAR = new Color(20,  30,  48);   // slate-800
    private static final Color C_CARD    = new Color(30,  41,  59);   // slate-700
    private static final Color C_BORDER  = new Color(51,  65,  85);   // slate-600
    private static final Color C_TEXT    = new Color(248, 250, 252);  // slate-50
    private static final Color C_MUTED   = new Color(148, 163, 184);  // slate-400
    private static final Color C_ACCENT  = new Color(99,  102, 241);  // indigo-500
    private static final Color C_GREEN   = new Color(34,  197, 94);   // green-500
    private static final Color C_AMBER   = new Color(245, 158, 11);   // amber-500
    private static final Color C_RED     = new Color(239, 68,  68);   // red-500
    private static final Color C_PURPLE  = new Color(168, 85,  247);  // violet-500
    private static final Color C_CYAN    = new Color(6,   182, 212);  // cyan-500

    // ── Services & State ────────────────────────────────────────────────────
    private StudentService studentService;
    private AttendanceService attendanceService;
    private GradeService gradeService;
    private mainGUI parent;
    private user currentUser;
    private student currentStudent;

    // ── UI Components ───────────────────────────────────────────────────────
    private JLabel statusLabel;
    private JLabel gpaChip;
    private JLabel attendanceChip;

    private JTable coursesTable;
    private DefaultTableModel coursesModel;
    private JTable attendanceTable;
    private DefaultTableModel attendanceModel;
    private JTable gradesTable;
    private DefaultTableModel gradesModel;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton activeNavBtn;

    // summary labels stored as instance fields so workers can update them
    private JLabel attendanceSummaryLabel;
    private JLabel gpaValueLabel;

    // ════════════════════════════════════════════════════════════════════════
    // CONSTRUCTOR
    // ════════════════════════════════════════════════════════════════════════
    public studentpanel(mainGUI parent, StudentService studentService,
                        AttendanceService attendanceService, GradeService gradeService,
                        user user) {
        this.parent = parent;
        this.studentService = studentService;
        this.attendanceService = attendanceService;
        this.gradeService = gradeService;
        this.currentUser = user;

        setLayout(new BorderLayout());
        setBackground(C_BG);

        loadCurrentStudent();
        add(createHeader(),      BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createStatusBar(),   BorderLayout.SOUTH);

        SwingUtilities.invokeLater(() -> {
            if (currentStudent != null) {
                loadCoursesData();
                loadAttendanceData();
                loadGradesData();
            }
        });
    }

    // ════════════════════════════════════════════════════════════════════════
    // STUDENT LOOKUP
    // ════════════════════════════════════════════════════════════════════════
    private void loadCurrentStudent() {
        try {
            currentStudent = studentService.getStudentByUserId(currentUser.getUserId());
            if (currentStudent == null) {
                for (student s : studentService.getAllStudents()) {
                    if (s.getUserId() == currentUser.getUserId()) {
                        currentStudent = s; break;
                    }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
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

        // Left: icon + title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setBackground(C_SIDEBAR);
        JLabel icon = new JLabel("🎓");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel title = new JLabel("Student Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(C_TEXT);
        left.add(icon);
        left.add(title);

        // Right: GPA chip + attendance chip + user + logout
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(C_SIDEBAR);

        gpaChip = makeChip("GPA: —", C_GREEN);
        attendanceChip = makeChip("Attendance: —", C_CYAN);

        JLabel userLbl = new JLabel("👤  " + currentUser.getFullName());
        userLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLbl.setForeground(C_MUTED);

        JButton logoutBtn = makeBtn("Logout", C_RED);
        logoutBtn.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                    "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                parent.logout();
        });

        right.add(gpaChip);
        right.add(attendanceChip);
        right.add(Box.createHorizontalStrut(8));
        right.add(userLbl);
        right.add(logoutBtn);

        header.add(left,  BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    /** Creates a small pill-shaped label used as a stat chip in the header. */
    private JLabel makeChip(String text, Color fg) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(fg);
        lbl.setOpaque(true);
        lbl.setBackground(fg.darker().darker());
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fg.darker(), 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        return lbl;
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

        contentPanel.add(createCoursesPanel(),    "courses");
        contentPanel.add(createAttendancePanel(), "attendance");
        contentPanel.add(createGradesPanel(),     "grades");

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

        JLabel navLbl = new JLabel("NAVIGATION");
        navLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        navLbl.setForeground(C_MUTED);
        navLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        navLbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 12, 0));
        sidebar.add(navLbl);

        Object[][] items = {
                {"📚  My Courses",        "courses",    C_CYAN},
                {"📅  Attendance Record", "attendance", C_GREEN},
                {"📊  My Grades",         "grades",     C_PURPLE}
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
                    if (activeNavBtn != btn) { btn.setBackground(C_CARD); btn.setForeground(C_TEXT); }
                }
                public void mouseExited(MouseEvent e) {
                    if (activeNavBtn != btn) { btn.setBackground(C_SIDEBAR); btn.setForeground(C_MUTED); }
                }
            });

            btn.addActionListener(e -> {
                cardLayout.show(contentPanel, (String) items[fi][1]);
                // Reset all buttons
                for (JButton b : buttons) {
                    b.setBackground(C_SIDEBAR);
                    b.setForeground(C_MUTED);
                    b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                }
                // Highlight active
                btn.setBackground(accent.darker().darker());
                btn.setForeground(accent);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
                activeNavBtn = btn;
                // Reload data for that panel
                switch ((String) items[fi][1]) {
                    case "courses"    -> loadCoursesData();
                    case "attendance" -> loadAttendanceData();
                    case "grades"     -> loadGradesData();
                }
            });

            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        }

        // Activate first button by default
        buttons[0].setBackground(C_CYAN.darker().darker());
        buttons[0].setForeground(C_CYAN);
        buttons[0].setFont(new Font("Segoe UI", Font.BOLD, 13));
        activeNavBtn = buttons[0];

        sidebar.add(Box.createVerticalGlue());

        // Student info chip at bottom
        if (currentStudent != null) {
            JLabel chip = new JLabel("<html><center>Dept: " + currentStudent.getDepartment()
                    + "<br>Year " + currentStudent.getYearOfStudy() + "</center></html>", JLabel.CENTER);
            chip.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            chip.setForeground(C_MUTED);
            chip.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(chip);
        }

        return sidebar;
    }

    // ════════════════════════════════════════════════════════════════════════
    // PANEL 1 — MY COURSES
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(C_BG);

        panel.add(sectionHeader("📚  My Enrolled Courses", C_CYAN), BorderLayout.NORTH);

        JButton refreshBtn = makeBtn("🔄  Refresh", C_ACCENT);
        refreshBtn.addActionListener(e -> loadCoursesData());
        JPanel toolbar = toolbar(refreshBtn);
        panel.add(toolbar, BorderLayout.CENTER);

        String[] cols = {"Course Code", "Course Name", "Credits", "Department"};
        coursesModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        coursesTable = makeTable(coursesModel);
        panel.add(styledScroll(coursesTable), BorderLayout.SOUTH);

        return panel;
    }

    private void loadCoursesData() {
        if (currentStudent == null) return;
        statusLabel.setText("⬤  Loading courses…");
        new SwingWorker<List<Object[]>, Void>() {
            protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> rows = new ArrayList<>();
                for (course c : studentService.getStudentCourses(currentStudent.getStudentId()))
                    rows.add(new Object[]{c.getCourseCode(), c.getCourseName(), c.getCredits(), c.getDepartment()});
                return rows;
            }
            protected void done() {
                try {
                    coursesModel.setRowCount(0);
                    for (Object[] row : get()) coursesModel.addRow(row);
                    statusLabel.setText("⬤  " + coursesModel.getRowCount() + " courses loaded");
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    // ════════════════════════════════════════════════════════════════════════
    // PANEL 2 — ATTENDANCE RECORD
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createAttendancePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(C_BG);

        // Header row: title + summary pill
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setBackground(C_BG);
        headerRow.add(sectionHeader("📅  My Attendance Record", C_GREEN), BorderLayout.WEST);

        attendanceSummaryLabel = new JLabel("Loading…");
        attendanceSummaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        attendanceSummaryLabel.setForeground(C_MUTED);
        attendanceSummaryLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        headerRow.add(attendanceSummaryLabel, BorderLayout.EAST);

        panel.add(headerRow, BorderLayout.NORTH);

        // Toolbar
        JButton refreshBtn = makeBtn("🔄  Refresh", C_ACCENT);
        refreshBtn.addActionListener(e -> loadAttendanceData());
        panel.add(toolbar(refreshBtn), BorderLayout.CENTER);

        // Table: Date | Course | Status
        String[] cols = {"Date", "Course", "Status"};
        attendanceModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        attendanceTable = makeTable(attendanceModel);

        // Column widths
        attendanceTable.getColumnModel().getColumn(0).setPreferredWidth(110);
        attendanceTable.getColumnModel().getColumn(1).setPreferredWidth(280);
        attendanceTable.getColumnModel().getColumn(2).setPreferredWidth(110);

        // Color-coded status renderer
        attendanceTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                                                           boolean sel, boolean foc, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                lbl.setHorizontalAlignment(JLabel.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setOpaque(true);
                String s = v == null ? "" : v.toString();
                switch (s.toLowerCase()) {
                    case "present" -> { lbl.setForeground(C_GREEN);  lbl.setText("✓  Present"); }
                    case "absent"  -> { lbl.setForeground(C_RED);    lbl.setText("✗  Absent");  }
                    case "late"    -> { lbl.setForeground(C_AMBER);  lbl.setText("⏰  Late");    }
                    default        -> { lbl.setForeground(C_MUTED);  lbl.setText(s); }
                }
                lbl.setBackground(sel ? C_ACCENT.darker() : Color.WHITE);
                return lbl;
            }
        });

        panel.add(styledScroll(attendanceTable), BorderLayout.SOUTH);
        return panel;
    }

    private void loadAttendanceData() {
        if (currentStudent == null) { statusLabel.setText("⬤  Student not loaded"); return; }
        statusLabel.setText("⬤  Loading attendance…");
        attendanceSummaryLabel.setText("Loading…");

        new SwingWorker<List<Object[]>, Void>() {
            int totalDays = 0, totalPresent = 0, totalAbsent = 0, totalLate = 0;

            protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> rows = new ArrayList<>();
                List<attendance> records =
                        attendanceService.getAttendanceByStudent(currentStudent.getStudentId());
                // Sort newest first
                records.sort((a, b) -> b.getDate().compareTo(a.getDate()));

                for (attendance a : records) {
                    String status = a.getStatus() == null ? "Unknown" :
                            Character.toUpperCase(a.getStatus().charAt(0)) + a.getStatus().substring(1).toLowerCase();

                    // Resolve course name
                    String courseName = a.getCourseName();
                    if (courseName == null || courseName.isBlank()) {
                        try {
                            course c = studentService.getCourseById(a.getCourseId());
                            courseName = (c != null) ? c.getCourseName() : "Course #" + a.getCourseId();
                        } catch (Exception ex) { courseName = "Course #" + a.getCourseId(); }
                    }

                    String dateStr = a.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    rows.add(new Object[]{dateStr, courseName, status});

                    totalDays++;
                    switch (status.toLowerCase()) {
                        case "present" -> totalPresent++;
                        case "absent"  -> totalAbsent++;
                        case "late"    -> totalLate++;
                    }
                }
                return rows;
            }

            protected void done() {
                try {
                    attendanceModel.setRowCount(0);
                    for (Object[] row : get()) attendanceModel.addRow(row);

                    // Update summary chip
                    double pct = totalDays > 0 ? (totalPresent * 100.0 / totalDays) : 0;
                    attendanceSummaryLabel.setText(String.format(
                            "Overall: %.1f%%  |  ✓ %d Present  ✗ %d Absent  ⏰ %d Late",
                            pct, totalPresent, totalAbsent, totalLate));
                    attendanceSummaryLabel.setForeground(pct >= 75 ? C_GREEN : pct >= 50 ? C_AMBER : C_RED);

                    // Update header chip
                    attendanceChip.setText(String.format("Attendance: %.1f%%", pct));
                    attendanceChip.setForeground(pct >= 75 ? C_GREEN : pct >= 50 ? C_AMBER : C_RED);

                    statusLabel.setText("⬤  " + totalDays + " attendance records loaded");
                } catch (Exception e) { e.printStackTrace(); statusLabel.setText("⬤  Error loading attendance"); }
            }
        }.execute();
    }

    // ════════════════════════════════════════════════════════════════════════
    // PANEL 3 — MY GRADES
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createGradesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(C_BG);

        // Header row: title + GPA pill
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setBackground(C_BG);
        headerRow.add(sectionHeader("📊  My Grades", C_PURPLE), BorderLayout.WEST);

        gpaValueLabel = new JLabel("GPA: —");
        gpaValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gpaValueLabel.setForeground(C_GREEN);
        gpaValueLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        headerRow.add(gpaValueLabel, BorderLayout.EAST);

        panel.add(headerRow, BorderLayout.NORTH);

        // Toolbar
        JButton refreshBtn = makeBtn("🔄  Refresh", C_ACCENT);
        refreshBtn.addActionListener(e -> loadGradesData());
        panel.add(toolbar(refreshBtn), BorderLayout.CENTER);

        // Table: Course Code | Course Name | Credits | Score (%) | Grade
        String[] cols = {"Course Code", "Course Name", "Credits", "Score (%)", "Grade"};
        gradesModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        gradesTable = makeTable(gradesModel);

        // Grade letter color renderer
        gradesTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                                                           boolean sel, boolean foc, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                lbl.setHorizontalAlignment(JLabel.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setOpaque(true);
                String g = v == null ? "" : v.toString();
                if      (g.startsWith("A")) lbl.setForeground(C_GREEN);
                else if (g.startsWith("B")) lbl.setForeground(C_CYAN);
                else if (g.startsWith("C")) lbl.setForeground(C_AMBER);
                else if (g.startsWith("D")) lbl.setForeground(new Color(251, 146, 60));
                else                        lbl.setForeground(C_RED);
                lbl.setBackground(sel ? C_ACCENT.darker() : Color.WHITE);
                return lbl;
            }
        });

        panel.add(styledScroll(gradesTable), BorderLayout.SOUTH);
        return panel;
    }

    private void loadGradesData() {
        if (currentStudent == null) return;
        statusLabel.setText("⬤  Loading grades…");

        new SwingWorker<List<Object[]>, Void>() {
            double gpa = 0;

            protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> rows = new ArrayList<>();
                List<course> courses = studentService.getStudentCourses(currentStudent.getStudentId());
                double totalPoints = 0, totalCredits = 0;

                for (course c : courses) {
                    List<grade> grades = gradeService.getGradesByStudentAndCourse(
                            currentStudent.getStudentId(), c.getCourseId());
                    double score = 0;
                    for (grade g : grades)
                        score += (g.getScore() / g.getMaxScore()) * g.getWeight();

                    String letter = getLetterGrade(score);
                    rows.add(new Object[]{c.getCourseCode(), c.getCourseName(), c.getCredits(),
                            String.format("%.1f", score), letter});

                    totalPoints  += getGradePoint(score) * c.getCredits();
                    totalCredits += c.getCredits();
                }
                gpa = totalCredits > 0 ? totalPoints / totalCredits : 0;
                return rows;
            }

            protected void done() {
                try {
                    gradesModel.setRowCount(0);
                    for (Object[] row : get()) gradesModel.addRow(row);

                    // Update GPA label
                    gpaValueLabel.setText(String.format("GPA: %.2f", gpa));
                    gpaValueLabel.setForeground(gpa >= 3.5 ? C_GREEN : gpa >= 2.0 ? C_CYAN : C_RED);

                    // Update header chip
                    gpaChip.setText(String.format("GPA: %.2f", gpa));
                    gpaChip.setForeground(gpa >= 3.5 ? C_GREEN : gpa >= 2.0 ? C_CYAN : C_RED);

                    statusLabel.setText("⬤  " + gradesModel.getRowCount() + " courses loaded");
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    // ════════════════════════════════════════════════════════════════════════
    // GRADE HELPERS
    // ════════════════════════════════════════════════════════════════════════
    private String getLetterGrade(double s) {
        if (s >= 90) return "A+"; if (s >= 85) return "A";  if (s >= 80) return "A-";
        if (s >= 75) return "B+"; if (s >= 70) return "B";  if (s >= 65) return "B-";
        if (s >= 60) return "C+"; if (s >= 55) return "C";  if (s >= 50) return "C-";
        if (s >= 45) return "D+"; if (s >= 40) return "D";  return "F";
    }

    private double getGradePoint(double s) {
        if (s >= 90) return 4.0; if (s >= 85) return 4.0; if (s >= 80) return 3.7;
        if (s >= 75) return 3.3; if (s >= 70) return 3.0; if (s >= 65) return 2.7;
        if (s >= 60) return 2.3; if (s >= 55) return 2.0; if (s >= 50) return 1.7;
        if (s >= 45) return 1.3; if (s >= 40) return 1.0; return 0.0;
    }

    // ════════════════════════════════════════════════════════════════════════
    // STATUS BAR
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        bar.setBackground(C_SIDEBAR);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));
        statusLabel = new JLabel("⬤  Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(C_GREEN);
        bar.add(statusLabel);
        return bar;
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
        table.setFillsViewportHeight(true);

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 12));
        th.setBackground(new Color(30, 41, 59));
        th.setForeground(new Color(148, 163, 184));
        th.setPreferredSize(new Dimension(0, 40));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, C_ACCENT));
        th.setReorderingAllowed(false);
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
}
//package client;
//
//import model.*;
//import service.*;
//import javax.swing.*;
//import javax.swing.table.*;
//import java.awt.*;
//import java.awt.event.*;
//import java.time.format.DateTimeFormatter;
//import java.util.List;
//import java.util.ArrayList;
//
//public class studentpanel extends JPanel {
//
//    // ── Palette (matches the rest of the app) ───────────────────────────────
//    private static final Color C_BG      = new Color(15,  23,  42);   // slate-900
//    private static final Color C_SIDEBAR = new Color(20,  30,  48);   // slate-800
//    private static final Color C_CARD    = new Color(30,  41,  59);   // slate-700
//    private static final Color C_BORDER  = new Color(51,  65,  85);   // slate-600
//    private static final Color C_TEXT    = new Color(248, 250, 252);  // slate-50
//    private static final Color C_MUTED   = new Color(148, 163, 184);  // slate-400
//    private static final Color C_ACCENT  = new Color(99,  102, 241);  // indigo-500
//    private static final Color C_GREEN   = new Color(34,  197, 94);   // green-500
//    private static final Color C_AMBER   = new Color(245, 158, 11);   // amber-500
//    private static final Color C_RED     = new Color(239, 68,  68);   // red-500
//    private static final Color C_PURPLE  = new Color(168, 85,  247);  // violet-500
//    private static final Color C_CYAN    = new Color(6,   182, 212);  // cyan-500
//
//    // ── Services & State ────────────────────────────────────────────────────
//    private StudentService studentService;
//    private AttendanceService attendanceService;
//    private GradeService gradeService;
//    private mainGUI parent;
//    private user currentUser;
//    private student currentStudent;
//
//    // ── UI Components ───────────────────────────────────────────────────────
//    private JLabel statusLabel;
//    private JLabel gpaChip;
//    private JLabel attendanceChip;
//
//    private JTable coursesTable;
//    private DefaultTableModel coursesModel;
//    private JTable attendanceTable;
//    private DefaultTableModel attendanceModel;
//    private JTable gradesTable;
//    private DefaultTableModel gradesModel;
//
//    private CardLayout cardLayout;
//    private JPanel contentPanel;
//    private JButton activeNavBtn;
//
//    // summary labels stored as instance fields so workers can update them
//    private JLabel attendanceSummaryLabel;
//    private JLabel gpaValueLabel;
//
//    // ════════════════════════════════════════════════════════════════════════
//    // CONSTRUCTOR
//    // ════════════════════════════════════════════════════════════════════════
//    public studentpanel(mainGUI parent, StudentService studentService,
//                        AttendanceService attendanceService, GradeService gradeService,
//                        user user) {
//        this.parent = parent;
//        this.studentService = studentService;
//        this.attendanceService = attendanceService;
//        this.gradeService = gradeService;
//        this.currentUser = user;
//
//        setLayout(new BorderLayout());
//        setBackground(C_BG);
//
//        loadCurrentStudent();
//        add(createHeader(),      BorderLayout.NORTH);
//        add(createMainContent(), BorderLayout.CENTER);
//        add(createStatusBar(),   BorderLayout.SOUTH);
//
//        SwingUtilities.invokeLater(() -> {
//            if (currentStudent != null) {
//                loadCoursesData();
//                loadAttendanceData();
//                loadGradesData();
//            }
//        });
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // STUDENT LOOKUP
//    // ════════════════════════════════════════════════════════════════════════
//    private void loadCurrentStudent() {
//        try {
//            currentStudent = studentService.getStudentByUserId(currentUser.getUserId());
//            if (currentStudent == null) {
//                for (student s : studentService.getAllStudents()) {
//                    if (s.getUserId() == currentUser.getUserId()) {
//                        currentStudent = s; break;
//                    }
//                }
//            }
//        } catch (Exception e) { e.printStackTrace(); }
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // HEADER
//    // ════════════════════════════════════════════════════════════════════════
//    private JPanel createHeader() {
//        JPanel header = new JPanel(new BorderLayout());
//        header.setBackground(C_SIDEBAR);
//        header.setBorder(BorderFactory.createCompoundBorder(
//                BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER),
//                BorderFactory.createEmptyBorder(14, 24, 14, 24)
//        ));
//
//        // Left: icon + title
//        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
//        left.setBackground(C_SIDEBAR);
//        JLabel icon = new JLabel("🎓");
//        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
//        JLabel title = new JLabel("Student Portal");
//        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
//        title.setForeground(C_TEXT);
//        left.add(icon);
//        left.add(title);
//
//        // Right: GPA chip + attendance chip + user + logout
//        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
//        right.setBackground(C_SIDEBAR);
//
//        gpaChip = makeChip("GPA: —", C_GREEN);
//        attendanceChip = makeChip("Attendance: —", C_CYAN);
//
//        JLabel userLbl = new JLabel("👤  " + currentUser.getFullName());
//        userLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
//        userLbl.setForeground(C_MUTED);
//
//        JButton logoutBtn = makeBtn("Logout", C_RED);
//        logoutBtn.addActionListener(e -> {
//            if (JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
//                    "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
//                parent.logout();
//        });
//
//        right.add(gpaChip);
//        right.add(attendanceChip);
//        right.add(Box.createHorizontalStrut(8));
//        right.add(userLbl);
//        right.add(logoutBtn);
//
//        header.add(left,  BorderLayout.WEST);
//        header.add(right, BorderLayout.EAST);
//        return header;
//    }
//
//    /** Creates a small pill-shaped label used as a stat chip in the header. */
//    private JLabel makeChip(String text, Color fg) {
//        JLabel lbl = new JLabel(text);
//        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
//        lbl.setForeground(fg);
//        lbl.setOpaque(true);
//        lbl.setBackground(fg.darker().darker());
//        lbl.setBorder(BorderFactory.createCompoundBorder(
//                BorderFactory.createLineBorder(fg.darker(), 1),
//                BorderFactory.createEmptyBorder(4, 10, 4, 10)
//        ));
//        return lbl;
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // MAIN LAYOUT
//    // ════════════════════════════════════════════════════════════════════════
//    private JPanel createMainContent() {
//        JPanel main = new JPanel(new BorderLayout(0, 0));
//        main.setBackground(C_BG);
//        main.add(createSidebar(), BorderLayout.WEST);
//
//        cardLayout = new CardLayout();
//        contentPanel = new JPanel(cardLayout);
//        contentPanel.setBackground(C_BG);
//        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
//
//        contentPanel.add(createCoursesPanel(),    "courses");
//        contentPanel.add(createAttendancePanel(), "attendance");
//        contentPanel.add(createGradesPanel(),     "grades");
//
//        main.add(contentPanel, BorderLayout.CENTER);
//        return main;
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // SIDEBAR
//    // ════════════════════════════════════════════════════════════════════════
//    private JPanel createSidebar() {
//        JPanel sidebar = new JPanel();
//        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
//        sidebar.setBackground(C_SIDEBAR);
//        sidebar.setBorder(BorderFactory.createCompoundBorder(
//                BorderFactory.createMatteBorder(0, 0, 0, 1, C_BORDER),
//                BorderFactory.createEmptyBorder(24, 12, 24, 12)
//        ));
//        sidebar.setPreferredSize(new Dimension(210, 0));
//
//        JLabel navLbl = new JLabel("NAVIGATION");
//        navLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
//        navLbl.setForeground(C_MUTED);
//        navLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
//        navLbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 12, 0));
//        sidebar.add(navLbl);
//
//        Object[][] items = {
//                {"📚  My Courses",        "courses",    C_CYAN},
//                {"📅  Attendance Record", "attendance", C_GREEN},
//                {"📊  My Grades",         "grades",     C_PURPLE}
//        };
//
//        JButton[] buttons = new JButton[items.length];
//        for (int i = 0; i < items.length; i++) {
//            final int fi = i;
//            JButton btn = new JButton((String) items[i][0]);
//            btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
//            btn.setForeground(C_MUTED);
//            btn.setBackground(C_SIDEBAR);
//            btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
//            btn.setFocusPainted(false);
//            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
//            btn.setMaximumSize(new Dimension(190, 42));
//            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
//            btn.setHorizontalAlignment(SwingConstants.LEFT);
//            Color accent = (Color) items[i][2];
//            buttons[i] = btn;
//
//            btn.addMouseListener(new MouseAdapter() {
//                public void mouseEntered(MouseEvent e) {
//                    if (activeNavBtn != btn) { btn.setBackground(C_CARD); btn.setForeground(C_TEXT); }
//                }
//                public void mouseExited(MouseEvent e) {
//                    if (activeNavBtn != btn) { btn.setBackground(C_SIDEBAR); btn.setForeground(C_MUTED); }
//                }
//            });
//
//            btn.addActionListener(e -> {
//                cardLayout.show(contentPanel, (String) items[fi][1]);
//                // Reset all buttons
//                for (JButton b : buttons) {
//                    b.setBackground(C_SIDEBAR);
//                    b.setForeground(C_MUTED);
//                    b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
//                }
//                // Highlight active
//                btn.setBackground(accent.darker().darker());
//                btn.setForeground(accent);
//                btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
//                activeNavBtn = btn;
//                // Reload data for that panel
//                switch ((String) items[fi][1]) {
//                    case "courses"    -> loadCoursesData();
//                    case "attendance" -> loadAttendanceData();
//                    case "grades"     -> loadGradesData();
//                }
//            });
//
//            sidebar.add(btn);
//            sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
//        }
//
//        // Activate first button by default
//        buttons[0].setBackground(C_CYAN.darker().darker());
//        buttons[0].setForeground(C_CYAN);
//        buttons[0].setFont(new Font("Segoe UI", Font.BOLD, 13));
//        activeNavBtn = buttons[0];
//
//        sidebar.add(Box.createVerticalGlue());
//
//        // Student info chip at bottom
//        if (currentStudent != null) {
//            JLabel chip = new JLabel("<html><center>Dept: " + currentStudent.getDepartment()
//                    + "<br>Year " + currentStudent.getYearOfStudy() + "</center></html>", JLabel.CENTER);
//            chip.setFont(new Font("Segoe UI", Font.PLAIN, 11));
//            chip.setForeground(C_MUTED);
//            chip.setAlignmentX(Component.CENTER_ALIGNMENT);
//            sidebar.add(chip);
//        }
//
//        return sidebar;
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // PANEL 1 — MY COURSES
//    // ════════════════════════════════════════════════════════════════════════
//    private JPanel createCoursesPanel() {
//        JPanel panel = new JPanel(new BorderLayout(0, 14));
//        panel.setBackground(C_BG);
//
//        panel.add(sectionHeader("📚  My Enrolled Courses", C_CYAN), BorderLayout.NORTH);
//
//        JButton refreshBtn = makeBtn("🔄  Refresh", C_ACCENT);
//        refreshBtn.addActionListener(e -> loadCoursesData());
//        JPanel toolbar = toolbar(refreshBtn);
//        panel.add(toolbar, BorderLayout.CENTER);
//
//        String[] cols = {"Course Code", "Course Name", "Credits", "Department"};
//        coursesModel = new DefaultTableModel(cols, 0) {
//            public boolean isCellEditable(int r, int c) { return false; }
//        };
//        coursesTable = makeTable(coursesModel);
//        panel.add(styledScroll(coursesTable), BorderLayout.SOUTH);
//
//        return panel;
//    }
//
//    private void loadCoursesData() {
//        if (currentStudent == null) return;
//        statusLabel.setText("⬤  Loading courses…");
//        new SwingWorker<List<Object[]>, Void>() {
//            protected List<Object[]> doInBackground() throws Exception {
//                List<Object[]> rows = new ArrayList<>();
//                for (course c : studentService.getStudentCourses(currentStudent.getStudentId()))
//                    rows.add(new Object[]{c.getCourseCode(), c.getCourseName(), c.getCredits(), c.getDepartment()});
//                return rows;
//            }
//            protected void done() {
//                try {
//                    coursesModel.setRowCount(0);
//                    for (Object[] row : get()) coursesModel.addRow(row);
//                    statusLabel.setText("⬤  " + coursesModel.getRowCount() + " courses loaded");
//                } catch (Exception e) { e.printStackTrace(); }
//            }
//        }.execute();
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // PANEL 2 — ATTENDANCE RECORD
//    // ════════════════════════════════════════════════════════════════════════
//    private JPanel createAttendancePanel() {
//        JPanel panel = new JPanel(new BorderLayout(0, 14));
//        panel.setBackground(C_BG);
//
//        // Header row: title + summary pill
//        JPanel headerRow = new JPanel(new BorderLayout());
//        headerRow.setBackground(C_BG);
//        headerRow.add(sectionHeader("📅  My Attendance Record", C_GREEN), BorderLayout.WEST);
//
//        attendanceSummaryLabel = new JLabel("Loading…");
//        attendanceSummaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
//        attendanceSummaryLabel.setForeground(C_MUTED);
//        attendanceSummaryLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
//        headerRow.add(attendanceSummaryLabel, BorderLayout.EAST);
//
//        panel.add(headerRow, BorderLayout.NORTH);
//
//        // Toolbar
//        JButton refreshBtn = makeBtn("🔄  Refresh", C_ACCENT);
//        refreshBtn.addActionListener(e -> loadAttendanceData());
//        panel.add(toolbar(refreshBtn), BorderLayout.CENTER);
//
//        // Table: Date | Course | Status
//        String[] cols = {"Date", "Course", "Status"};
//        attendanceModel = new DefaultTableModel(cols, 0) {
//            public boolean isCellEditable(int r, int c) { return false; }
//        };
//        attendanceTable = makeTable(attendanceModel);
//
//        // Column widths
//        attendanceTable.getColumnModel().getColumn(0).setPreferredWidth(110);
//        attendanceTable.getColumnModel().getColumn(1).setPreferredWidth(280);
//        attendanceTable.getColumnModel().getColumn(2).setPreferredWidth(110);
//
//        // Color-coded status renderer
//        attendanceTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
//            public Component getTableCellRendererComponent(JTable t, Object v,
//                                                           boolean sel, boolean foc, int row, int col) {
//                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
//                lbl.setHorizontalAlignment(JLabel.CENTER);
//                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
//                lbl.setOpaque(true);
//                String s = v == null ? "" : v.toString();
//                switch (s.toLowerCase()) {
//                    case "present" -> { lbl.setForeground(C_GREEN);  lbl.setText("✓  Present"); }
//                    case "absent"  -> { lbl.setForeground(C_RED);    lbl.setText("✗  Absent");  }
//                    case "late"    -> { lbl.setForeground(C_AMBER);  lbl.setText("⏰  Late");    }
//                    default        -> { lbl.setForeground(C_MUTED);  lbl.setText(s); }
//                }
//                lbl.setBackground(sel ? C_ACCENT.darker() : Color.WHITE);
//                return lbl;
//            }
//        });
//
//        panel.add(styledScroll(attendanceTable), BorderLayout.SOUTH);
//        return panel;
//    }
//
//    private void loadAttendanceData() {
//        if (currentStudent == null) { statusLabel.setText("⬤  Student not loaded"); return; }
//        statusLabel.setText("⬤  Loading attendance…");
//        attendanceSummaryLabel.setText("Loading…");
//
//        new SwingWorker<List<Object[]>, Void>() {
//            int totalDays = 0, totalPresent = 0, totalAbsent = 0, totalLate = 0;
//
//            protected List<Object[]> doInBackground() throws Exception {
//                List<Object[]> rows = new ArrayList<>();
//                List<attendance> records =
//                        attendanceService.getAttendanceByStudent(currentStudent.getStudentId());
//                // Sort newest first
//                records.sort((a, b) -> b.getDate().compareTo(a.getDate()));
//
//                for (attendance a : records) {
//                    String status = a.getStatus() == null ? "Unknown" :
//                            Character.toUpperCase(a.getStatus().charAt(0)) + a.getStatus().substring(1).toLowerCase();
//
//                    // Resolve course name
//                    String courseName = a.getCourseName();
//                    if (courseName == null || courseName.isBlank()) {
//                        try {
//                            course c = studentService.getCourseById(a.getCourseId());
//                            courseName = (c != null) ? c.getCourseName() : "Course #" + a.getCourseId();
//                        } catch (Exception ex) { courseName = "Course #" + a.getCourseId(); }
//                    }
//
//                    String dateStr = a.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
//                    rows.add(new Object[]{dateStr, courseName, status});
//
//                    totalDays++;
//                    switch (status.toLowerCase()) {
//                        case "present" -> totalPresent++;
//                        case "absent"  -> totalAbsent++;
//                        case "late"    -> totalLate++;
//                    }
//                }
//                return rows;
//            }
//
//            protected void done() {
//                try {
//                    attendanceModel.setRowCount(0);
//                    for (Object[] row : get()) attendanceModel.addRow(row);
//
//                    // Update summary chip
//                    double pct = totalDays > 0 ? (totalPresent * 100.0 / totalDays) : 0;
//                    attendanceSummaryLabel.setText(String.format(
//                            "Overall: %.1f%%  |  ✓ %d Present  ✗ %d Absent  ⏰ %d Late",
//                            pct, totalPresent, totalAbsent, totalLate));
//                    attendanceSummaryLabel.setForeground(pct >= 75 ? C_GREEN : pct >= 50 ? C_AMBER : C_RED);
//
//                    // Update header chip
//                    attendanceChip.setText(String.format("Attendance: %.1f%%", pct));
//                    attendanceChip.setForeground(pct >= 75 ? C_GREEN : pct >= 50 ? C_AMBER : C_RED);
//
//                    statusLabel.setText("⬤  " + totalDays + " attendance records loaded");
//                } catch (Exception e) { e.printStackTrace(); statusLabel.setText("⬤  Error loading attendance"); }
//            }
//        }.execute();
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // PANEL 3 — MY GRADES
//    // ════════════════════════════════════════════════════════════════════════
//    private JPanel createGradesPanel() {
//        JPanel panel = new JPanel(new BorderLayout(0, 14));
//        panel.setBackground(C_BG);
//
//        // Header row: title + GPA pill
//        JPanel headerRow = new JPanel(new BorderLayout());
//        headerRow.setBackground(C_BG);
//        headerRow.add(sectionHeader("📊  My Grades", C_PURPLE), BorderLayout.WEST);
//
//        gpaValueLabel = new JLabel("GPA: —");
//        gpaValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
//        gpaValueLabel.setForeground(C_GREEN);
//        gpaValueLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
//        headerRow.add(gpaValueLabel, BorderLayout.EAST);
//
//        panel.add(headerRow, BorderLayout.NORTH);
//
//        // Toolbar
//        JButton refreshBtn = makeBtn("🔄  Refresh", C_ACCENT);
//        refreshBtn.addActionListener(e -> loadGradesData());
//        panel.add(toolbar(refreshBtn), BorderLayout.CENTER);
//
//        // Table: Course Code | Course Name | Credits | Score (%) | Grade
//        String[] cols = {"Course Code", "Course Name", "Credits", "Score (%)", "Grade"};
//        gradesModel = new DefaultTableModel(cols, 0) {
//            public boolean isCellEditable(int r, int c) { return false; }
//        };
//        gradesTable = makeTable(gradesModel);
//
//        // Grade letter color renderer
//        gradesTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
//            public Component getTableCellRendererComponent(JTable t, Object v,
//                                                           boolean sel, boolean foc, int row, int col) {
//                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
//                lbl.setHorizontalAlignment(JLabel.CENTER);
//                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
//                lbl.setOpaque(true);
//                String g = v == null ? "" : v.toString();
//                if      (g.startsWith("A")) lbl.setForeground(C_GREEN);
//                else if (g.startsWith("B")) lbl.setForeground(C_CYAN);
//                else if (g.startsWith("C")) lbl.setForeground(C_AMBER);
//                else if (g.startsWith("D")) lbl.setForeground(new Color(251, 146, 60));
//                else                        lbl.setForeground(C_RED);
//                lbl.setBackground(sel ? C_ACCENT.darker() : Color.WHITE);
//                return lbl;
//            }
//        });
//
//        panel.add(styledScroll(gradesTable), BorderLayout.SOUTH);
//        return panel;
//    }
//
//    private void loadGradesData() {
//        if (currentStudent == null) return;
//        statusLabel.setText("⬤  Loading grades…");
//
//        new SwingWorker<List<Object[]>, Void>() {
//            double gpa = 0;
//
//            protected List<Object[]> doInBackground() throws Exception {
//                List<Object[]> rows = new ArrayList<>();
//                List<course> courses = studentService.getStudentCourses(currentStudent.getStudentId());
//                double totalPoints = 0, totalCredits = 0;
//
//                for (course c : courses) {
//                    List<grade> grades = gradeService.getGradesByStudentAndCourse(
//                            currentStudent.getStudentId(), c.getCourseId());
//                    double score = 0;
//                    for (grade g : grades)
//                        score += (g.getScore() / g.getMaxScore()) * g.getWeight();
//
//                    String letter = getLetterGrade(score);
//                    rows.add(new Object[]{c.getCourseCode(), c.getCourseName(), c.getCredits(),
//                            String.format("%.1f", score), letter});
//
//                    totalPoints  += getGradePoint(score) * c.getCredits();
//                    totalCredits += c.getCredits();
//                }
//                gpa = totalCredits > 0 ? totalPoints / totalCredits : 0;
//                return rows;
//            }
//
//            protected void done() {
//                try {
//                    gradesModel.setRowCount(0);
//                    for (Object[] row : get()) gradesModel.addRow(row);
//
//                    // Update GPA label
//                    gpaValueLabel.setText(String.format("GPA: %.2f", gpa));
//                    gpaValueLabel.setForeground(gpa >= 3.5 ? C_GREEN : gpa >= 2.0 ? C_CYAN : C_RED);
//
//                    // Update header chip
//                    gpaChip.setText(String.format("GPA: %.2f", gpa));
//                    gpaChip.setForeground(gpa >= 3.5 ? C_GREEN : gpa >= 2.0 ? C_CYAN : C_RED);
//
//                    statusLabel.setText("⬤  " + gradesModel.getRowCount() + " courses loaded");
//                } catch (Exception e) { e.printStackTrace(); }
//            }
//        }.execute();
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // GRADE HELPERS
//    // ════════════════════════════════════════════════════════════════════════
//    private String getLetterGrade(double s) {
//        if (s >= 90) return "A+"; if (s >= 85) return "A";  if (s >= 80) return "A-";
//        if (s >= 75) return "B+"; if (s >= 70) return "B";  if (s >= 65) return "B-";
//        if (s >= 60) return "C+"; if (s >= 55) return "C";  if (s >= 50) return "C-";
//        if (s >= 45) return "D+"; if (s >= 40) return "D";  return "F";
//    }
//
//    private double getGradePoint(double s) {
//        if (s >= 90) return 4.0; if (s >= 85) return 4.0; if (s >= 80) return 3.7;
//        if (s >= 75) return 3.3; if (s >= 70) return 3.0; if (s >= 65) return 2.7;
//        if (s >= 60) return 2.3; if (s >= 55) return 2.0; if (s >= 50) return 1.7;
//        if (s >= 45) return 1.3; if (s >= 40) return 1.0; return 0.0;
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // STATUS BAR
//    // ════════════════════════════════════════════════════════════════════════
//    private JPanel createStatusBar() {
//        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
//        bar.setBackground(C_SIDEBAR);
//        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));
//        statusLabel = new JLabel("⬤  Ready");
//        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
//        statusLabel.setForeground(C_GREEN);
//        bar.add(statusLabel);
//        return bar;
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // UI HELPERS
//    // ════════════════════════════════════════════════════════════════════════
//    private JButton makeBtn(String text, Color bg) {
//        JButton btn = new JButton(text);
//        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
//        btn.setForeground(Color.WHITE);
//        btn.setBackground(bg);
//        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
//        btn.setFocusPainted(false);
//        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
//        btn.addMouseListener(new MouseAdapter() {
//            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
//            public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
//        });
//        return btn;
//    }
//
//    private JTable makeTable(DefaultTableModel model) {
//        JTable table = new JTable(model);
//        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
//        table.setRowHeight(36);
//        table.setGridColor(new Color(226, 232, 240));
//        table.setSelectionBackground(C_ACCENT.darker());
//        table.setSelectionForeground(Color.WHITE);
//        table.setBackground(Color.WHITE);
//        table.setForeground(new Color(15, 23, 42));
//        table.setShowHorizontalLines(true);
//        table.setShowVerticalLines(false);
//        table.setIntercellSpacing(new Dimension(0, 1));
//        table.setFillsViewportHeight(true);
//
//        JTableHeader th = table.getTableHeader();
//        th.setFont(new Font("Segoe UI", Font.BOLD, 12));
//        th.setBackground(new Color(30, 41, 59));
//        th.setForeground(new Color(148, 163, 184));
//        th.setPreferredSize(new Dimension(0, 40));
//        th.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, C_ACCENT));
//        th.setReorderingAllowed(false);
//        return table;
//    }
//
//    private JScrollPane styledScroll(JTable table) {
//        JScrollPane sp = new JScrollPane(table);
//        sp.setBorder(BorderFactory.createLineBorder(C_BORDER));
//        sp.getViewport().setBackground(Color.WHITE);
//        return sp;
//    }
//
//    private JPanel sectionHeader(String text, Color accent) {
//        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
//        p.setBackground(C_BG);
//        JLabel lbl = new JLabel(text);
//        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
//        lbl.setForeground(accent);
//        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
//        p.add(lbl);
//        return p;
//    }
//
//    private JPanel toolbar(JButton... btns) {
//        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
//        p.setBackground(C_BG);
//        for (JButton b : btns) p.add(b);
//        return p;
//    }
//}
