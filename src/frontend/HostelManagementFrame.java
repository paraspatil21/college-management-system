package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class HostelManagementFrame extends JFrame {
    private JTable inventoryTable, allocationTable;
    private DefaultTableModel inventoryModel, allocationModel;
    private JTextField roomNoField, rollNoField, feeField, idField, startDateField, endDateField;
    private JComboBox<String> typeCombo;

    public HostelManagementFrame() {
        setTitle("Hostel & Student Accommodation - Module 12");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(45, 52, 54));
        JLabel headerLabel = new JLabel("HOSTEL INVENTORY & ATOMIC STUDENT ALLOCATION");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(380, 750));
        formPanel.setBorder(BorderFactory.createTitledBorder("Management Console"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 15, 5, 15);
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++;
        formPanel.add(new JLabel("Room Number:"), g);
        roomNoField = new JTextField();
        g.gridy = row++;
        formPanel.add(roomNoField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Student Roll Number:"), g);
        rollNoField = new JTextField();
        g.gridy = row++;
        formPanel.add(rollNoField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Stay Start Date (YYYY-MM-DD):"), g);
        startDateField = new JTextField(new java.sql.Date(System.currentTimeMillis()).toString());
        g.gridy = row++;
        formPanel.add(startDateField, g);

        g.gridy = row++;
        formPanel.add(new JLabel("Stay End Date (YYYY-MM-DD):"), g);
        endDateField = new JTextField();
        g.gridy = row++;
        formPanel.add(endDateField, g);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JButton submitBtn = new JButton("Submit/Allocate");
        JButton deleteBtn = new JButton("Vacate/Deallocate");
        JButton clearBtn = new JButton("Clear");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> allocateRoom());
        deleteBtn.addActionListener(e -> deallocate());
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

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        inventoryModel = new DefaultTableModel(new String[] { "Room", "Type", "Cap", "Occ", "Fee" }, 0);
        inventoryTable = new JTable(inventoryModel);
        JScrollPane rScroll = new JScrollPane(inventoryTable);
        rScroll.setBorder(BorderFactory.createTitledBorder("Hostel Room Stock"));
        centerPanel.add(rScroll);

        allocationModel = new DefaultTableModel(new String[] { "Roll No", "Student Name", "Room", "Start", "End" }, 0);
        allocationTable = new JTable(allocationModel);
        JScrollPane aScroll = new JScrollPane(allocationTable);
        aScroll.setBorder(BorderFactory.createTitledBorder("Current Resident Students"));
        centerPanel.add(aScroll);
        add(centerPanel, BorderLayout.CENTER);

        loadRooms();
        loadAllocations();
    }

    private void clearFields() {
        roomNoField.setText("");
        rollNoField.setText("");
        endDateField.setText("");
    }

    private void loadRooms() {
        inventoryModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM hostel_rooms")) {
            while (rs.next()) {
                inventoryModel.addRow(new Object[] {
                        rs.getString("room_number"), rs.getString("room_type"),
                        rs.getInt("capacity"), rs.getInt("occupancy"), rs.getBigDecimal("base_fee")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadAllocations() {
        allocationModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt
                        .executeQuery("SELECT s.roll_number, u.full_name, r.room_number, a.start_date, a.end_date " +
                                "FROM hostel_allocations a " +
                                "JOIN students s ON a.student_id = s.student_id " +
                                "JOIN users u ON s.user_id = u.id " +
                                "JOIN hostel_rooms r ON a.room_id = r.room_id WHERE a.status='Active'")) {
            while (rs.next()) {
                allocationModel.addRow(new Object[] {
                        rs.getString("roll_number"), rs.getString("full_name"),
                        rs.getString("room_number"), rs.getDate("start_date"), rs.getDate("end_date")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void allocateRoom() {
        String rollNo = rollNoField.getText();
        String roomNo = roomNoField.getText();
        if (rollNo.isEmpty() || roomNo.isEmpty())
            return;

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Find Student
            int studentId = -1;
            PreparedStatement pst1 = conn.prepareStatement("SELECT student_id FROM students WHERE roll_number = ?");
            pst1.setString(1, rollNo);
            ResultSet rs1 = pst1.executeQuery();
            if (rs1.next())
                studentId = rs1.getInt("student_id");
            if (studentId == -1) {
                JOptionPane.showMessageDialog(this, "No student data available");
                return;
            }

            // 2. Find Room
            int roomId = -1;
            PreparedStatement pst2 = conn
                    .prepareStatement("SELECT room_id, occupancy, capacity FROM hostel_rooms WHERE room_number = ?");
            pst2.setString(1, roomNo);
            ResultSet rs2 = pst2.executeQuery();
            if (rs2.next()) {
                if (rs2.getInt("occupancy") >= rs2.getInt("capacity")) {
                    JOptionPane.showMessageDialog(this, "Constraint Alert: Room is Full!");
                    return;
                }
                roomId = rs2.getInt("room_id");
            }
            if (roomId == -1) {
                JOptionPane.showMessageDialog(this, "Room Not Found!");
                return;
            }

            // 3. Insert and Update (Atomic)
            PreparedStatement p3 = conn.prepareStatement(
                    "INSERT INTO hostel_allocations (student_id, room_id, start_date, end_date, status) VALUES (?, ?, ?, ?, 'Active')");
            p3.setInt(1, studentId);
            p3.setInt(2, roomId);
            p3.setString(3, startDateField.getText());
            p3.setString(4, endDateField.getText());
            p3.executeUpdate();
            conn.createStatement()
                    .executeUpdate("UPDATE hostel_rooms SET occupancy = occupancy + 1 WHERE room_id = " + roomId);

            conn.commit();
            loadRooms();
            loadAllocations();
            clearFields();
            JOptionPane.showMessageDialog(this, "ACID Transaction Successful: Room Allocated.");
        } catch (Exception e) {
            if (conn != null)
                try {
                    conn.rollback();
                } catch (Exception ex) {
                }
            JOptionPane.showMessageDialog(this, "Sync Error: " + e.getMessage());
        }
    }

    private void deallocate() {
        String rollNo = rollNoField.getText();
        if (rollNo.isEmpty())
            return;
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement st = conn
                    .prepareStatement("SELECT a.room_id, a.allocation_id FROM hostel_allocations a " +
                            "JOIN students s ON a.student_id = s.student_id " +
                            "WHERE s.roll_number = ? AND a.status = 'Active'");
            st.setString(1, rollNo);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                int rId = rs.getInt("room_id");
                int aId = rs.getInt("allocation_id");
                conn.setAutoCommit(false);
                conn.createStatement()
                        .executeUpdate("UPDATE hostel_allocations SET status = 'Vacated' WHERE allocation_id = " + aId);
                conn.createStatement()
                        .executeUpdate("UPDATE hostel_rooms SET occupancy = occupancy - 1 WHERE room_id = " + rId);
                conn.commit();
                loadRooms();
                loadAllocations();
                clearFields();
                JOptionPane.showMessageDialog(this, "ACID Transaction Successful: Room Vacated.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
