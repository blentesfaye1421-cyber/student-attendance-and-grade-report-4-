package client;

import model.*;
import service.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.rmi.Naming;

public class loginpanel extends JPanel {
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JLabel statusLabel;
    private JButton loginButton;
    
    private mainGUI parent;
    private AuthService authService;
    private StudentService studentService;
    private TeacherService teacherService;
    private AttendanceService attendanceService;
    private GradeService gradeService;
    private CourseService courseService;
    private boolean isConnected = false;
    
    public loginpanel(mainGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(new Color(15, 25, 45));
        
        // Connect to server on initialization
        connectToServer();
        
        // Main container with gradient effect
        JPanel mainPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 25, 45), 
                                                     getWidth(), getHeight(), new Color(25, 45, 65));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        
        // Card panel for form
        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setOpaque(false);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(255, 255, 255, 50), 1, true),
            BorderFactory.createEmptyBorder(35, 45, 35, 45)
        ));
        cardPanel.setBackground(new Color(255, 255, 255, 20));
        
        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.insets = new Insets(10, 10, 10, 10);
        cardGbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Logo/Icon
        cardGbc.gridx = 0;
        cardGbc.gridy = 0;
        cardGbc.gridwidth = 2;
        JLabel iconLabel = new JLabel("📚", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        cardPanel.add(iconLabel, cardGbc);
        
        // Title
        cardGbc.gridy = 1;
        JLabel titleLabel = new JLabel("Student Attendance and Grade Result System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        cardPanel.add(titleLabel, cardGbc);
        
        // Subtitle
        cardGbc.gridy = 2;
        JLabel subtitleLabel = new JLabel("Login to access your dashboard");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(200, 200, 200));
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        cardPanel.add(subtitleLabel, cardGbc);
        
        // Spacer
        cardGbc.gridy = 3;
        cardGbc.weighty = 0.2;
        cardPanel.add(Box.createVerticalGlue(), cardGbc);
        cardGbc.weighty = 0;
        
        // Login Section
        cardGbc.gridy = 4;
        JPanel loginSection = createStyledPanel("Login Credentials");
        loginSection.setLayout(new GridBagLayout());
        GridBagConstraints loginGbc = new GridBagConstraints();
        loginGbc.insets = new Insets(8, 8, 8, 8);
        loginGbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Username
        loginGbc.gridx = 0;
        loginGbc.gridy = 0;
        JLabel usernameLabel = createStyledLabel("Username:");
        loginSection.add(usernameLabel, loginGbc);
        
        loginGbc.gridx = 1;
        usernameField = createStyledTextField("", 20);
        usernameField.setPreferredSize(new Dimension(250, 35));
        loginSection.add(usernameField, loginGbc);
        
        // Password
        loginGbc.gridx = 0;
        loginGbc.gridy = 1;
        JLabel passwordLabel = createStyledLabel("Password:");
        loginSection.add(passwordLabel, loginGbc);
        
        loginGbc.gridx = 1;
        passwordField = createStyledPasswordField();
        loginSection.add(passwordField, loginGbc);
        
        // Role
        loginGbc.gridx = 0;
        loginGbc.gridy = 2;
        JLabel roleLabel = createStyledLabel("Login as:");
        loginSection.add(roleLabel, loginGbc);
        
        loginGbc.gridx = 1;
        String[] roles = {"👑 Admin", "👨‍🏫 Teacher", "🎓 Student"};
        roleCombo = new JComboBox<>(roles);
        roleCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        roleCombo.setBackground(new Color(255, 255, 255, 240));
        roleCombo.setForeground(new Color(50, 50, 50));
        roleCombo.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        roleCombo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginSection.add(roleCombo, loginGbc);
        
        cardPanel.add(loginSection, cardGbc);
        
        // Login Button
        cardGbc.gridy = 5;
        loginButton = createStyledButton("LOGIN", new Color(46, 204, 113));
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setPreferredSize(new Dimension(200, 45));
        loginButton.setEnabled(false);
        loginButton.addActionListener(e -> handleLogin());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(loginButton);
        cardPanel.add(buttonPanel, cardGbc);
        
        // Status
        cardGbc.gridy = 6;
        statusLabel = new JLabel("⚫ Connecting to server...");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        statusLabel.setForeground(new Color(255, 193, 7));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        cardPanel.add(statusLabel, cardGbc);
        
        // Add enter key listener for login
        Action loginAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (loginButton.isEnabled()) {
                    handleLogin();
                }
            }
        };
        
        usernameField.addActionListener(loginAction);
        passwordField.addActionListener(loginAction);
        
        // Center the card panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(cardPanel, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void connectToServer() {
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                try {
                    String serverIp = "localhost";
                    int portNum = 1099;
                    
                    String authUrl = String.format("rmi://%s:%d/AuthService", serverIp, portNum);
                    String studentUrl = String.format("rmi://%s:%d/StudentService", serverIp, portNum);
                    String teacherUrl = String.format("rmi://%s:%d/TeacherService", serverIp, portNum);
                    String attendanceUrl = String.format("rmi://%s:%d/AttendanceService", serverIp, portNum);
                    String gradeUrl = String.format("rmi://%s:%d/GradeService", serverIp, portNum);
                    String courseUrl = String.format("rmi://%s:%d/CourseService", serverIp, portNum);
                    
                    authService = (AuthService) Naming.lookup(authUrl);
                    studentService = (StudentService) Naming.lookup(studentUrl);
                    teacherService = (TeacherService) Naming.lookup(teacherUrl);
                    attendanceService = (AttendanceService) Naming.lookup(attendanceUrl);
                    gradeService = (GradeService) Naming.lookup(gradeUrl);
                    
                    try {
                        courseService = (CourseService) Naming.lookup(courseUrl);
                    } catch (Exception e) {
                        System.out.println("CourseService not available");
                    }
                    
                    return true;
                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }
            }
            
            @Override
            protected void done() {
                try {
                    if (get()) {
                        isConnected = true;
                        loginButton.setEnabled(true);
                        statusLabel.setText("✅ Connected to server");
                        statusLabel.setForeground(new Color(46, 204, 113));
                        
                        parent.setServices(authService, studentService, teacherService, 
                                         attendanceService, gradeService, courseService);
                    } else {
                        isConnected = false;
                        loginButton.setEnabled(false);
                        statusLabel.setText("❌ Failed to connect to server");
                        statusLabel.setForeground(new Color(231, 76, 60));
                        
                        JOptionPane.showMessageDialog(loginpanel.this, 
                            "Failed to connect to server!\nPlease make sure the RMI server is running.", 
                            "Connection Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    isConnected = false;
                    loginButton.setEnabled(false);
                    statusLabel.setText("❌ Connection error");
                    statusLabel.setForeground(new Color(231, 76, 60));
                }
            }
        };
        worker.execute();
    }
    
    private JPanel createStyledPanel(String title) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 80), 1),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(200, 200, 200)
            ),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        return panel;
    }
    
    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(new Color(220, 220, 220));
        return label;
    }
    
    private JTextField createStyledTextField(String text, int columns) {
        JTextField field = new JTextField(text, columns);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(new Color(255, 255, 255, 240));
        field.setForeground(new Color(50, 50, 50));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setCaretColor(new Color(52, 152, 219));
        return field;
    }
    
    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(new Color(255, 255, 255, 240));
        field.setForeground(new Color(50, 50, 50));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setCaretColor(new Color(52, 152, 219));
        return field;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(bgColor.brighter());
                } else {
                    g2d.setColor(bgColor);
                }
                
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2d.dispose();
                
                super.paintComponent(g);
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String roleWithIcon = roleCombo.getSelectedItem().toString();
        String role = roleWithIcon.replace("👑 ", "").replace("👨‍🏫 ", "").replace("🎓 ", "");
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password!", 
                    "Login Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!isConnected || authService == null) {
            JOptionPane.showMessageDialog(this, "Not connected to server!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        loginButton.setText("Logging in...");
        loginButton.setEnabled(false);
        
        SwingWorker<user, Void> worker = new SwingWorker<user, Void>() {
            @Override
            protected user doInBackground() throws Exception {
                return authService.login(username, password);
            }
            
            @Override
            protected void done() {
                loginButton.setText("LOGIN");
                loginButton.setEnabled(true);
                
                try {
                    user user = get();
                    if (user != null && user.getRole().equalsIgnoreCase(role)) {
                        parent.setCurrentUser(user);
                        parent.showDashboard(role, user);
                    } else {
                        JOptionPane.showMessageDialog(loginpanel.this, 
                            "❌ Invalid credentials or role mismatch!\nPlease check your username, password, and role.", 
                            "Login Failed", JOptionPane.ERROR_MESSAGE);
                        passwordField.setText("");
                        passwordField.requestFocus();
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(loginpanel.this, 
                        "Login error: " + e.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                }
            }
        };
        
        worker.execute();
    }
}