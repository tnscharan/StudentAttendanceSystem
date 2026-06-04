package com.attendance.ui;

import com.attendance.dao.AttendanceDAO;
import com.attendance.dao.StudentDAO;
import com.attendance.dao.SubjectDAO;
import com.attendance.model.Student;
import com.attendance.model.Subject;
import com.attendance.model.User;
import com.attendance.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

// Task 10: Subjects loaded from database, not hardcoded
public class ManageAttendancePanel extends JPanel {
    @SuppressWarnings("unused")
    private final User currentUser;
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final SubjectDAO subjectDAO = new SubjectDAO();

    private JComboBox<Subject> subjectCombo; // Task 10 fix: loaded from DB
    private JComboBox<String> sectionCombo;
    private JTextField dateField;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Student> currentStudents;

    public ManageAttendancePanel(User user) {
        this.currentUser = user;
        setBackground(UITheme.PRIMARY_DARK);
        setLayout(new BorderLayout(0, 15));
        build();
    }

    private void build() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY_DARK);
        header.add(UITheme.sectionTitle("Mark Attendance"), BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Controls card
        JPanel controlCard = UITheme.cardPanel("Attendance Setup");
        controlCard.setLayout(new BorderLayout(0, 10));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        controls.setOpaque(false);

        // Task 10: Load subjects from database
        List<Subject> subjects = subjectDAO.getAllSubjects();
        subjectCombo = new JComboBox<>(subjects.toArray(new Subject[0]));
        subjectCombo.setPreferredSize(new Dimension(220, 36));
        subjectCombo.setBackground(UITheme.INPUT_BG);
        subjectCombo.setForeground(UITheme.TEXT_PRIMARY);

        // Sections loaded from database
        List<String> sections = studentDAO.getAllSections();
        sections.add(0, "All Sections");
        sectionCombo = new JComboBox<>(sections.toArray(new String[0]));
        sectionCombo.setPreferredSize(new Dimension(150, 36));
        sectionCombo.setBackground(UITheme.INPUT_BG);
        sectionCombo.setForeground(UITheme.TEXT_PRIMARY);

        dateField = UITheme.styledTextField();
        dateField.setText(LocalDate.now().toString());
        dateField.setPreferredSize(new Dimension(130, 36));

        JButton loadBtn = UITheme.primaryButton("Load Students");
        JButton saveBtn = UITheme.successButton("Save Attendance");
        JButton markAllPresent = UITheme.primaryButton("All Present");
        JButton markAllAbsent = UITheme.dangerButton("All Absent");

        controls.add(UITheme.formLabel("Subject:"));
        controls.add(subjectCombo);
        controls.add(UITheme.formLabel("Section:"));
        controls.add(sectionCombo);
        controls.add(UITheme.formLabel("Date:"));
        controls.add(dateField);
        controls.add(loadBtn);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(markAllPresent);
        btnPanel.add(markAllAbsent);
        btnPanel.add(saveBtn);

        controlCard.add(controls, BorderLayout.NORTH);
        controlCard.add(btnPanel, BorderLayout.SOUTH);

        // Attendance table
        String[] cols = {"Roll No", "Student Name", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 2; }
            @Override public Class<?> getColumnClass(int c) { return c == 2 ? String.class : String.class; }
        };
        table = UITheme.styledTable(cols, new Object[0][]);
        table.setModel(tableModel);

        // Custom combo box editor for Status column
        JComboBox<String> statusEditor = new JComboBox<>(new String[]{"PRESENT", "ABSENT", "LATE"});
        statusEditor.setBackground(UITheme.INPUT_BG);
        statusEditor.setForeground(UITheme.TEXT_PRIMARY);
        table.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(statusEditor));

        JPanel tableCard = UITheme.cardPanel("Student Attendance List");
        tableCard.setLayout(new BorderLayout());
        tableCard.add(UITheme.styledScrollPane(table), BorderLayout.CENTER);

        loadBtn.addActionListener(e -> loadStudents());
        saveBtn.addActionListener(e -> saveAttendance());
        markAllPresent.addActionListener(e -> setAllStatus("PRESENT"));
        markAllAbsent.addActionListener(e -> setAllStatus("ABSENT"));

        add(controlCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private void loadStudents() {
        String section = (String) sectionCombo.getSelectedItem();
        if (section == null || section.equals("All Sections")) {
            currentStudents = studentDAO.getAllStudents();
        } else {
            currentStudents = studentDAO.getStudentsBySection(section);
        }
        tableModel.setRowCount(0);
        for (Student s : currentStudents) {
            tableModel.addRow(new Object[]{s.getRollNo(), s.getStudentName(), "PRESENT"});
        }
        if (currentStudents.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No students found for selected section.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void setAllStatus(String status) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            tableModel.setValueAt(status, i, 2);
        }
    }

    private void saveAttendance() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No students loaded. Please load students first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Subject subject = (Subject) subjectCombo.getSelectedItem();
        if (subject == null) {
            JOptionPane.showMessageDialog(this, "Please select a subject.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String date = dateField.getText().trim();
        if (date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a date.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int saved = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String roll = (String) tableModel.getValueAt(i, 0);
            String status = (String) tableModel.getValueAt(i, 2);
            if (attendanceDAO.markAttendance(roll, subject.getSubjectName(), date, status)) saved++;
        }
        JOptionPane.showMessageDialog(this, "Attendance saved for " + saved + " students.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
