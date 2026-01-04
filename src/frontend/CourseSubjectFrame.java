package frontend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import backend.DBConnection;

public class CourseSubjectFrame extends JFrame {
    private JTable courseTable, subjectTable;
    private DefaultTableModel courseModel, subjectModel;
    private JTextField courseNameField, yearsField, subCodeField, subNameField, semField;
    private JComboBox<String> subCourseCombo;

    public CourseSubjectFrame() {
        setTitle("Academic Structure (Courses & Subjects) - Module 8");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(new Color(45, 52, 54));
        header.add(new JLabel("<html><font color='white' size='5'><b>COURSE & SUBJECT ARCHITECTURE</b></font></html>"));
        add(header, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 20, 0));

        // LEFT: Course Management
        JPanel coursePanel = new JPanel(new BorderLayout());
        coursePanel.setBorder(BorderFactory.createTitledBorder("Course Master"));
        JPanel cForm = new JPanel(new GridLayout(3, 2, 5, 5));
        cForm.add(new JLabel("Course Name:"));
        courseNameField = new JTextField();
        cForm.add(courseNameField);
        cForm.add(new JLabel("Duration (Years):"));
        yearsField = new JTextField();
        cForm.add(yearsField);
        JButton addCourseBtn = new JButton("Add Course");
        addCourseBtn.addActionListener(e -> addCourse());
        cForm.add(addCourseBtn);
        coursePanel.add(cForm, BorderLayout.NORTH);

        courseModel = new DefaultTableModel(new String[] { "ID", "Course Name", "Years" }, 0);
        courseTable = new JTable(courseModel);
        coursePanel.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        mainPanel.add(coursePanel);

        // RIGHT: Subject Management
        JPanel subjectPanel = new JPanel(new BorderLayout());
        subjectPanel.setBorder(BorderFactory.createTitledBorder("Subject Mapping"));
        JPanel sForm = new JPanel(new GridLayout(5, 2, 5, 5));
        sForm.add(new JLabel("Course:"));
        subCourseCombo = new JComboBox<>();
        sForm.add(subCourseCombo);
        sForm.add(new JLabel("Sub Code:"));
        subCodeField = new JTextField();
        sForm.add(subCodeField);
        sForm.add(new JLabel("Sub Name:"));
        subNameField = new JTextField();
        sForm.add(subNameField);
        sForm.add(new JLabel("Semester:"));
        semField = new JTextField();
        sForm.add(semField);
        JButton addSubBtn = new JButton("Add Subject");
        addSubBtn.addActionListener(e -> addSubject());
        sForm.add(addSubBtn);
        subjectPanel.add(sForm, BorderLayout.NORTH);

        subjectModel = new DefaultTableModel(new String[] { "Code", "Name", "Course", "Sem" }, 0);
        subjectTable = new JTable(subjectModel);
        subjectPanel.add(new JScrollPane(subjectTable), BorderLayout.CENTER);
        mainPanel.add(subjectPanel);

        add(mainPanel, BorderLayout.CENTER);

        refreshData();
    }

    private void refreshData() {
        courseModel.setRowCount(0);
        subjectModel.setRowCount(0);
        subCourseCombo.removeAllItems();
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement()) {
            ResultSet rs1 = stmt.executeQuery("SELECT * FROM courses");
            while (rs1.next()) {
                courseModel.addRow(new Object[] { rs1.getInt("course_id"), rs1.getString("course_name"),
                        rs1.getInt("duration_years") });
                subCourseCombo.addItem(rs1.getString("course_name"));
            }
            ResultSet rs2 = stmt.executeQuery(
                    "SELECT s.subject_code, s.subject_name, c.course_name, s.semester FROM subjects s JOIN courses c ON s.course_id = c.course_id");
            while (rs2.next()) {
                subjectModel.addRow(new Object[] { rs2.getString("subject_code"), rs2.getString("subject_name"),
                        rs2.getString("course_name"), rs2.getInt("semester") });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addCourse() {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement pst = conn
                    .prepareStatement("INSERT INTO courses (course_name, duration_years) VALUES (?, ?)");
            pst.setString(1, courseNameField.getText());
            pst.setInt(2, Integer.parseInt(yearsField.getText()));
            pst.executeUpdate();
            refreshData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addSubject() {
        try (Connection conn = DBConnection.getConnection()) {
            int courseId = -1;
            PreparedStatement pst1 = conn.prepareStatement("SELECT course_id FROM courses WHERE course_name = ?");
            pst1.setString(1, (String) subCourseCombo.getSelectedItem());
            ResultSet rs = pst1.executeQuery();
            if (rs.next())
                courseId = rs.getInt("course_id");

            PreparedStatement pst2 = conn.prepareStatement(
                    "INSERT INTO subjects (subject_code, subject_name, course_id, semester) VALUES (?, ?, ?, ?)");
            pst2.setString(1, subCodeField.getText());
            pst2.setString(2, subNameField.getText());
            pst2.setInt(3, courseId);
            pst2.setInt(4, Integer.parseInt(semField.getText()));
            pst2.executeUpdate();
            refreshData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
