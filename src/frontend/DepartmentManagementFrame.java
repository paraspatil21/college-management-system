package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import backend.DBConnection;

public class DepartmentManagementFrame extends JFrame {
    private JTable deptTable;
    private DefaultTableModel tableModel;
    private JTextField deptNameField, idField;
    private JComboBox<String> hodCombo;
    private ArrayList<Integer> hodIds = new ArrayList<>();

    public DepartmentManagementFrame() {
        setTitle("Department Management - CMS Admin");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(60, 63, 65));
        JLabel headerLabel = new JLabel("MANAGE DEPARTMENTS");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(350, 600));
        formPanel.setBorder(BorderFactory.createTitledBorder("Dept Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(10, 15, 10, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("Dept ID (Read Only):"), g);
        idField = new JTextField();
        idField.setEditable(false);
        g.gridy = row++;
        formPanel.add(idField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Department Name:"), g);
        deptNameField = new JTextField();
        g.gridy = row++;
        formPanel.add(deptNameField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Select HOD:"), g);
        hodCombo = new JComboBox<>();
        g.gridy = row++;
        formPanel.add(hodCombo, g);

        // Updated Button Panel: Only Submit, Delete, Clear, Back
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> submitData());
        deleteBtn.addActionListener(e -> deleteDepartment());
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

        tableModel = new DefaultTableModel(new String[] { "ID", "Dept Name", "HOD Name" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        deptTable = new JTable(tableModel);
        deptTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && deptTable.getSelectedRow() != -1)
                fillFields();
        });
        add(new JScrollPane(deptTable), BorderLayout.CENTER);

        loadHODs();
        loadDepartments();
    }

    private void fillFields() {
        int r = deptTable.getSelectedRow();
        if (r == -1)
            return;
        idField.setText(tableModel.getValueAt(r, 0).toString());
        deptNameField.setText(tableModel.getValueAt(r, 1).toString());
        String hod = tableModel.getValueAt(r, 2) != null ? tableModel.getValueAt(r, 2).toString() : "-- Select HOD --";
        hodCombo.setSelectedItem(hod);
    }

    private void clearFields() {
        idField.setText("");
        deptNameField.setText("");
        hodCombo.setSelectedIndex(0);
        deptTable.clearSelection();
    }

    private void loadHODs() {
        hodCombo.removeAllItems();
        hodIds.clear();
        hodCombo.addItem("-- Select HOD --");
        hodIds.add(-1);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT id, full_name FROM users WHERE role IN ('HOD', 'Faculty')")) {
            while (rs.next()) {
                hodCombo.addItem(rs.getString("full_name"));
                hodIds.add(rs.getInt("id"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadDepartments() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                        "SELECT d.dept_id, d.dept_name, u.full_name as hod_name FROM departments d LEFT JOIN users u ON d.hod_id = u.id")) {
            while (rs.next()) {
                tableModel.addRow(
                        new Object[] { rs.getInt("dept_id"), rs.getString("dept_name"), rs.getString("hod_name") });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void submitData() {
        if (deptNameField.getText().isEmpty() || hodCombo.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Department Name and HOD are required!");
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            if (idField.getText().isEmpty()) {
                // INSERT
                String sql = "INSERT INTO departments (dept_name, hod_id) VALUES (?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, deptNameField.getText());
                pstmt.setInt(2, hodIds.get(hodCombo.getSelectedIndex()));
                pstmt.executeUpdate();
            } else {
                // UPDATE
                String sql = "UPDATE departments SET dept_name=?, hod_id=? WHERE dept_id=?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, deptNameField.getText());
                pstmt.setInt(2, hodIds.get(hodCombo.getSelectedIndex()));
                pstmt.setInt(3, Integer.parseInt(idField.getText()));
                pstmt.executeUpdate();
            }
            loadDepartments();
            clearFields();
            JOptionPane.showMessageDialog(this, "Department Saved!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteDepartment() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a department from the list to delete!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this department?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("DELETE FROM departments WHERE dept_id=?");
            pstmt.setInt(1, Integer.parseInt(idField.getText()));
            pstmt.executeUpdate();
            loadDepartments();
            clearFields();
            JOptionPane.showMessageDialog(this, "Department Deleted!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
