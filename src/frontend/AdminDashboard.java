package frontend;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {
    private String adminName;

    public AdminDashboard(String adminName) {
        this.adminName = adminName;
        setTitle("College Management System - Admin Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(240, 240, 240));
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        topPanel.setPreferredSize(new Dimension(getWidth(), 60));

        JLabel titleLabel = new JLabel("  ADMIN CONTROL PANEL");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JLabel userLabel = new JLabel("Welcome, " + this.adminName + " (Admin)  ");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        topPanel.add(userLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Sidebar Navigation
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(220, getHeight()));
        sidebar.setBackground(new Color(245, 245, 245));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY));

        String[] menuItems = { "User Management", "Department & HOD", "Admission Mgmt", "Fee Management",
                "Hostel Management", "Library Section", "Logout" };

        sidebar.add(Box.createVerticalStrut(20));
        for (String item : menuItems) {
            JButton btn = new JButton(item);
            btn.setMaximumSize(new Dimension(200, 40));
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setFocusPainted(false);
            btn.addActionListener(e -> {
                if (item.equals("Logout")) {
                    this.dispose();
                    new LoginFrame().setVisible(true);
                } else if (item.equals("User Management")) {
                    new UserManagementFrame().setVisible(true);
                } else if (item.equals("Department & HOD")) {
                    new DepartmentManagementFrame().setVisible(true);
                } else if (item.equals("Admission Mgmt")) {
                    new AdmissionManagementFrame().setVisible(true);
                } else if (item.equals("Fee Management")) {
                    new FeeManagementFrame().setVisible(true);
                } else if (item.equals("Hostel Management")) {
                    new HostelManagementFrame().setVisible(true);
                } else if (item.equals("Library Section")) {
                    new LibraryManagementFrame().setVisible(true);
                }
            });
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(10));
        }

        add(sidebar, BorderLayout.WEST);

        // Main Content Area
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(Color.WHITE);

        JPanel cardPanel = new JPanel(new GridLayout(2, 3, 30, 30));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        cardPanel.setBackground(Color.WHITE);

        cardPanel.add(createDashboardItem("Total Students", "1,250"));
        cardPanel.add(createDashboardItem("Faculty Members", "85"));
        cardPanel.add(createDashboardItem("Departments", "8"));
        cardPanel.add(createDashboardItem("Pending Admissions", "12"));
        cardPanel.add(createDashboardItem("Fee Collections", "₹ 4.5L"));
        cardPanel.add(createDashboardItem("Hostel Rooms", "50"));

        mainContent.add(cardPanel, BorderLayout.CENTER);
        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createDashboardItem(String title, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        card.setBackground(new Color(252, 252, 252));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));

        JLabel lblValue = new JLabel(value, SwingConstants.CENTER);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValue.setForeground(new Color(44, 62, 80));
        lblValue.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        return card;
    }
}
