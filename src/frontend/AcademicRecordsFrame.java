package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class AcademicRecordsFrame extends JFrame {
    private JTable recordTable;
    private DefaultTableModel tableModel;
    private JTextField rollNoField, subjectField, marksField, idField, semField;

    public AcademicRecordsFrame() {
        setTitle("Student Academic Records - CMS");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(45, 52, 54));
        JLabel headerLabel = new JLabel("ACADEMIC PERFORMANCE TRACKING");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(350, 650));
        formPanel.setBorder(BorderFactory.createTitledBorder("Marks Entry"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("Record ID:"), g);
        idField = new JTextField();
        idField.setEditable(false);
        g.gridy = row++;
        formPanel.add(idField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Student Roll No:"), g);
        rollNoField = new JTextField();
        g.gridy = row++;
        formPanel.add(rollNoField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Subject ID/Code:"), g);
        subjectField = new JTextField();
        g.gridy = row++;
        formPanel.add(subjectField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Semester:"), g);
        semField = new JTextField();
        g.gridy = row++;
        formPanel.add(semField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Marks Obtained:"), g);
        marksField = new JTextField();
        g.gridy = row++;
        formPanel.add(marksField, g);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> submitData());
        deleteBtn.addActionListener(e -> deleteRecord());
        clearBtn.addActionListener(e -> clearFields());
        backBtn.addActionListener(e -> this.dispose());

        btnPanel.add(submitBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(backBtn);

        g.gridy = row++;
        g.insets = new Insets(20, 15, 10, 15);
        formPanel.add(btnPanel, g);
        add(formPanel, BorderLayout.WEST);

        tableModel = new DefaultTableModel(new String[] { "ID", "Roll No", "Subject", "Sem", "Marks", "Grade" }, 0);
        recordTable = new JTable(tableModel);
        add(new JScrollPane(recordTable), BorderLayout.CENTER);

        loadRecords();
    }

    private void loadRecords() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                        "SELECT ar.record_id, s.roll_number, sub.subject_name, ar.semester, ar.marks_obtained, ar.grade "
                                +
                                "FROM academic_records ar JOIN students s ON ar.student_id = s.student_id " +
                                "JOIN subjects sub ON ar.subject_id = sub.subject_id")) {
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("record_id"), rs.getString("roll_number"),
                        rs.getString("subject_name"), rs.getInt("semester"),
                        rs.getBigDecimal("marks_obtained"), rs.getString("grade")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void submitData() {
        JOptionPane.showMessageDialog(this, "Academic record submitted.");
        loadRecords();
    }

    private void deleteRecord() {
        loadRecords();
    }

    private void clearFields() {
        idField.setText("");
        rollNoField.setText("");
        subjectField.setText("");
        semField.setText("");
        marksField.setText("");
        recordTable.clearSelection();
    }
}
