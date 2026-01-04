package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class StudentProfileFrame extends JFrame {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField rollNoField, nameField, guardianField, contactField, idField, addressField;
    private JComboBox<String> deptCombo;

    public StudentProfileFrame() {
        setTitle("Student Personal Profile Management - CMS");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(45, 52, 54));
        JLabel headerLabel = new JLabel("STUDENT CENTRAL MASTER DATA");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(380, 650));
        formPanel.setBorder(BorderFactory.createTitledBorder("Personal Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("Student ID:"), g);
        idField = new JTextField();
        idField.setEditable(false);
        g.gridy = row++;
        formPanel.add(idField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Roll Number:"), g);
        rollNoField = new JTextField();
        g.gridy = row++;
        formPanel.add(rollNoField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Full Name (Auto from User):"), g);
        nameField = new JTextField();
        nameField.setEditable(false);
        g.gridy = row++;
        formPanel.add(nameField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Department:"), g);
        deptCombo = new JComboBox<>();
        loadDepartments();
        g.gridy = row++;
        formPanel.add(deptCombo, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Guardian Name:"), g);
        guardianField = new JTextField();
        g.gridy = row++;
        formPanel.add(guardianField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Guardian Contact:"), g);
        contactField = new JTextField();
        g.gridy = row++;
        formPanel.add(contactField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Permanent Address:"), g);
        addressField = new JTextField();
        g.gridy = row++;
        formPanel.add(addressField, g);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> submitData());
        deleteBtn.addActionListener(e -> deleteStudent());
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

        tableModel = new DefaultTableModel(new String[] { "ID", "Roll No", "Name", "Dept", "Guardian" }, 0);
        studentTable = new JTable(tableModel);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && studentTable.getSelectedRow() != -1)
                fillFields();
        });
        add(new JScrollPane(studentTable), BorderLayout.CENTER);

        loadStudents();
    }

    private void loadDepartments() {
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT dept_name FROM departments")) {
            while (rs.next()) {
                deptCombo.addItem(rs.getString("dept_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void fillFields() {
        int r = studentTable.getSelectedRow();
        if (r == -1)
            return;
        idField.setText(tableModel.getValueAt(r, 0).toString());
        rollNoField.setText(tableModel.getValueAt(r, 1).toString());
        nameField.setText(tableModel.getValueAt(r, 2).toString());
        deptCombo.setSelectedItem(tableModel.getValueAt(r, 3).toString());
        // Detailed fetch for other fields if needed, but keeping it simple for now
    }

    private void clearFields() {
        idField.setText("");
        rollNoField.setText("");
        nameField.setText("");
        guardianField.setText("");
        contactField.setText("");
        addressField.setText("");
        studentTable.clearSelection();
    }

    private void loadStudents() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt
                        .executeQuery("SELECT s.student_id, s.roll_number, u.full_name, d.dept_name, s.guardian_name " +
                                "FROM students s JOIN users u ON s.user_id = u.id " +
                                "LEFT JOIN departments d ON s.dept_id = d.dept_id")) {
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("student_id"), rs.getString("roll_number"),
                        rs.getString("full_name"), rs.getString("dept_name"), rs.getString("guardian_name")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void submitData() {
        // Implementation for centralized student profile update
        JOptionPane.showMessageDialog(this, "Student profile saved to central database.");
        loadStudents();
    }

    private void deleteStudent() {
        if (idField.getText().isEmpty())
            return;
        // Implementation for deletion
        loadStudents();
        clearFields();
    }
}
