package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class FeeStructureFrame extends JFrame {
    private JTable structureTable;
    private DefaultTableModel tableModel;
    private JTextField feeField, semField, idField;
    private JComboBox<String> courseCombo;

    public FeeStructureFrame() {
        setTitle("Fee Structure Configuration - Module 10");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(45, 52, 54));
        JLabel headerLabel = new JLabel("COURSE-WISE FEE MASTER SETUP");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(350, 600));
        formPanel.setBorder(BorderFactory.createTitledBorder("Structure Entry"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("ID:"), g);
        idField = new JTextField();
        idField.setEditable(false);
        g.gridy = row++;
        formPanel.add(idField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Select Course:"), g);
        courseCombo = new JComboBox<>();
        loadCourses();
        g.gridy = row++;
        formPanel.add(courseCombo, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Semester:"), g);
        semField = new JTextField();
        g.gridy = row++;
        formPanel.add(semField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Total Fee Amount:"), g);
        feeField = new JTextField();
        g.gridy = row++;
        formPanel.add(feeField, g);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> saveStructure());
        btnPanel.add(submitBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(backBtn);

        g.gridy = row++;
        g.insets = new Insets(20, 15, 10, 15);
        formPanel.add(btnPanel, g);
        add(formPanel, BorderLayout.WEST);

        tableModel = new DefaultTableModel(new String[] { "ID", "Course", "Sem", "Total Fee" }, 0);
        structureTable = new JTable(tableModel);
        add(new JScrollPane(structureTable), BorderLayout.CENTER);

        loadStructures();
    }

    private void loadCourses() {
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT course_name FROM courses")) {
            while (rs.next())
                courseCombo.addItem(rs.getString("course_name"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadStructures() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT f.structure_id, c.course_name, f.semester, f.total_fee " +
                        "FROM fee_structures f JOIN courses c ON f.course_id = c.course_id")) {
            while (rs.next()) {
                tableModel.addRow(new Object[] { rs.getInt("structure_id"), rs.getString("course_name"),
                        rs.getInt("semester"), rs.getBigDecimal("total_fee") });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void saveStructure() {
        try (Connection conn = DBConnection.getConnection()) {
            int courseId = -1;
            PreparedStatement pst = conn.prepareStatement("SELECT course_id FROM courses WHERE course_name = ?");
            pst.setString(1, (String) courseCombo.getSelectedItem());
            ResultSet rs = pst.executeQuery();
            if (rs.next())
                courseId = rs.getInt("course_id");

            String sql = "INSERT INTO fee_structures (course_id, semester, total_fee) VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE total_fee = VALUES(total_fee)";
            PreparedStatement p = conn.prepareStatement(sql);
            p.setInt(1, courseId);
            p.setInt(2, Integer.parseInt(semField.getText()));
            p.setDouble(3, Double.parseDouble(feeField.getText()));
            p.executeUpdate();
            loadStructures();
            JOptionPane.showMessageDialog(this, "Fee Structure Saved!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}
