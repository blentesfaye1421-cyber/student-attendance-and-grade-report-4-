package client;

import model.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;
import java.util.HashMap;
import service.*;

public class teacherpanel extends JPanel {

    // ── Palette ─────────────────────────────────────────────────────────────
    private static final Color C_BG        = new Color(15,  23,  42);   // slate-900
    private static final Color C_SIDEBAR   = new Color(20,  30,  48);   // slate-800
    private static final Color C_CARD      = new Color(30,  41,  59);   // slate-700
    private static final Color C_BORDER    = new Color(51,  65,  85);   // slate-600
    private static final Color C_TEXT      = new Color(248, 250, 252);  // slate-50
    private static final Color C_MUTED     = new Color(148, 163, 184);  // slate-400
    private static final Color C_ACCENT    = new Color(99,  102, 241);  // indigo-500
    private static final Color C_GREEN     = new Color(34,  197, 94);   // green-500
    private static final Color C_AMBER     = new Color(245, 158, 11);   // amber-500
    private static final Color C_RED       = new Color(239, 68,  68);   // red-500
    private static final Color C_PURPLE    = new Color(168, 85,  247);  // violet-500
    private static final Color C_CYAN      = new Color(6,   182, 212);  // cyan-500
    private static final Color C_SURFACE   = new Color(241, 245, 249);  // slate-100 (table bg)

    // ── Services & State ────────────────────────────────────────────────────
    private TeacherService teacherService;
    private StudentService studentService;
    private AttendanceService attendanceService;
    private GradeService gradeService;
    private mainGUI parent;
    private user currentUser;
    private teacher currentTeacher;
    private List<course> myCourses;

    // ── UI Components ───────────────────────────────────────────────────────
    private JComboBox<CourseItem> courseCombo;
    private JLabel statusLabel;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton activeButton;

    private DefaultTableModel studentTableModel;
    private JTable studentTable;
    private DefaultTableModel attendanceTableModel;
    private JTable attendanceTable;
    private DefaultTableModel gradeTableModel;
    private JTable gradeTable;

    private boolean isLoading = false;

    // ════════════════════════════════════════════════════════════════════════
    // CONSTRUCTOR
    // ════════════════════════════════════════════════════════════════════════
    public teacherpanel(mainGUI parent, TeacherService teacherService, StudentService studentService,
                        AttendanceService attendanceService, GradeService gradeService, user user) {
        this.parent = parent;
        this.teacherService = teacherService;
        this.studentService = studentService;
        this.attendanceService = attendanceService;
        this.gradeService = gradeService;
        this.currentUser = user;

        setLayout(new BorderLayout());
        setBackground(C_BG);

        loadTeacherData();
        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
    }

    // ════════════════════════════════════════════════════════════════════════
    // DATA LOADING
    // ════════════════════════════════════════════════════════════════════════
    private void loadTeacherData() {
        try {
            List<teacher> teachers = teacherService.getAllTeachers();
            for (teacher t : teachers) {
                if (t.getUserId() == currentUser.getUserId()) {
                    currentTeacher = t;
                    break;
                }
            }
            if (currentTeacher != null) {
                myCourses = teacherService.getCoursesByTeacher(currentTeacher.getTeacherId());
            } else {
                myCourses = new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            myCourses = new ArrayList<>();
        }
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
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titlePanel.setBackground(C_SIDEBAR);
        JLabel icon = new JLabel("👨‍🏫");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel title = new JLabel("Teacher Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(C_TEXT);
        titlePanel.add(icon);
        titlePanel.add(title);

        // Center: course selector + date
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        centerPanel.setBackground(C_SIDEBAR);

        JLabel courseLabel = new JLabel("Course:");
        courseLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        courseLabel.setForeground(C_MUTED);

        courseCombo = new JComboBox<>();
        courseCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        courseCombo.setPreferredSize(new Dimension(260, 34));
        courseCombo.setBackground(C_CARD);
        courseCombo.setForeground(C_TEXT);
        for (course c : myCourses) courseCombo.addItem(new CourseItem(c));
        courseCombo.addActionListener(e -> refreshAllPanels());

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"));
        JLabel dateLabel = new JLabel("📅  " + today);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(C_MUTED);

        centerPanel.add(courseLabel);
        centerPanel.add(courseCombo);
        centerPanel.add(Box.createHorizontalStrut(16));
        centerPanel.add(dateLabel);

        // Right: user + logout
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setBackground(C_SIDEBAR);

        JLabel userLabel = new JLabel("👤  " + currentUser.getFullName());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLabel.setForeground(C_MUTED);

        JButton logoutBtn = makeButton("Logout", C_RED);
        logoutBtn.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                    "Logout", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) parent.logout();
        });

        rightPanel.add(userLabel);
        rightPanel.add(logoutBtn);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(centerPanel, BorderLayout.CENTER);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    // ════════════════════════════════════════════════════════════════════════
    // MAIN CONTENT
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(C_BG);

        main.add(createSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(C_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        contentPanel.add(createStudentsPanel(),   "STUDENTS");
        contentPanel.add(createAttendancePanel(), "ATTENDANCE");
        contentPanel.add(createGradesPanel(),     "GRADES");
        contentPanel.add(createReportsPanel(),    "REPORTS");

        main.add(contentPanel, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        statusBar.setBackground(C_SIDEBAR);
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));
        statusLabel = new JLabel("⬤  Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(C_GREEN);
        statusBar.add(statusLabel);
        main.add(statusBar, BorderLayout.SOUTH);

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

        JLabel sectionLabel = new JLabel("NAVIGATION");
        sectionLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        sectionLabel.setForeground(C_MUTED);
        sectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sectionLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 12, 0));
        sidebar.add(sectionLabel);

        Object[][] menuItems = {
                {"📋  View Students",  "STUDENTS",  C_CYAN},
                {"✅  Mark Attendance","ATTENDANCE", C_GREEN},
                {"📝  Enter Grades",   "GRADES",    C_PURPLE},
                {"📊  Reports",        "REPORTS",   C_AMBER}
        };

        for (Object[] item : menuItems) {
            JButton btn = new JButton((String) item[0]);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            btn.setForeground(C_MUTED);
            btn.setBackground(C_SIDEBAR);
            btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setMaximumSize(new Dimension(190, 42));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            Color accent = (Color) item[2];

            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    if (activeButton != btn) {
                        btn.setBackground(C_CARD);
                        btn.setForeground(C_TEXT);
                    }
                }
                public void mouseExited(MouseEvent e) {
                    if (activeButton != btn) {
                        btn.setBackground(C_SIDEBAR);
                        btn.setForeground(C_MUTED);
                    }
                }
            });

            btn.addActionListener(e -> {
                cardLayout.show(contentPanel, (String) item[1]);
                if (activeButton != null) {
                    activeButton.setBackground(C_SIDEBAR);
                    activeButton.setForeground(C_MUTED);
                    activeButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                }
                btn.setBackground(accent.darker().darker());
                btn.setForeground(accent);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
                activeButton = btn;
                refreshCurrentPanel((String) item[1]);
            });

            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        }

        sidebar.add(Box.createVerticalGlue());

        // Teacher info chip at bottom
        if (currentTeacher != null) {
            JLabel chipLabel = new JLabel(
                    "<html><center><small>Dept: " + currentTeacher.getDepartment() + "</small></center></html>");
            chipLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            chipLabel.setForeground(C_MUTED);
            chipLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(chipLabel);
        }

        return sidebar;
    }

    private void refreshCurrentPanel(String name) {
        switch (name) {
            case "STUDENTS":   loadStudents(); break;
            case "ATTENDANCE": /* user clicks Load button */ break;
            case "GRADES":     loadStudentsForGrading(); break;
            case "REPORTS":    /* user clicks Generate button */ break;
        }
    }

    private void refreshAllPanels() {
        loadStudents();
        loadStudentsForGrading();
    }

    // ════════════════════════════════════════════════════════════════════════
    // PANEL 1 — STUDENTS
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(C_BG);

        panel.add(makeSectionHeader("📋  Students in Course", C_CYAN), BorderLayout.NORTH);

        JButton refreshBtn = makeButton("🔄  Refresh", C_ACCENT);
        refreshBtn.addActionListener(e -> loadStudents());
        JPanel toolbar = makeToolbar(refreshBtn);
        panel.add(toolbar, BorderLayout.CENTER);

        String[] cols = {"ID", "Enrollment No.", "Student Name", "Department", "Year"};
        studentTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        studentTable = makeTable(studentTableModel);

        JScrollPane scroll = styledScroll(studentTable);
        panel.add(scroll, BorderLayout.SOUTH);

        return panel;
    }

    private void loadStudents() {
        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
        if (selected == null) return;
        statusLabel.setText("⬤  Loading students...");

        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<>() {
            protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> rows = new ArrayList<>();
                List<student> students = studentService.getStudentsByCourse(selected.getCourseId());
                for (student s : students) {
                    String name = resolveName(s);
                    rows.add(new Object[]{s.getStudentId(), s.getEnrollmentNumber(), name, s.getDepartment(), s.getYearOfStudy()});
                }
                return rows;
            }
            protected void done() {
                try {
                    studentTableModel.setRowCount(0);
                    for (Object[] row : get()) studentTableModel.addRow(row);
                    statusLabel.setText("⬤  " + studentTableModel.getRowCount() + " students loaded");
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        worker.execute();
    }

    // ════════════════════════════════════════════════════════════════════════
    // PANEL 2 — DAILY ATTENDANCE  (FIXED)
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createAttendancePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(C_BG);

        panel.add(makeSectionHeader("✅  Daily Attendance", C_GREEN), BorderLayout.NORTH);

        // ── Top controls ──────────────────────────────────────────────────
        JPanel controls = new JPanel(new BorderLayout(0, 8));
        controls.setBackground(C_BG);

        JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        dateRow.setBackground(C_CARD);
        dateRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel dateLbl = new JLabel("Attendance Date:");
        dateLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        dateLbl.setForeground(C_TEXT);

        JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setValue(new Date());
        dateSpinner.setPreferredSize(new Dimension(130, 34));
        dateSpinner.getEditor().getComponent(0).setBackground(C_SIDEBAR);
        ((JFormattedTextField) dateSpinner.getEditor().getComponent(0)).setForeground(C_TEXT);

        JButton loadBtn    = makeButton("📋  Load Students", C_ACCENT);
        JButton saveBtn    = makeButton("💾  Save Attendance", C_GREEN);
        JButton historyBtn = makeButton("📜  View Report", C_PURPLE);

        dateRow.add(dateLbl);
        dateRow.add(dateSpinner);
        dateRow.add(Box.createHorizontalStrut(10));
        dateRow.add(loadBtn);
        dateRow.add(saveBtn);
        dateRow.add(historyBtn);

        // Mark-all toolbar
        JPanel bulkRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bulkRow.setBackground(C_BG);

        JButton allPresentBtn = makeButton("✅  All Present", C_GREEN);
        JButton allAbsentBtn  = makeButton("❌  All Absent",  C_RED);
        JButton allLateBtn    = makeButton("⏰  All Late",    C_AMBER);

        allPresentBtn.addActionListener(e -> bulkSetStatus("Present"));
        allAbsentBtn .addActionListener(e -> bulkSetStatus("Absent"));
        allLateBtn   .addActionListener(e -> bulkSetStatus("Late"));

        bulkRow.add(new JLabel() {{ setForeground(C_MUTED); setFont(new Font("Segoe UI", Font.BOLD, 11));
            setText("BULK ACTIONS:"); }});
        bulkRow.add(allPresentBtn);
        bulkRow.add(allAbsentBtn);
        bulkRow.add(allLateBtn);

        controls.add(dateRow, BorderLayout.NORTH);
        controls.add(bulkRow, BorderLayout.SOUTH);
        panel.add(controls, BorderLayout.CENTER);

        // ── Attendance table ───────────────────────────────────────────────
        String[] cols = {"Student ID", "Enrollment No.", "Student Name", "Status"};
        attendanceTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 3; }
        };
        attendanceTable = makeTable(attendanceTableModel);

        // Status combo column
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Present", "Absent", "Late"});
        attendanceTable.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(statusCombo));

        // Color-code status cells
        attendanceTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String s = v == null ? "" : v.toString();
                lbl.setForeground(switch (s) {
                    case "Present" -> C_GREEN;
                    case "Absent"  -> C_RED;
                    case "Late"    -> C_AMBER;
                    default        -> C_TEXT;
                });
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setBackground(sel ? C_ACCENT.darker() : Color.WHITE);
                lbl.setOpaque(true);
                return lbl;
            }
        });

        JScrollPane scroll = styledScroll(attendanceTable);
        panel.add(scroll, BorderLayout.SOUTH);

        // ── Button actions ─────────────────────────────────────────────────
        loadBtn.addActionListener(e -> loadStudentsForAttendanceWithDate(dateSpinner));
        saveBtn.addActionListener(e -> saveAttendanceWithDate(dateSpinner));
        historyBtn.addActionListener(e -> showAttendanceReport());

        return panel;
    }

    private void bulkSetStatus(String status) {
        for (int i = 0; i < attendanceTableModel.getRowCount(); i++)
            attendanceTableModel.setValueAt(status, i, 3);
        statusLabel.setText("⬤  All marked as " + status);
    }

    /**
     * FIXED: loads students AND pre-fills any existing attendance for the selected date.
     * Uses attendanceService.getAttendanceByCourseAndDate() so existing records show up.
     */
    private void loadStudentsForAttendanceWithDate(JSpinner dateSpinner) {
        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a course first.");
            return;
        }

        Date spinnerDate = (Date) dateSpinner.getValue();
        LocalDate attendanceDate = spinnerDate.toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();

        statusLabel.setText("⬤  Loading students for " +
                attendanceDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "…");

        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<>() {
            protected List<Object[]> doInBackground() throws Exception {
                // 1. Get students enrolled in course
                List<student> students = studentService.getStudentsByCourse(selected.getCourseId());

                // 2. Get any existing attendance for this course+date
                List<attendance> existing = attendanceService.getAttendanceByCourseAndDate(
                        selected.getCourseId(), attendanceDate);

                // 3. Build a lookup: studentId → status
                Map<Integer, String> statusMap = new HashMap<>();
                for (attendance a : existing) {
                    String st = a.getStatus();
                    if (st != null && !st.isEmpty()) {
                        st = Character.toUpperCase(st.charAt(0)) + st.substring(1).toLowerCase();
                    } else {
                        st = "Present";
                    }
                    statusMap.put(a.getStudentId(), st);
                }

                // 4. Build rows, defaulting to "Present" if no record yet
                List<Object[]> rows = new ArrayList<>();
                for (student s : students) {
                    String name = resolveName(s);
                    String status = statusMap.getOrDefault(s.getStudentId(), "Present");
                    rows.add(new Object[]{s.getStudentId(), s.getEnrollmentNumber(), name, status});
                }
                return rows;
            }

            protected void done() {
                try {
                    attendanceTableModel.setRowCount(0);
                    for (Object[] row : get()) attendanceTableModel.addRow(row);
                    statusLabel.setText("⬤  " + attendanceTableModel.getRowCount()
                            + " students loaded — edit Status then Save");
                } catch (Exception e) {
                    e.printStackTrace();
                    statusLabel.setText("⬤  Error loading students");
                }
            }
        };
        worker.execute();
    }

    /**
     * FIXED: saves attendance for the selected date.
     * The server impl deletes existing records for that date before inserting (no duplicates).
     */
    private void saveAttendanceWithDate(JSpinner dateSpinner) {
        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
        if (selected == null) { JOptionPane.showMessageDialog(this, "Select a course first."); return; }
        if (attendanceTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No students loaded. Click 'Load Students' first.");
            return;
        }

        Date spinnerDate = (Date) dateSpinner.getValue();
        LocalDate attendanceDate = spinnerDate.toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();

        int ok = JOptionPane.showConfirmDialog(this,
                "Save attendance for " + attendanceDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")) + "?",
                "Confirm Save", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        // Build attendance list from table
        List<attendance> list = new ArrayList<>();
        for (int i = 0; i < attendanceTableModel.getRowCount(); i++) {
            attendance a = new attendance();
            a.setStudentId((int) attendanceTableModel.getValueAt(i, 0));
            a.setCourseId(selected.getCourseId());
            a.setDate(attendanceDate);
            String status = ((String) attendanceTableModel.getValueAt(i, 3)).toLowerCase();
            a.setStatus(status);
            a.setMarkedBy(currentTeacher != null ? currentTeacher.getTeacherId() : 0);
            list.add(a);
        }

        statusLabel.setText("⬤  Saving…");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            protected Boolean doInBackground() throws Exception {
                return attendanceService.markMultipleAttendance(list);
            }
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(teacherpanel.this,
                                "✅ Attendance saved successfully for "
                                        + attendanceDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
                        statusLabel.setText("⬤  Attendance saved ✓");
                    } else {
                        JOptionPane.showMessageDialog(teacherpanel.this,
                                "❌ Failed to save attendance.", "Error", JOptionPane.ERROR_MESSAGE);
                        statusLabel.setText("⬤  Save failed");
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(teacherpanel.this,
                            "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    // ════════════════════════════════════════════════════════════════════════
    // ATTENDANCE REPORT DIALOG  (FIXED — now actually shows present/absent)
    // ════════════════════════════════════════════════════════════════════════
    private void showAttendanceReport() {
        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
        if (selected == null) { JOptionPane.showMessageDialog(this, "Select a course first."); return; }

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Attendance Report — " + selected.toString(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(780, 560);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(C_SIDEBAR);

        // Header
        JLabel header = new JLabel("  📊  Attendance Report — " + selected.getCourseName(), JLabel.LEFT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setForeground(C_TEXT);
        header.setOpaque(true);
        header.setBackground(C_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        dlg.add(header, BorderLayout.NORTH);

        // Table: Student Name | Enrollment | Total Days | Present | Absent | Late | %
        String[] cols = {"Student Name", "Enrollment No.", "Total Days", "Present", "Absent", "Late", "Attendance %"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable reportTable = makeTable(model);

        // Percentage cell color
        reportTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                double pct = v instanceof Number ? ((Number) v).doubleValue() : 0;
                lbl.setForeground(pct >= 75 ? C_GREEN : pct >= 50 ? C_AMBER : C_RED);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setText(String.format("%.1f%%", pct));
                lbl.setHorizontalAlignment(JLabel.CENTER);
                lbl.setBackground(sel ? C_ACCENT.darker() : Color.WHITE);
                lbl.setOpaque(true);
                return lbl;
            }
        });

        JScrollPane scroll = styledScroll(reportTable);

        // Loading label
        JLabel loadingLbl = new JLabel("Loading attendance data…", JLabel.CENTER);
        loadingLbl.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        loadingLbl.setForeground(C_MUTED);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(C_SIDEBAR);
        center.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        center.add(loadingLbl, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        dlg.add(center, BorderLayout.CENTER);

        // Close button
        JButton closeBtn = makeButton("Close", C_ACCENT);
        closeBtn.addActionListener(e -> dlg.dispose());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        btnPanel.setBackground(C_CARD);
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));
        btnPanel.add(closeBtn);
        dlg.add(btnPanel, BorderLayout.SOUTH);

        // Load data in background
        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<>() {
            protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> rows = new ArrayList<>();
                List<student> students = studentService.getStudentsByCourse(selected.getCourseId());

                for (student s : students) {
                    String name = resolveName(s);
                    // Fetch all attendance records for this student in this course
                    List<attendance> records = attendanceService.getAttendanceByStudentAndCourse(
                            s.getStudentId(), selected.getCourseId());

                    int total   = records.size();
                    int present = 0, absent = 0, late = 0;
                    for (attendance a : records) {
                        String st = a.getStatus() == null ? "" : a.getStatus().toLowerCase().trim();
                        switch (st) {
                            case "present" -> present++;
                            case "absent"  -> absent++;
                            case "late"    -> late++;
                        }
                    }
                    double pct = total > 0 ? (present * 100.0 / total) : 0.0;
                    rows.add(new Object[]{name, s.getEnrollmentNumber(), total, present, absent, late, pct});
                }
                return rows;
            }

            protected void done() {
                try {
                    List<Object[]> rows = get();
                    loadingLbl.setText(rows.isEmpty()
                            ? "No attendance records found for this course."
                            : rows.size() + " student(s) — data from all recorded sessions");
                    model.setRowCount(0);
                    for (Object[] row : rows) model.addRow(row);
                } catch (Exception e) {
                    loadingLbl.setText("Error loading data: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        };
        worker.execute();

        dlg.setVisible(true);
    }

    // ════════════════════════════════════════════════════════════════════════
    // PANEL 3 — GRADES
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createGradesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(C_BG);

        panel.add(makeSectionHeader("📝  Enter Grades", C_PURPLE), BorderLayout.NORTH);

        // Weight info cards
        JPanel infoRow = new JPanel(new GridLayout(1, 5, 8, 0));
        infoRow.setBackground(C_BG);
        String[][] cards = {{"Quizzes","10 marks",C_GREEN.toString()}, {"Assignments","30 marks",C_ACCENT.toString()},
                {"Mid-Exam","20 marks",C_PURPLE.toString()}, {"Final Exam","40 marks",C_AMBER.toString()},
                {"Total","100 marks",C_RED.toString()}};
        Color[] cardColors = {C_GREEN, C_ACCENT, C_PURPLE, C_AMBER, C_RED};

        for (int i = 0; i < 5; i++) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(cardColors[i]);
            card.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            JLabel lbl = new JLabel("<html><center>" + cards[i][0] + "<br><b>" + cards[i][1] + "</b></center></html>",
                    JLabel.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setForeground(Color.WHITE);
            card.add(lbl);
            infoRow.add(card);
        }
        panel.add(infoRow, BorderLayout.NORTH);

        // Grades table
        String[] cols = {"ID", "Student Name", "Quizzes (0-10)", "Assignments (0-30)",
                "Mid-Exam (0-20)", "Final Exam (0-40)", "Total (0-100)", "Grade"};
        gradeTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c >= 2 && c <= 5; }
        };
        gradeTable = makeTable(gradeTableModel);

        gradeTableModel.addTableModelListener(e -> {
            if (!isLoading && e.getColumn() >= 2 && e.getColumn() <= 5 && e.getFirstRow() >= 0)
                calculateTotalAndGrade(e.getFirstRow());
        });

        JScrollPane scroll = styledScroll(gradeTable);
        panel.add(scroll, BorderLayout.CENTER);

        JButton loadBtn = makeButton("📋  Load Students", C_ACCENT);
        JButton saveBtn = makeButton("💾  Save Grades", C_GREEN);
        loadBtn.addActionListener(e -> loadStudentsForGrading());
        saveBtn.addActionListener(e -> saveAllGrades());

        JPanel btnRow = makeToolbar(loadBtn, saveBtn);
        panel.add(btnRow, BorderLayout.SOUTH);

        return panel;
    }

    private void loadStudentsForGrading() {
        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
        if (selected == null) return;
        isLoading = true;
        statusLabel.setText("⬤  Loading grades…");

        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<>() {
            protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> rows = new ArrayList<>();
                List<student> students = studentService.getStudentsByCourse(selected.getCourseId());
                for (student s : students) {
                    String name = resolveName(s);
                    double quiz = 0, asgn = 0, mid = 0, fin = 0;
                    try {
                        List<grade> grades = gradeService.getGradesByStudentAndCourse(
                                s.getStudentId(), selected.getCourseId());
                        for (grade g : grades) {
                            String type = g.getAssessmentType() == null ? "" : g.getAssessmentType().toLowerCase();
                            if (type.contains("quiz"))       quiz = g.getScore();
                            else if (type.contains("assign")) asgn = g.getScore();
                            else if (type.contains("mid"))    mid  = g.getScore();
                            else if (type.contains("final"))  fin  = g.getScore();
                        }
                    } catch (Exception ignored) {}
                    double total = quiz + asgn + mid + fin;
                    rows.add(new Object[]{s.getStudentId(), name, quiz, asgn, mid, fin,
                            Math.round(total * 10.0) / 10.0, getLetterGrade(total)});
                }
                return rows;
            }
            protected void done() {
                try {
                    gradeTableModel.setRowCount(0);
                    for (Object[] row : get()) gradeTableModel.addRow(row);
                    statusLabel.setText("⬤  " + gradeTableModel.getRowCount() + " students loaded");
                } catch (Exception e) { e.printStackTrace(); }
                isLoading = false;
            }
        };
        worker.execute();
    }

    private void calculateTotalAndGrade(int row) {
        try {
            double total = getNum(row, 2) + getNum(row, 3) + getNum(row, 4) + getNum(row, 5);
            total = Math.round(total * 10.0) / 10.0;
            gradeTableModel.setValueAt(total, row, 6);
            gradeTableModel.setValueAt(getLetterGrade(total), row, 7);
        } catch (Exception ignored) {}
    }

    private double getNum(int row, int col) {
        Object v = gradeTableModel.getValueAt(row, col);
        if (v instanceof Number) return ((Number) v).doubleValue();
        try { return Double.parseDouble(v.toString()); } catch (Exception e) { return 0; }
    }

    private String getLetterGrade(double t) {
        if (t >= 90) return "A+"; if (t >= 85) return "A";  if (t >= 80) return "A-";
        if (t >= 75) return "B+"; if (t >= 70) return "B";  if (t >= 65) return "B-";
        if (t >= 60) return "C+"; if (t >= 55) return "C";  if (t >= 50) return "C-";
        if (t >= 45) return "D+"; if (t >= 40) return "D";  return "F";
    }

    private void saveAllGrades() {
        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
        if (selected == null || gradeTableModel.getRowCount() == 0) return;

        List<grade> all = new ArrayList<>();
        for (int i = 0; i < gradeTableModel.getRowCount(); i++) {
            int sid = (int) gradeTableModel.getValueAt(i, 0);
            double[] scores = {getNum(i, 2), getNum(i, 3), getNum(i, 4), getNum(i, 5)};
            String[] types  = {"Quiz", "Assignment", "Mid-term", "Final"};
            String[] names  = {"Quizzes", "Assignments", "Mid Exam", "Final Exam"};
            double[] maxes  = {10, 30, 20, 40};

            for (int j = 0; j < 4; j++) {
                grade g = new grade();
                g.setStudentId(sid);
                g.setCourseId(selected.getCourseId());
                g.setAssessmentType(types[j]);
                g.setAssessmentName(names[j]);
                g.setScore(scores[j]);
                g.setMaxScore(maxes[j]);
                g.setWeight(maxes[j]);
                all.add(g);
            }
        }

        try {
            gradeService.enterMultipleGrades(all);
            JOptionPane.showMessageDialog(this, "✅ Grades saved successfully!");
            statusLabel.setText("⬤  Grades saved ✓");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving grades: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // PANEL 4 — REPORTS
    // ════════════════════════════════════════════════════════════════════════
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(C_BG);

        panel.add(makeSectionHeader("📊  Class Reports", C_AMBER), BorderLayout.NORTH);

        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("JetBrains Mono", Font.PLAIN, 12));
        reportArea.setBackground(C_CARD);
        reportArea.setForeground(C_TEXT);
        reportArea.setCaretColor(C_TEXT);
        reportArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        reportArea.setText("Click 'Generate Report' to load the class performance summary.");

        JScrollPane scroll = new JScrollPane(reportArea);
        scroll.setBorder(BorderFactory.createLineBorder(C_BORDER));
        scroll.getViewport().setBackground(C_CARD);
        panel.add(scroll, BorderLayout.CENTER);

        JButton genBtn = makeButton("📈  Generate Report", C_AMBER);
        genBtn.addActionListener(e -> generateReport(reportArea));
        JPanel btnRow = makeToolbar(genBtn);
        panel.add(btnRow, BorderLayout.SOUTH);

        return panel;
    }

    private void generateReport(JTextArea area) {
        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
        if (selected == null) return;
        area.setText("Generating report…");
        statusLabel.setText("⬤  Generating report…");

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            protected String doInBackground() throws Exception {
                StringBuilder sb = new StringBuilder();
                String line = "═".repeat(62);
                sb.append(line).append("\n");
                sb.append("  CLASS REPORT — ").append(selected.getCourseName().toUpperCase()).append("\n");
                sb.append("  Course Code : ").append(selected.getCourseCode()).append("\n");
                sb.append("  Date        : ").append(LocalDate.now()
                        .format(DateTimeFormatter.ofPattern("dd MMMM yyyy"))).append("\n");
                sb.append(line).append("\n\n");

                List<student> students = studentService.getStudentsByCourse(selected.getCourseId());
                sb.append("  Total Enrolled Students: ").append(students.size()).append("\n\n");

                sb.append(String.format("  %-24s %-12s %8s %8s %10s%n",
                        "Student Name", "Enroll No.", "Grade%", "Attend%", "Letter"));
                sb.append("  " + "─".repeat(60)).append("\n");

                int countPass = 0;
                for (student s : students) {
                    String name = resolveName(s);
                    double gradeTotal = gradeService.calculateCourseTotal(s.getStudentId(), selected.getCourseId());
                    double attPct    = attendanceService.getAttendancePercentage(s.getStudentId(), selected.getCourseId());
                    String letter    = getLetterGrade(gradeTotal);
                    if (!letter.equals("F")) countPass++;

                    sb.append(String.format("  %-24s %-12s %7.1f%% %7.1f%% %8s%n",
                            name.length() > 22 ? name.substring(0, 22) + ".." : name,
                            s.getEnrollmentNumber(),
                            gradeTotal, attPct, letter));
                }

                sb.append("  " + "─".repeat(60)).append("\n");
                sb.append(String.format("  Pass: %d  |  Fail: %d%n", countPass, students.size() - countPass));
                sb.append(line).append("\n");
                return sb.toString();
            }

            protected void done() {
                try {
                    area.setText(get());
                    area.setCaretPosition(0);
                    statusLabel.setText("⬤  Report generated ✓");
                } catch (Exception e) {
                    area.setText("Error generating report: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    // ════════════════════════════════════════════════════════════════════════
    // HELPERS
    // ════════════════════════════════════════════════════════════════════════

    /** Resolve full name from student object, falling back to userService lookup. */
    private String resolveName(student s) {
        String name = s.getFullName();
        if (name == null || name.isBlank()) {
            try {
                user u = studentService.getUserById(s.getUserId());
                name = (u != null) ? u.getFullName() : "Unknown";
            } catch (Exception ex) { name = "Unknown"; }
        }
        return name;
    }

    private JButton makeButton(String text, Color bg) {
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
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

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

    private JPanel makeSectionHeader(String title, Color accent) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setBackground(C_BG);
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lbl.setForeground(accent);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        p.add(lbl);
        return p;
    }

    private JPanel makeToolbar(JButton... buttons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        p.setBackground(C_BG);
        for (JButton b : buttons) p.add(b);
        return p;
    }

    // ── Inner class: wraps course for JComboBox display ───────────────────
    private class CourseItem {
        private final course c;
        CourseItem(course c) { this.c = c; }
        int getCourseId()       { return c.getCourseId(); }
        String getCourseName()  { return c.getCourseName(); }
        String getCourseCode()  { return c.getCourseCode(); }
        @Override public String toString() { return c.getCourseCode() + " — " + c.getCourseName(); }
    }
}
//package client;
//
//import model.*;
//import javax.swing.*;
//import javax.swing.table.*;
//import java.awt.*;
//import java.awt.event.*;
//import java.time.LocalDate;
//import java.time.format.DateTimeFormatter;
//import java.util.List;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.Map;
//import java.util.HashMap;
//import service.*;
//
//public class teacherpanel extends JPanel {
//
//    // ── Palette ─────────────────────────────────────────────────────────────
//    private static final Color C_BG        = new Color(15,  23,  42);   // slate-900
//    private static final Color C_SIDEBAR   = new Color(20,  30,  48);   // slate-800
//    private static final Color C_CARD      = new Color(30,  41,  59);   // slate-700
//    private static final Color C_BORDER    = new Color(51,  65,  85);   // slate-600
//    private static final Color C_TEXT      = new Color(248, 250, 252);  // slate-50
//    private static final Color C_MUTED     = new Color(148, 163, 184);  // slate-400
//    private static final Color C_ACCENT    = new Color(99,  102, 241);  // indigo-500
//    private static final Color C_GREEN     = new Color(34,  197, 94);   // green-500
//    private static final Color C_AMBER     = new Color(245, 158, 11);   // amber-500
//    private static final Color C_RED       = new Color(239, 68,  68);   // red-500
//    private static final Color C_PURPLE    = new Color(168, 85,  247);  // violet-500
//    private static final Color C_CYAN      = new Color(6,   182, 212);  // cyan-500
//    private static final Color C_SURFACE   = new Color(241, 245, 249);  // slate-100 (table bg)
//
//    // ── Services & State ────────────────────────────────────────────────────
//    private TeacherService teacherService;
//    private StudentService studentService;
//    private AttendanceService attendanceService;
//    private GradeService gradeService;
//    private mainGUI parent;
//    private user currentUser;
//    private teacher currentTeacher;
//    private List<course> myCourses;
//
//    // ── UI Components ───────────────────────────────────────────────────────
//    private JComboBox<CourseItem> courseCombo;
//    private JLabel statusLabel;
//    private CardLayout cardLayout;
//    private JPanel contentPanel;
//    private JButton activeButton;
//
//    private DefaultTableModel studentTableModel;
//    private JTable studentTable;
//    private DefaultTableModel attendanceTableModel;
//    private JTable attendanceTable;
//    private DefaultTableModel gradeTableModel;
//    private JTable gradeTable;
//
//    private boolean isLoading = false;
//
//    // ════════════════════════════════════════════════════════════════════════
//    // CONSTRUCTOR
//    // ════════════════════════════════════════════════════════════════════════
//    public teacherpanel(mainGUI parent, TeacherService teacherService, StudentService studentService,
//                        AttendanceService attendanceService, GradeService gradeService, user user) {
//        this.parent = parent;
//        this.teacherService = teacherService;
//        this.studentService = studentService;
//        this.attendanceService = attendanceService;
//        this.gradeService = gradeService;
//        this.currentUser = user;
//
//        setLayout(new BorderLayout());
//        setBackground(C_BG);
//
//        loadTeacherData();
//        add(createHeader(), BorderLayout.NORTH);
//        add(createMainContent(), BorderLayout.CENTER);
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // DATA LOADING
//    // ════════════════════════════════════════════════════════════════════════
//    private void loadTeacherData() {
//        try {
//            List<teacher> teachers = teacherService.getAllTeachers();
//            for (teacher t : teachers) {
//                if (t.getUserId() == currentUser.getUserId()) {
//                    currentTeacher = t;
//                    break;
//                }
//            }
//            if (currentTeacher != null) {
//                myCourses = teacherService.getCoursesByTeacher(currentTeacher.getTeacherId());
//            } else {
//                myCourses = new ArrayList<>();
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//            myCourses = new ArrayList<>();
//        }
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
//        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
//        titlePanel.setBackground(C_SIDEBAR);
//        JLabel icon = new JLabel("👨‍🏫");
//        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
//        JLabel title = new JLabel("Teacher Portal");
//        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
//        title.setForeground(C_TEXT);
//        titlePanel.add(icon);
//        titlePanel.add(title);
//
//        // Center: course selector + date
//        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
//        centerPanel.setBackground(C_SIDEBAR);
//
//        JLabel courseLabel = new JLabel("Course:");
//        courseLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
//        courseLabel.setForeground(C_MUTED);
//
//        courseCombo = new JComboBox<>();
//        courseCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
//        courseCombo.setPreferredSize(new Dimension(260, 34));
//        courseCombo.setBackground(C_CARD);
//        courseCombo.setForeground(C_TEXT);
//        for (course c : myCourses) courseCombo.addItem(new CourseItem(c));
//        courseCombo.addActionListener(e -> refreshAllPanels());
//
//        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"));
//        JLabel dateLabel = new JLabel("📅  " + today);
//        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
//        dateLabel.setForeground(C_MUTED);
//
//        centerPanel.add(courseLabel);
//        centerPanel.add(courseCombo);
//        centerPanel.add(Box.createHorizontalStrut(16));
//        centerPanel.add(dateLabel);
//
//        // Right: user + logout
//        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
//        rightPanel.setBackground(C_SIDEBAR);
//
//        JLabel userLabel = new JLabel("👤  " + currentUser.getFullName());
//        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
//        userLabel.setForeground(C_MUTED);
//
//        JButton logoutBtn = makeButton("Logout", C_RED);
//        logoutBtn.addActionListener(e -> {
//            int ok = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
//                    "Logout", JOptionPane.YES_NO_OPTION);
//            if (ok == JOptionPane.YES_OPTION) parent.logout();
//        });
//
//        rightPanel.add(userLabel);
//        rightPanel.add(logoutBtn);
//
//        header.add(titlePanel, BorderLayout.WEST);
//        header.add(centerPanel, BorderLayout.CENTER);
//        header.add(rightPanel, BorderLayout.EAST);
//        return header;
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // MAIN CONTENT
//    // ════════════════════════════════════════════════════════════════════════
//    private JPanel createMainContent() {
//        JPanel main = new JPanel(new BorderLayout(0, 0));
//        main.setBackground(C_BG);
//
//        main.add(createSidebar(), BorderLayout.WEST);
//
//        cardLayout = new CardLayout();
//        contentPanel = new JPanel(cardLayout);
//        contentPanel.setBackground(C_BG);
//        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
//
//        contentPanel.add(createStudentsPanel(),   "STUDENTS");
//        contentPanel.add(createAttendancePanel(), "ATTENDANCE");
//        contentPanel.add(createGradesPanel(),     "GRADES");
//        contentPanel.add(createReportsPanel(),    "REPORTS");
//
//        main.add(contentPanel, BorderLayout.CENTER);
//
//        // Status bar
//        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
//        statusBar.setBackground(C_SIDEBAR);
//        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));
//        statusLabel = new JLabel("⬤  Ready");
//        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
//        statusLabel.setForeground(C_GREEN);
//        statusBar.add(statusLabel);
//        main.add(statusBar, BorderLayout.SOUTH);
//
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
//        JLabel sectionLabel = new JLabel("NAVIGATION");
//        sectionLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
//        sectionLabel.setForeground(C_MUTED);
//        sectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
//        sectionLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 12, 0));
//        sidebar.add(sectionLabel);
//
//        Object[][] menuItems = {
//                {"📋  View Students",  "STUDENTS",  C_CYAN},
//                {"✅  Mark Attendance","ATTENDANCE", C_GREEN},
//                {"📝  Enter Grades",   "GRADES",    C_PURPLE},
//                {"📊  Reports",        "REPORTS",   C_AMBER}
//        };
//
//        for (Object[] item : menuItems) {
//            JButton btn = new JButton((String) item[0]);
//            btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
//            btn.setForeground(C_MUTED);
//            btn.setBackground(C_SIDEBAR);
//            btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
//            btn.setFocusPainted(false);
//            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
//            btn.setMaximumSize(new Dimension(190, 42));
//            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
//            btn.setHorizontalAlignment(SwingConstants.LEFT);
//            Color accent = (Color) item[2];
//
//            btn.addMouseListener(new MouseAdapter() {
//                public void mouseEntered(MouseEvent e) {
//                    if (activeButton != btn) {
//                        btn.setBackground(C_CARD);
//                        btn.setForeground(C_TEXT);
//                    }
//                }
//                public void mouseExited(MouseEvent e) {
//                    if (activeButton != btn) {
//                        btn.setBackground(C_SIDEBAR);
//                        btn.setForeground(C_MUTED);
//                    }
//                }
//            });
//
//            btn.addActionListener(e -> {
//                cardLayout.show(contentPanel, (String) item[1]);
//                if (activeButton != null) {
//                    activeButton.setBackground(C_SIDEBAR);
//                    activeButton.setForeground(C_MUTED);
//                    activeButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
//                }
//                btn.setBackground(accent.darker().darker());
//                btn.setForeground(accent);
//                btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
//                activeButton = btn;
//                refreshCurrentPanel((String) item[1]);
//            });
//
//            sidebar.add(btn);
//            sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
//        }
//
//        sidebar.add(Box.createVerticalGlue());
//
//        // Teacher info chip at bottom
//        if (currentTeacher != null) {
//            JLabel chipLabel = new JLabel(
//                    "<html><center><small>Dept: " + currentTeacher.getDepartment() + "</small></center></html>");
//            chipLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
//            chipLabel.setForeground(C_MUTED);
//            chipLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
//            sidebar.add(chipLabel);
//        }
//
//        return sidebar;
//    }
//
//    private void refreshCurrentPanel(String name) {
//        switch (name) {
//            case "STUDENTS":   loadStudents(); break;
//            case "ATTENDANCE": /* user clicks Load button */ break;
//            case "GRADES":     loadStudentsForGrading(); break;
//            case "REPORTS":    /* user clicks Generate button */ break;
//        }
//    }
//
//    private void refreshAllPanels() {
//        loadStudents();
//        loadStudentsForGrading();
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // PANEL 1 — STUDENTS
//    // ════════════════════════════════════════════════════════════════════════
//    private JPanel createStudentsPanel() {
//        JPanel panel = new JPanel(new BorderLayout(0, 14));
//        panel.setBackground(C_BG);
//
//        panel.add(makeSectionHeader("📋  Students in Course", C_CYAN), BorderLayout.NORTH);
//
//        JButton refreshBtn = makeButton("🔄  Refresh", C_ACCENT);
//        refreshBtn.addActionListener(e -> loadStudents());
//        JPanel toolbar = makeToolbar(refreshBtn);
//        panel.add(toolbar, BorderLayout.CENTER);
//
//        String[] cols = {"ID", "Enrollment No.", "Student Name", "Department", "Year"};
//        studentTableModel = new DefaultTableModel(cols, 0) {
//            public boolean isCellEditable(int r, int c) { return false; }
//        };
//        studentTable = makeTable(studentTableModel);
//
//        JScrollPane scroll = styledScroll(studentTable);
//        panel.add(scroll, BorderLayout.SOUTH);
//
//        return panel;
//    }
//
//    private void loadStudents() {
//        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
//        if (selected == null) return;
//        statusLabel.setText("⬤  Loading students...");
//
//        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<>() {
//            protected List<Object[]> doInBackground() throws Exception {
//                List<Object[]> rows = new ArrayList<>();
//                List<student> students = studentService.getStudentsByCourse(selected.getCourseId());
//                for (student s : students) {
//                    String name = resolveName(s);
//                    rows.add(new Object[]{s.getStudentId(), s.getEnrollmentNumber(), name, s.getDepartment(), s.getYearOfStudy()});
//                }
//                return rows;
//            }
//            protected void done() {
//                try {
//                    studentTableModel.setRowCount(0);
//                    for (Object[] row : get()) studentTableModel.addRow(row);
//                    statusLabel.setText("⬤  " + studentTableModel.getRowCount() + " students loaded");
//                } catch (Exception e) { e.printStackTrace(); }
//            }
//        };
//        worker.execute();
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // PANEL 2 — DAILY ATTENDANCE  (FIXED)
//    // ════════════════════════════════════════════════════════════════════════
//    private JPanel createAttendancePanel() {
//        JPanel panel = new JPanel(new BorderLayout(0, 14));
//        panel.setBackground(C_BG);
//
//        panel.add(makeSectionHeader("✅  Daily Attendance", C_GREEN), BorderLayout.NORTH);
//
//        // ── Top controls ──────────────────────────────────────────────────
//        JPanel controls = new JPanel(new BorderLayout(0, 8));
//        controls.setBackground(C_BG);
//
//        JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
//        dateRow.setBackground(C_CARD);
//        dateRow.setBorder(BorderFactory.createCompoundBorder(
//                BorderFactory.createLineBorder(C_BORDER),
//                BorderFactory.createEmptyBorder(10, 14, 10, 14)
//        ));
//
//        JLabel dateLbl = new JLabel("Attendance Date:");
//        dateLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
//        dateLbl.setForeground(C_TEXT);
//
//        JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
//        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy");
//        dateSpinner.setEditor(dateEditor);
//        dateSpinner.setValue(new Date());
//        dateSpinner.setPreferredSize(new Dimension(130, 34));
//        dateSpinner.getEditor().getComponent(0).setBackground(C_SIDEBAR);
//        ((JFormattedTextField) dateSpinner.getEditor().getComponent(0)).setForeground(C_TEXT);
//
//        JButton loadBtn    = makeButton("📋  Load Students", C_ACCENT);
//        JButton saveBtn    = makeButton("💾  Save Attendance", C_GREEN);
//        JButton historyBtn = makeButton("📜  View Report", C_PURPLE);
//
//        dateRow.add(dateLbl);
//        dateRow.add(dateSpinner);
//        dateRow.add(Box.createHorizontalStrut(10));
//        dateRow.add(loadBtn);
//        dateRow.add(saveBtn);
//        dateRow.add(historyBtn);
//
//        // Mark-all toolbar
//        JPanel bulkRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
//        bulkRow.setBackground(C_BG);
//
//        JButton allPresentBtn = makeButton("✅  All Present", C_GREEN);
//        JButton allAbsentBtn  = makeButton("❌  All Absent",  C_RED);
//        JButton allLateBtn    = makeButton("⏰  All Late",    C_AMBER);
//
//        allPresentBtn.addActionListener(e -> bulkSetStatus("Present"));
//        allAbsentBtn .addActionListener(e -> bulkSetStatus("Absent"));
//        allLateBtn   .addActionListener(e -> bulkSetStatus("Late"));
//
//        bulkRow.add(new JLabel() {{ setForeground(C_MUTED); setFont(new Font("Segoe UI", Font.BOLD, 11));
//            setText("BULK ACTIONS:"); }});
//        bulkRow.add(allPresentBtn);
//        bulkRow.add(allAbsentBtn);
//        bulkRow.add(allLateBtn);
//
//        controls.add(dateRow, BorderLayout.NORTH);
//        controls.add(bulkRow, BorderLayout.SOUTH);
//        panel.add(controls, BorderLayout.CENTER);
//
//        // ── Attendance table ───────────────────────────────────────────────
//        String[] cols = {"Student ID", "Enrollment No.", "Student Name", "Status"};
//        attendanceTableModel = new DefaultTableModel(cols, 0) {
//            public boolean isCellEditable(int r, int c) { return c == 3; }
//        };
//        attendanceTable = makeTable(attendanceTableModel);
//
//        // Status combo column
//        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Present", "Absent", "Late"});
//        attendanceTable.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(statusCombo));
//
//        // Color-code status cells
//        attendanceTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
//            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
//                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
//                String s = v == null ? "" : v.toString();
//                lbl.setForeground(switch (s) {
//                    case "Present" -> C_GREEN;
//                    case "Absent"  -> C_RED;
//                    case "Late"    -> C_AMBER;
//                    default        -> C_TEXT;
//                });
//                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
//                lbl.setBackground(sel ? C_ACCENT.darker() : Color.WHITE);
//                lbl.setOpaque(true);
//                return lbl;
//            }
//        });
//
//        JScrollPane scroll = styledScroll(attendanceTable);
//        panel.add(scroll, BorderLayout.SOUTH);
//
//        // ── Button actions ─────────────────────────────────────────────────
//        loadBtn.addActionListener(e -> loadStudentsForAttendanceWithDate(dateSpinner));
//        saveBtn.addActionListener(e -> saveAttendanceWithDate(dateSpinner));
//        historyBtn.addActionListener(e -> showAttendanceReport());
//
//        return panel;
//    }
//
//    private void bulkSetStatus(String status) {
//        for (int i = 0; i < attendanceTableModel.getRowCount(); i++)
//            attendanceTableModel.setValueAt(status, i, 3);
//        statusLabel.setText("⬤  All marked as " + status);
//    }
//
//    /**
//     * FIXED: loads students AND pre-fills any existing attendance for the selected date.
//     * Uses attendanceService.getAttendanceByCourseAndDate() so existing records show up.
//     */
//    private void loadStudentsForAttendanceWithDate(JSpinner dateSpinner) {
//        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
//        if (selected == null) {
//            JOptionPane.showMessageDialog(this, "Please select a course first.");
//            return;
//        }
//
//        Date spinnerDate = (Date) dateSpinner.getValue();
//        LocalDate attendanceDate = spinnerDate.toInstant()
//                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
//
//        statusLabel.setText("⬤  Loading students for " +
//                attendanceDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "…");
//
//        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<>() {
//            protected List<Object[]> doInBackground() throws Exception {
//                // 1. Get students enrolled in course
//                List<student> students = studentService.getStudentsByCourse(selected.getCourseId());
//
//                // 2. Get any existing attendance for this course+date
//                List<attendance> existing = attendanceService.getAttendanceByCourseAndDate(
//                        selected.getCourseId(), attendanceDate);
//
//                // 3. Build a lookup: studentId → status
//                Map<Integer, String> statusMap = new HashMap<>();
//                for (attendance a : existing) {
//                    String st = a.getStatus();
//                    if (st != null && !st.isEmpty()) {
//                        st = Character.toUpperCase(st.charAt(0)) + st.substring(1).toLowerCase();
//                    } else {
//                        st = "Present";
//                    }
//                    statusMap.put(a.getStudentId(), st);
//                }
//
//                // 4. Build rows, defaulting to "Present" if no record yet
//                List<Object[]> rows = new ArrayList<>();
//                for (student s : students) {
//                    String name = resolveName(s);
//                    String status = statusMap.getOrDefault(s.getStudentId(), "Present");
//                    rows.add(new Object[]{s.getStudentId(), s.getEnrollmentNumber(), name, status});
//                }
//                return rows;
//            }
//
//            protected void done() {
//                try {
//                    attendanceTableModel.setRowCount(0);
//                    for (Object[] row : get()) attendanceTableModel.addRow(row);
//                    statusLabel.setText("⬤  " + attendanceTableModel.getRowCount()
//                            + " students loaded — edit Status then Save");
//                } catch (Exception e) {
//                    e.printStackTrace();
//                    statusLabel.setText("⬤  Error loading students");
//                }
//            }
//        };
//        worker.execute();
//    }
//
//    /**
//     * FIXED: saves attendance for the selected date.
//     * The server impl deletes existing records for that date before inserting (no duplicates).
//     */
//    private void saveAttendanceWithDate(JSpinner dateSpinner) {
//        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
//        if (selected == null) { JOptionPane.showMessageDialog(this, "Select a course first."); return; }
//        if (attendanceTableModel.getRowCount() == 0) {
//            JOptionPane.showMessageDialog(this, "No students loaded. Click 'Load Students' first.");
//            return;
//        }
//
//        Date spinnerDate = (Date) dateSpinner.getValue();
//        LocalDate attendanceDate = spinnerDate.toInstant()
//                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
//
//        int ok = JOptionPane.showConfirmDialog(this,
//                "Save attendance for " + attendanceDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")) + "?",
//                "Confirm Save", JOptionPane.YES_NO_OPTION);
//        if (ok != JOptionPane.YES_OPTION) return;
//
//        // Build attendance list from table
//        List<attendance> list = new ArrayList<>();
//        for (int i = 0; i < attendanceTableModel.getRowCount(); i++) {
//            attendance a = new attendance();
//            a.setStudentId((int) attendanceTableModel.getValueAt(i, 0));
//            a.setCourseId(selected.getCourseId());
//            a.setDate(attendanceDate);
//            String status = ((String) attendanceTableModel.getValueAt(i, 3)).toLowerCase();
//            a.setStatus(status);
//            a.setMarkedBy(currentTeacher != null ? currentTeacher.getTeacherId() : 0);
//            list.add(a);
//        }
//
//        statusLabel.setText("⬤  Saving…");
//
//        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
//            protected Boolean doInBackground() throws Exception {
//                return attendanceService.markMultipleAttendance(list);
//            }
//            protected void done() {
//                try {
//                    if (get()) {
//                        JOptionPane.showMessageDialog(teacherpanel.this,
//                                "✅ Attendance saved successfully for "
//                                        + attendanceDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
//                        statusLabel.setText("⬤  Attendance saved ✓");
//                    } else {
//                        JOptionPane.showMessageDialog(teacherpanel.this,
//                                "❌ Failed to save attendance.", "Error", JOptionPane.ERROR_MESSAGE);
//                        statusLabel.setText("⬤  Save failed");
//                    }
//                } catch (Exception e) {
//                    JOptionPane.showMessageDialog(teacherpanel.this,
//                            "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
//                }
//            }
//        };
//        worker.execute();
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // ATTENDANCE REPORT DIALOG  (FIXED — now actually shows present/absent)
//    // ════════════════════════════════════════════════════════════════════════
//    private void showAttendanceReport() {
//        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
//        if (selected == null) { JOptionPane.showMessageDialog(this, "Select a course first."); return; }
//
//        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
//                "Attendance Report — " + selected.toString(), Dialog.ModalityType.APPLICATION_MODAL);
//        dlg.setSize(780, 560);
//        dlg.setLocationRelativeTo(this);
//        dlg.setLayout(new BorderLayout());
//        dlg.getContentPane().setBackground(C_SIDEBAR);
//
//        // Header
//        JLabel header = new JLabel("  📊  Attendance Report — " + selected.getCourseName(), JLabel.LEFT);
//        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
//        header.setForeground(C_TEXT);
//        header.setOpaque(true);
//        header.setBackground(C_CARD);
//        header.setBorder(BorderFactory.createCompoundBorder(
//                BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER),
//                BorderFactory.createEmptyBorder(12, 16, 12, 16)
//        ));
//        dlg.add(header, BorderLayout.NORTH);
//
//        // Table: Student Name | Enrollment | Total Days | Present | Absent | Late | %
//        String[] cols = {"Student Name", "Enrollment No.", "Total Days", "Present", "Absent", "Late", "Attendance %"};
//        DefaultTableModel model = new DefaultTableModel(cols, 0) {
//            public boolean isCellEditable(int r, int c) { return false; }
//        };
//        JTable reportTable = makeTable(model);
//
//        // Percentage cell color
//        reportTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
//            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
//                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
//                double pct = v instanceof Number ? ((Number) v).doubleValue() : 0;
//                lbl.setForeground(pct >= 75 ? C_GREEN : pct >= 50 ? C_AMBER : C_RED);
//                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
//                lbl.setText(String.format("%.1f%%", pct));
//                lbl.setHorizontalAlignment(JLabel.CENTER);
//                lbl.setBackground(sel ? C_ACCENT.darker() : Color.WHITE);
//                lbl.setOpaque(true);
//                return lbl;
//            }
//        });
//
//        JScrollPane scroll = styledScroll(reportTable);
//
//        // Loading label
//        JLabel loadingLbl = new JLabel("Loading attendance data…", JLabel.CENTER);
//        loadingLbl.setFont(new Font("Segoe UI", Font.ITALIC, 13));
//        loadingLbl.setForeground(C_MUTED);
//
//        JPanel center = new JPanel(new BorderLayout());
//        center.setBackground(C_SIDEBAR);
//        center.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
//        center.add(loadingLbl, BorderLayout.NORTH);
//        center.add(scroll, BorderLayout.CENTER);
//        dlg.add(center, BorderLayout.CENTER);
//
//        // Close button
//        JButton closeBtn = makeButton("Close", C_ACCENT);
//        closeBtn.addActionListener(e -> dlg.dispose());
//        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
//        btnPanel.setBackground(C_CARD);
//        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));
//        btnPanel.add(closeBtn);
//        dlg.add(btnPanel, BorderLayout.SOUTH);
//
//        // Load data in background
//        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<>() {
//            protected List<Object[]> doInBackground() throws Exception {
//                List<Object[]> rows = new ArrayList<>();
//                List<student> students = studentService.getStudentsByCourse(selected.getCourseId());
//
//                for (student s : students) {
//                    String name = resolveName(s);
//                    // Fetch all attendance records for this student in this course
//                    List<attendance> records = attendanceService.getAttendanceByStudentAndCourse(
//                            s.getStudentId(), selected.getCourseId());
//
//                    int total   = records.size();
//                    int present = 0, absent = 0, late = 0;
//                    for (attendance a : records) {
//                        String st = a.getStatus() == null ? "" : a.getStatus().toLowerCase().trim();
//                        switch (st) {
//                            case "present" -> present++;
//                            case "absent"  -> absent++;
//                            case "late"    -> late++;
//                        }
//                    }
//                    double pct = total > 0 ? (present * 100.0 / total) : 0.0;
//                    rows.add(new Object[]{name, s.getEnrollmentNumber(), total, present, absent, late, pct});
//                }
//                return rows;
//            }
//
//            protected void done() {
//                try {
//                    List<Object[]> rows = get();
//                    loadingLbl.setText(rows.isEmpty()
//                            ? "No attendance records found for this course."
//                            : rows.size() + " student(s) — data from all recorded sessions");
//                    model.setRowCount(0);
//                    for (Object[] row : rows) model.addRow(row);
//                } catch (Exception e) {
//                    loadingLbl.setText("Error loading data: " + e.getMessage());
//                    e.printStackTrace();
//                }
//            }
//        };
//        worker.execute();
//
//        dlg.setVisible(true);
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // PANEL 3 — GRADES
//    // ════════════════════════════════════════════════════════════════════════
//    private JPanel createGradesPanel() {
//        JPanel panel = new JPanel(new BorderLayout(0, 14));
//        panel.setBackground(C_BG);
//
//        panel.add(makeSectionHeader("📝  Enter Grades", C_PURPLE), BorderLayout.NORTH);
//
//        // Weight info cards
//        JPanel infoRow = new JPanel(new GridLayout(1, 5, 8, 0));
//        infoRow.setBackground(C_BG);
//        String[][] cards = {{"Quizzes","10 marks",C_GREEN.toString()}, {"Assignments","30 marks",C_ACCENT.toString()},
//                {"Mid-Exam","20 marks",C_PURPLE.toString()}, {"Final Exam","40 marks",C_AMBER.toString()},
//                {"Total","100 marks",C_RED.toString()}};
//        Color[] cardColors = {C_GREEN, C_ACCENT, C_PURPLE, C_AMBER, C_RED};
//
//        for (int i = 0; i < 5; i++) {
//            JPanel card = new JPanel(new BorderLayout());
//            card.setBackground(cardColors[i]);
//            card.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
//            JLabel lbl = new JLabel("<html><center>" + cards[i][0] + "<br><b>" + cards[i][1] + "</b></center></html>",
//                    JLabel.CENTER);
//            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
//            lbl.setForeground(Color.WHITE);
//            card.add(lbl);
//            infoRow.add(card);
//        }
//        panel.add(infoRow, BorderLayout.NORTH);
//
//        // Grades table
//        String[] cols = {"ID", "Student Name", "Quizzes (0-10)", "Assignments (0-30)",
//                "Mid-Exam (0-20)", "Final Exam (0-40)", "Total (0-100)", "Grade"};
//        gradeTableModel = new DefaultTableModel(cols, 0) {
//            public boolean isCellEditable(int r, int c) { return c >= 2 && c <= 5; }
//        };
//        gradeTable = makeTable(gradeTableModel);
//
//        gradeTableModel.addTableModelListener(e -> {
//            if (!isLoading && e.getColumn() >= 2 && e.getColumn() <= 5 && e.getFirstRow() >= 0)
//                calculateTotalAndGrade(e.getFirstRow());
//        });
//
//        JScrollPane scroll = styledScroll(gradeTable);
//        panel.add(scroll, BorderLayout.CENTER);
//
//        JButton loadBtn = makeButton("📋  Load Students", C_ACCENT);
//        JButton saveBtn = makeButton("💾  Save Grades", C_GREEN);
//        loadBtn.addActionListener(e -> loadStudentsForGrading());
//        saveBtn.addActionListener(e -> saveAllGrades());
//
//        JPanel btnRow = makeToolbar(loadBtn, saveBtn);
//        panel.add(btnRow, BorderLayout.SOUTH);
//
//        return panel;
//    }
//
//    private void loadStudentsForGrading() {
//        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
//        if (selected == null) return;
//        isLoading = true;
//        statusLabel.setText("⬤  Loading grades…");
//
//        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<>() {
//            protected List<Object[]> doInBackground() throws Exception {
//                List<Object[]> rows = new ArrayList<>();
//                List<student> students = studentService.getStudentsByCourse(selected.getCourseId());
//                for (student s : students) {
//                    String name = resolveName(s);
//                    double quiz = 0, asgn = 0, mid = 0, fin = 0;
//                    try {
//                        List<grade> grades = gradeService.getGradesByStudentAndCourse(
//                                s.getStudentId(), selected.getCourseId());
//                        for (grade g : grades) {
//                            String type = g.getAssessmentType() == null ? "" : g.getAssessmentType().toLowerCase();
//                            if (type.contains("quiz"))       quiz = g.getScore();
//                            else if (type.contains("assign")) asgn = g.getScore();
//                            else if (type.contains("mid"))    mid  = g.getScore();
//                            else if (type.contains("final"))  fin  = g.getScore();
//                        }
//                    } catch (Exception ignored) {}
//                    double total = quiz + asgn + mid + fin;
//                    rows.add(new Object[]{s.getStudentId(), name, quiz, asgn, mid, fin,
//                            Math.round(total * 10.0) / 10.0, getLetterGrade(total)});
//                }
//                return rows;
//            }
//            protected void done() {
//                try {
//                    gradeTableModel.setRowCount(0);
//                    for (Object[] row : get()) gradeTableModel.addRow(row);
//                    statusLabel.setText("⬤  " + gradeTableModel.getRowCount() + " students loaded");
//                } catch (Exception e) { e.printStackTrace(); }
//                isLoading = false;
//            }
//        };
//        worker.execute();
//    }
//
//    private void calculateTotalAndGrade(int row) {
//        try {
//            double total = getNum(row, 2) + getNum(row, 3) + getNum(row, 4) + getNum(row, 5);
//            total = Math.round(total * 10.0) / 10.0;
//            gradeTableModel.setValueAt(total, row, 6);
//            gradeTableModel.setValueAt(getLetterGrade(total), row, 7);
//        } catch (Exception ignored) {}
//    }
//
//    private double getNum(int row, int col) {
//        Object v = gradeTableModel.getValueAt(row, col);
//        if (v instanceof Number) return ((Number) v).doubleValue();
//        try { return Double.parseDouble(v.toString()); } catch (Exception e) { return 0; }
//    }
//
//    private String getLetterGrade(double t) {
//        if (t >= 90) return "A+"; if (t >= 85) return "A";  if (t >= 80) return "A-";
//        if (t >= 75) return "B+"; if (t >= 70) return "B";  if (t >= 65) return "B-";
//        if (t >= 60) return "C+"; if (t >= 55) return "C";  if (t >= 50) return "C-";
//        if (t >= 45) return "D+"; if (t >= 40) return "D";  return "F";
//    }
//
//    private void saveAllGrades() {
//        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
//        if (selected == null || gradeTableModel.getRowCount() == 0) return;
//
//        List<grade> all = new ArrayList<>();
//        for (int i = 0; i < gradeTableModel.getRowCount(); i++) {
//            int sid = (int) gradeTableModel.getValueAt(i, 0);
//            double[] scores = {getNum(i, 2), getNum(i, 3), getNum(i, 4), getNum(i, 5)};
//            String[] types  = {"Quiz", "Assignment", "Mid-term", "Final"};
//            String[] names  = {"Quizzes", "Assignments", "Mid Exam", "Final Exam"};
//            double[] maxes  = {10, 30, 20, 40};
//
//            for (int j = 0; j < 4; j++) {
//                grade g = new grade();
//                g.setStudentId(sid);
//                g.setCourseId(selected.getCourseId());
//                g.setAssessmentType(types[j]);
//                g.setAssessmentName(names[j]);
//                g.setScore(scores[j]);
//                g.setMaxScore(maxes[j]);
//                g.setWeight(maxes[j]);
//                all.add(g);
//            }
//        }
//
//        try {
//            gradeService.enterMultipleGrades(all);
//            JOptionPane.showMessageDialog(this, "✅ Grades saved successfully!");
//            statusLabel.setText("⬤  Grades saved ✓");
//        } catch (Exception e) {
//            JOptionPane.showMessageDialog(this, "Error saving grades: " + e.getMessage(),
//                    "Error", JOptionPane.ERROR_MESSAGE);
//        }
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // PANEL 4 — REPORTS
//    // ════════════════════════════════════════════════════════════════════════
//    private JPanel createReportsPanel() {
//        JPanel panel = new JPanel(new BorderLayout(0, 14));
//        panel.setBackground(C_BG);
//
//        panel.add(makeSectionHeader("📊  Class Reports", C_AMBER), BorderLayout.NORTH);
//
//        JTextArea reportArea = new JTextArea();
//        reportArea.setEditable(false);
//        reportArea.setFont(new Font("JetBrains Mono", Font.PLAIN, 12));
//        reportArea.setBackground(C_CARD);
//        reportArea.setForeground(C_TEXT);
//        reportArea.setCaretColor(C_TEXT);
//        reportArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
//        reportArea.setText("Click 'Generate Report' to load the class performance summary.");
//
//        JScrollPane scroll = new JScrollPane(reportArea);
//        scroll.setBorder(BorderFactory.createLineBorder(C_BORDER));
//        scroll.getViewport().setBackground(C_CARD);
//        panel.add(scroll, BorderLayout.CENTER);
//
//        JButton genBtn = makeButton("📈  Generate Report", C_AMBER);
//        genBtn.addActionListener(e -> generateReport(reportArea));
//        JPanel btnRow = makeToolbar(genBtn);
//        panel.add(btnRow, BorderLayout.SOUTH);
//
//        return panel;
//    }
//
//    private void generateReport(JTextArea area) {
//        CourseItem selected = (CourseItem) courseCombo.getSelectedItem();
//        if (selected == null) return;
//        area.setText("Generating report…");
//        statusLabel.setText("⬤  Generating report…");
//
//        SwingWorker<String, Void> worker = new SwingWorker<>() {
//            protected String doInBackground() throws Exception {
//                StringBuilder sb = new StringBuilder();
//                String line = "═".repeat(62);
//                sb.append(line).append("\n");
//                sb.append("  CLASS REPORT — ").append(selected.getCourseName().toUpperCase()).append("\n");
//                sb.append("  Course Code : ").append(selected.getCourseCode()).append("\n");
//                sb.append("  Date        : ").append(LocalDate.now()
//                        .format(DateTimeFormatter.ofPattern("dd MMMM yyyy"))).append("\n");
//                sb.append(line).append("\n\n");
//
//                List<student> students = studentService.getStudentsByCourse(selected.getCourseId());
//                sb.append("  Total Enrolled Students: ").append(students.size()).append("\n\n");
//
//                sb.append(String.format("  %-24s %-12s %8s %8s %10s%n",
//                        "Student Name", "Enroll No.", "Grade%", "Attend%", "Letter"));
//                sb.append("  " + "─".repeat(60)).append("\n");
//
//                int countPass = 0;
//                for (student s : students) {
//                    String name = resolveName(s);
//                    double gradeTotal = gradeService.calculateCourseTotal(s.getStudentId(), selected.getCourseId());
//                    double attPct    = attendanceService.getAttendancePercentage(s.getStudentId(), selected.getCourseId());
//                    String letter    = getLetterGrade(gradeTotal);
//                    if (!letter.equals("F")) countPass++;
//
//                    sb.append(String.format("  %-24s %-12s %7.1f%% %7.1f%% %8s%n",
//                            name.length() > 22 ? name.substring(0, 22) + ".." : name,
//                            s.getEnrollmentNumber(),
//                            gradeTotal, attPct, letter));
//                }
//
//                sb.append("  " + "─".repeat(60)).append("\n");
//                sb.append(String.format("  Pass: %d  |  Fail: %d%n", countPass, students.size() - countPass));
//                sb.append(line).append("\n");
//                return sb.toString();
//            }
//
//            protected void done() {
//                try {
//                    area.setText(get());
//                    area.setCaretPosition(0);
//                    statusLabel.setText("⬤  Report generated ✓");
//                } catch (Exception e) {
//                    area.setText("Error generating report: " + e.getMessage());
//                    e.printStackTrace();
//                }
//            }
//        };
//        worker.execute();
//    }
//
//    // ════════════════════════════════════════════════════════════════════════
//    // HELPERS
//    // ════════════════════════════════════════════════════════════════════════
//
//    /** Resolve full name from student object, falling back to userService lookup. */
//    private String resolveName(student s) {
//        String name = s.getFullName();
//        if (name == null || name.isBlank()) {
//            try {
//                user u = studentService.getUserById(s.getUserId());
//                name = (u != null) ? u.getFullName() : "Unknown";
//            } catch (Exception ex) { name = "Unknown"; }
//        }
//        return name;
//    }
//
//    private JButton makeButton(String text, Color bg) {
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
//        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
//
//        JTableHeader th = table.getTableHeader();
//        th.setFont(new Font("Segoe UI", Font.BOLD, 12));
//        th.setBackground(new Color(30, 41, 59));
//        th.setForeground(new Color(148, 163, 184));
//        th.setPreferredSize(new Dimension(0, 40));
//        th.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, C_ACCENT));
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
//    private JPanel makeSectionHeader(String title, Color accent) {
//        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
//        p.setBackground(C_BG);
//        JLabel lbl = new JLabel(title);
//        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
//        lbl.setForeground(accent);
//        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
//        p.add(lbl);
//        return p;
//    }
//
//    private JPanel makeToolbar(JButton... buttons) {
//        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
//        p.setBackground(C_BG);
//        for (JButton b : buttons) p.add(b);
//        return p;
//    }
//
//    // ── Inner class: wraps course for JComboBox display ───────────────────
//    private class CourseItem {
//        private final course c;
//        CourseItem(course c) { this.c = c; }
//        int getCourseId()       { return c.getCourseId(); }
//        String getCourseName()  { return c.getCourseName(); }
//        String getCourseCode()  { return c.getCourseCode(); }
//        @Override public String toString() { return c.getCourseCode() + " — " + c.getCourseName(); }
//    }
//}