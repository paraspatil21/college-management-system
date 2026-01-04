package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class AdmissionManagementFrame extends JFrame {
    private JTable requestTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, emailField, contactField, courseField, idField;
    private JComboBox<String> statusCombo;
    private JCheckBox docVerified;

    public AdmissionManagementFrame() {
        setTitle("Admission Lifecycle Management - CMS");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(45, 52, 54));
        JLabel headerLabel = new JLabel("STUDENT ADMISSION PIPELINE");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(380, 650));
        formPanel.setBorder(BorderFactory.createTitledBorder("Application Processing"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("Request ID:"), g);
        idField = new JTextField();
        idField.setEditable(false);
        g.gridy = row++;
        formPanel.add(idField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Full Name:"), g);
        nameField = new JTextField();
        g.gridy = row++;
        formPanel.add(nameField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Email Address:"), g);
        emailField = new JTextField();
        g.gridy = row++;
        formPanel.add(emailField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Contact Number:"), g);
        contactField = new JTextField();
        g.gridy = row++;
        formPanel.add(contactField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Interested Course:"), g);
        courseField = new JTextField();
        g.gridy = row++;
        formPanel.add(courseField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Verification Status:"), g);
        docVerified = new JCheckBox("Documents Verified");
        g.gridy = row++;
        formPanel.add(docVerified, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Admission Status:"), g);
        statusCombo = new JComboBox<>(new String[] { "Pending", "Approved", "Rejected" });
        g.gridy = row++;
        formPanel.add(statusCombo, g);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> finalizeAdmission());
        deleteBtn.addActionListener(e -> deleteRequest());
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

        tableModel = new DefaultTableModel(new String[] { "ID", "Name", "Course", "Status", "Docs" }, 0);
        requestTable = new JTable(tableModel);
        requestTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && requestTable.getSelectedRow() != -1)
                fillFields();
        });
        add(new JScrollPane(requestTable), BorderLayout.CENTER);

        loadRequests();
    }

    private void fillFields() {
        int r = requestTable.getSelectedRow();
        if (r == -1)
            return;
        idField.setText(tableModel.getValueAt(r, 0).toString());
        nameField.setText(tableModel.getValueAt(r, 1).toString());
        courseField.setText(tableModel.getValueAt(r, 2).toString());
        statusCombo.setSelectedItem(tableModel.getValueAt(r, 3).toString());
        docVerified.setSelected(tableModel.getValueAt(r, 4).toString().equals("Yes"));
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        contactField.setText("");
        courseField.setText("");
        statusCombo.setSelectedIndex(0);
        docVerified.setSelected(false);
        requestTable.clearSelection();
    }

    private void loadRequests() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM admission_requests")) {
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getInt("request_id"), rs.getString("full_name"),
                        rs.getString("course_applying"), rs.getString("status"),
                        rs.getBoolean("documents_verified") ? "Yes" : "No"
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void finalizeAdmission() {
        if (nameField.getText().isEmpty())
            return;
        String status = (String) statusCombo.getSelectedItem();
        boolean verified = docVerified.isSelected();
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (idField.getText().isEmpty()) {
                // INSERT Request
                String sql = "INSERT INTO admission_requests (full_name, email, contact, course_applying, documents_verified, status, application_date) VALUES (?, ?, ?, ?, ?, ?, CURDATE())";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, nameField.getText());
                pstmt.setString(2, emailField.getText());
                pstmt.setString(3, contactField.getText());
                pstmt.setString(4, courseField.getText());
                pstmt.setBoolean(5, verified);
                pstmt.setString(6, status);
                pstmt.executeUpdate();
            } else {
                // UPDATE Request
                String sql = "UPDATE admission_requests SET full_name=?, email=?, contact=?, course_applying=?, documents_verified=?, status=? WHERE request_id=?";
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                pstmt.setString(1, nameField.getText());
                pstmt.setString(2, emailField.getText());
                pstmt.setString(3, contactField.getText());
                pstmt.setString(4, courseField.getText());
                pstmt.setBoolean(5, verified);
                pstmt.setString(6, status);
                pstmt.setInt(7, Integer.parseInt(idField.getText()));
                pstmt.executeUpdate();

                // AUTOMATIC ENROLLMENT LOGIC
                if ("Approved".equals(status) && verified) {
                    processEnrollment(conn, nameField.getText(), emailField.getText(), contactField.getText(),
                            idField.getText());
                }
            }
            conn.commit();
            loadRequests();
            clearFields();
            JOptionPane.showMessageDialog(this, "Application Processed Successfully!");
        } catch (Exception e) {
            if (conn != null)
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                }
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void processEnrollment(Connection conn, String name, String email, String contact, String requestId)
            throws SQLException {
        // 1. Check if already enrolled to avoid duplicates
        String checkSql = "SELECT student_id FROM students WHERE roll_number = ?";
        String rollNo = "STU-" + requestId;
        PreparedStatement checkPst = conn.prepareStatement(checkSql);
        checkPst.setString(1, rollNo);
        if (checkPst.executeQuery().next())
            return; // Already enrolled

        // 2. Create User account
        String userSql = "INSERT INTO users (username, password, role, full_name, email, contact) VALUES (?, ?, 'Student', ?, ?, ?)";
        PreparedStatement upst = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
        upst.setString(1, name.toLowerCase().replace(" ", "") + requestId);
        upst.setString(2, "student123"); // Default password
        upst.setString(3, name);
        upst.setString(4, email);
        upst.setString(5, contact);
        upst.executeUpdate();

        ResultSet rs = upst.getGeneratedKeys();
        if (rs.next()) {
            int userId = rs.getInt(1);
            // 3. Create Student record
            String studentSql = "INSERT INTO students (user_id, roll_number, current_semester) VALUES (?, ?, 1)";
            PreparedStatement spst = conn.prepareStatement(studentSql);
            spst.setInt(1, userId);
            spst.setString(2, rollNo);
            spst.executeUpdate();
        }
    }

    private void deleteRequest() {
        if (idField.getText().isEmpty())
            return;
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("DELETE FROM admission_requests WHERE request_id=?");
            pstmt.setInt(1, Integer.parseInt(idField.getText()));
            pstmt.executeUpdate();
            loadRequests();
            clearFields();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
