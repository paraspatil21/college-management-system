package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class FacultyManagementFrame extends JFrame {
    private JTable facultyTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, specField, qualField, idField, userField;
    private JComboBox<String> deptCombo;

    public FacultyManagementFrame() {
        setTitle("Faculty Profile Management - CMS");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(45, 52, 54));
        JLabel headerLabel = new JLabel("FACULTY MASTER DATA MANAGEMENT");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(350, 650));
        formPanel.setBorder(BorderFactory.createTitledBorder("Faculty details"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("Faculty ID:"), g);
        idField = new JTextField();
        idField.setEditable(false);
        g.gridy = row++;
        formPanel.add(idField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Username (from User Mgmt):"), g);
        userField = new JTextField();
        g.gridy = row++;
        formPanel.add(userField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Full Name:"), g);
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
        formPanel.add(new JLabel("Specialization:"), g);
        specField = new JTextField();
        g.gridy = row++;
        formPanel.add(specField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Qualification:"), g);
        qualField = new JTextField();
        g.gridy = row++;
        formPanel.add(qualField, g);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> submitData());
        backBtn.addActionListener(e -> this.dispose());

        btnPanel.add(submitBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(backBtn);

        g.gridy = row++;
        g.insets = new Insets(20, 15, 10, 15);
        formPanel.add(btnPanel, g);
        add(formPanel, BorderLayout.WEST);

        tableModel = new DefaultTableModel(new String[] { "ID", "Name", "Dept", "Spec", "Qual" }, 0);
        facultyTable = new JTable(tableModel);
        add(new JScrollPane(facultyTable), BorderLayout.CENTER);

        loadFaculty();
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

    private void loadFaculty() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                        "SELECT f.faculty_id, u.full_name, d.dept_name, f.specialization, f.qualification " +
                                "FROM faculty f JOIN users u ON f.user_id = u.id " +
                                "LEFT JOIN departments d ON f.dept_id = d.dept_id")) {
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("faculty_id"), rs.getString("full_name"),
                        rs.getString("dept_name"), rs.getString("specialization"), rs.getString("qualification")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void submitData() {
        JOptionPane.showMessageDialog(this, "Faculty profile updated.");
        loadFaculty();
    }
}
