package frontend;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class AdminDashboard extends JFrame {
    private JPanel contentArea;

    public AdminDashboard() {
        this("Admin");
    }

    public AdminDashboard(String username) {
        setTitle("CMS INTEGRATED ERP v2.0 - [" + username + "]");
        setSize(1350, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(45, 52, 54));
        header.setPreferredSize(new Dimension(1300, 60));

        JLabel title = new JLabel("  COLLEGE MANAGEMENT SYSTEM (MODULAR ERP)");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.add(title, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout System");
        logoutBtn.setBackground(new Color(214, 48, 49));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        header.add(logoutBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // LEFT SIDE DRAWER (NAV PANEL)
        JPanel drawer = new JPanel();
        drawer.setLayout(new BoxLayout(drawer, BoxLayout.Y_AXIS));
        drawer.setBackground(new Color(230, 230, 230));
        drawer.setPreferredSize(new Dimension(300, 850));
        drawer.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY));

        JLabel navTitle = new JLabel("  INTEGRATED MODULES");
        navTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        navTitle.setPreferredSize(new Dimension(300, 40));
        navTitle.setMaximumSize(new Dimension(300, 40));
        drawer.add(Box.createRigidArea(new Dimension(0, 15)));
        drawer.add(navTitle);
        drawer.add(Box.createRigidArea(new Dimension(0, 15)));

        // Modules List in Drawer (Modules 1 - 12)
        addNavButton(drawer, "1. User & Stakeholder", "👥", e -> new UserManagementFrame().setVisible(true));
        addNavButton(drawer, "2. Student Admission", "📝", e -> new AdmissionManagementFrame().setVisible(true));
        addNavButton(drawer, "3. Student Profiles", "🆔", e -> new StudentProfileFrame().setVisible(true));
        addNavButton(drawer, "4. Academic Records", "📊", e -> new AcademicRecordsFrame().setVisible(true));
        addNavButton(drawer, "5. Attendance System", "📅", e -> new AttendanceManagementFrame().setVisible(true));
        addNavButton(drawer, "6. Faculty Profiles", "👩‍🏫", e -> new FacultyManagementFrame().setVisible(true));
        addNavButton(drawer, "7. Faculty Terminal", "💻", e -> showPlaceholder("7. Faculty Terminal Operations"));
        addNavButton(drawer, "8. Course & Subjects", "📚", e -> new CourseSubjectFrame().setVisible(true));
        addNavButton(drawer, "9. Library Management", "📖", e -> new LibraryManagementFrame().setVisible(true));
        addNavButton(drawer, "10. Fee Structure", "⚙️", e -> new FeeStructureFrame().setVisible(true));
        addNavButton(drawer, "11. Student Payments", "💳", e -> new FeeManagementFrame().setVisible(true));
        addNavButton(drawer, "12. Hostel & Rooms", "🏠", e -> new HostelManagementFrame().setVisible(true));

        add(new JScrollPane(drawer), BorderLayout.WEST);

        // CENTRAL CONTENT AREA
        contentArea = new JPanel(new GridBagLayout());
        contentArea.setBackground(Color.WHITE);
        JLabel welcomeLabel = new JLabel(
                "<html><center>Welcome to the Integrated Modular CMS<br><br><font size='4'>Source of truth for all modules is the <b>Admission Lifecycle</b></font></center></html>");
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        welcomeLabel.setForeground(Color.GRAY);
        contentArea.add(welcomeLabel);

        add(contentArea, BorderLayout.CENTER);
    }

    private void addNavButton(JPanel panel, String title, String icon, ActionListener action) {
        JButton btn = new JButton("  " + icon + "    " + title);
        btn.setMaximumSize(new Dimension(300, 50));
        btn.setPreferredSize(new Dimension(300, 50));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBackground(new Color(230, 230, 230));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        btn.setFocusPainted(false);

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(210, 210, 210));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(230, 230, 230));
            }
        });

        btn.addActionListener(action);
        panel.add(btn);
    }

    private void showPlaceholder(String module) {
        JOptionPane.showMessageDialog(this, module + " is currently integrating synchronized faculty tasks.");
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        SwingUtilities.invokeLater(() -> new AdminDashboard().setVisible(true));
    }
}
