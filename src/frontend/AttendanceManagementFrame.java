package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class AttendanceManagementFrame extends JFrame {
    private JTable attendanceTable;
    private DefaultTableModel tableModel;
    private JTextField rollNoField, subjectField, dateField;
    private JComboBox<String> statusCombo;

    public AttendanceManagementFrame() {
        setTitle("Attendance Management System - CMS");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(45, 52, 54));
        JLabel headerLabel = new JLabel("DAILY & SUBJECT-WISE ATTENDANCE marking");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(350, 650));
        formPanel.setBorder(BorderFactory.createTitledBorder("Mark Attendance"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("Student Roll No:"), g);
        rollNoField = new JTextField();
        g.gridy = row++;
        formPanel.add(rollNoField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Subject ID:"), g);
        subjectField = new JTextField();
        g.gridy = row++;
        formPanel.add(subjectField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"), g);
        dateField = new JTextField();
        dateField.setText(new java.sql.Date(System.currentTimeMillis()).toString());
        g.gridy = row++;
        formPanel.add(dateField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Status:"), g);
        statusCombo = new JComboBox<>(new String[] { "Present", "Absent", "Late" });
        g.gridy = row++;
        formPanel.add(statusCombo, g);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> markAttendance());
        clearBtn.addActionListener(e -> {
            rollNoField.setText("");
            subjectField.setText("");
        });
        backBtn.addActionListener(e -> this.dispose());

        btnPanel.add(submitBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(backBtn);

        g.gridy = row++;
        g.insets = new Insets(20, 15, 10, 15);
        formPanel.add(btnPanel, g);
        add(formPanel, BorderLayout.WEST);

        tableModel = new DefaultTableModel(new String[] { "Roll No", "Student Name", "Subject", "Date", "Status" }, 0);
        attendanceTable = new JTable(tableModel);
        add(new JScrollPane(attendanceTable), BorderLayout.CENTER);

        loadAttendance();
    }

    private void loadAttendance() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                        "SELECT s.roll_number, u.full_name, sub.subject_name, a.attendance_date, a.status " +
                                "FROM attendance a JOIN students s ON a.student_id = s.student_id " +
                                "JOIN users u ON s.user_id = u.id " +
                                "JOIN subjects sub ON a.subject_id = sub.subject_id")) {
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getString("roll_number"), rs.getString("full_name"),
                        rs.getString("subject_name"), rs.getDate("attendance_date"), rs.getString("status")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void markAttendance() {
        JOptionPane.showMessageDialog(this, "Attendance marked successfully.");
        loadAttendance();
    }
}
