# College Management System - Windows PowerShell Setup Script
# This script creates the entire project structure and files.

Write-Host "Creating Project Structure..." -ForegroundColor Cyan

# 1. Create Directories
New-Item -ItemType Directory -Path "src/backend", "src/frontend", "src/models", "sql", "lib", "bin" -Force

# 2. Create schema.sql
$sqlContent = @"
CREATE DATABASE IF NOT EXISTS College_database;
USE College_database;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role ENUM('Admin', 'Faculty', 'Student', 'HOD') NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    contact VARCHAR(15),
    email VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS departments (
    dept_id INT AUTO_INCREMENT PRIMARY KEY,
    dept_name VARCHAR(100) UNIQUE NOT NULL,
    hod_id INT,
    FOREIGN KEY (hod_id) REFERENCES users(id) ON DELETE SET NULL
);

INSERT IGNORE INTO users (username, password, role, full_name) 
VALUES ('surya_ind_admin', 'surya@1234', 'Admin', 'Admin Head');
"@
$sqlContent | Out-File -FilePath "sql/schema.sql" -Encoding utf8

# 3. Create DBConnection.java
$dbConnContent = @"
package backend;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/College_database";
    private static final String USER = "root";
    private static final String PASSWORD = "@paraspatil7777777";

    public static Connection getConnection() {
        Connection connection = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Database Connection Failed!");
            e.printStackTrace();
        }
        return connection;
    }
}
"@
$dbConnContent | Out-File -FilePath "src/backend/DBConnection.java" -Encoding utf8

# 4. Create LoginFrame.java
$loginFrameContent = @"
package frontend;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import backend.DBConnection;

public class LoginFrame extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private JComboBox<String> roleCombo;

    public LoginFrame() {
        setTitle("🏫 CMS - Login");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(41, 128, 185), 0, getHeight(), new Color(109, 213, 250));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(null);

        JLabel header = new JLabel("College Management", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 28));
        header.setForeground(Color.WHITE);
        header.setBounds(0, 50, 450, 40);
        mainPanel.add(header);

        int startY = 160;
        int spacing = 70;

        JLabel userLabel = new JLabel("Username");
        userLabel.setForeground(Color.WHITE);
        userLabel.setBounds(75, startY, 300, 20);
        mainPanel.add(userLabel);
        userField = new JTextField();
        userField.setBounds(75, startY + 25, 300, 35);
        mainPanel.add(userField);

        JLabel passLabel = new JLabel("Password");
        passLabel.setForeground(Color.WHITE);
        passLabel.setBounds(75, startY + spacing, 300, 20);
        mainPanel.add(passLabel);
        passField = new JPasswordField();
        passField.setBounds(75, startY + spacing + 25, 300, 35);
        mainPanel.add(passField);

        JLabel roleLabel = new JLabel("Login As");
        roleLabel.setForeground(Color.WHITE);
        roleLabel.setBounds(75, startY + (spacing * 2), 300, 20);
        mainPanel.add(roleLabel);
        String[] roles = {"Admin", "Faculty", "Student", "HOD"};
        roleCombo = new JComboBox<>(roles);
        roleCombo.setBounds(75, startY + (spacing * 2) + 25, 300, 35);
        mainPanel.add(roleCombo);

        JButton loginBtn = new JButton("LOGIN");
        loginBtn.setBounds(75, 410, 300, 45);
        loginBtn.setBackground(new Color(46, 204, 113));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginBtn.addActionListener(e -> handleLogin());
        mainPanel.add(loginBtn);

        add(mainPanel);
    }

    private void handleLogin() {
        String username = userField.getText();
        String password = new String(passField.getPassword());
        String role = (String) roleCombo.getSelectedItem();
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE username=? AND password=? AND role=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, role);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                this.dispose();
                if (role.equals("Admin")) new AdminDashboard(username).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }
}
"@
$loginFrameContent | Out-File -FilePath "src/frontend/LoginFrame.java" -Encoding utf8

# 5. Create AdminDashboard.java
$adminDashContent = @"
package frontend;
import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {
    public AdminDashboard(String adminName) {
        setTitle("Admin Dashboard - CMS");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(250, getHeight()));
        sidebar.setBackground(new Color(44, 62, 80));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("CMS ADMIN", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logo.setForeground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
        sidebar.add(logo);

        String[] menuItems = {"User Management", "Departments", "Admissions", "Fees", "Hostel", "Logout"};
        for (String item : menuItems) {
            JButton btn = new JButton(item);
            btn.setMaximumSize(new Dimension(250, 50));
            btn.setBackground(new Color(44, 62, 80));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            if (item.equals("Logout")) btn.addActionListener(e -> { this.dispose(); new LoginFrame().setVisible(true); });
            sidebar.add(btn);
        }
        add(sidebar, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout());
        JLabel welcome = new JLabel(" Welcome, " + adminName);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcome.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        content.add(welcome, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
    }
}
"@
$adminDashContent | Out-File -FilePath "src/frontend/AdminDashboard.java" -Encoding utf8

# 6. Create Main.java
$mainContent = @"
import frontend.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> { new LoginFrame().setVisible(true); });
    }
}
"@
$mainContent | Out-File -FilePath "src/Main.java" -Encoding utf8

Write-Host "Project Setup Complete!" -ForegroundColor Green
Write-Host "Database Name: College_database" -ForegroundColor Yellow
Write-Host "Admin User: surya_ind_admin / surya@1234" -ForegroundColor Yellow
