package com.attendance.ui;

import com.attendance.dao.StudentDAO;
import com.attendance.model.Student;
import com.attendance.model.User;
import com.attendance.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageStudentsPanel extends JPanel {
    @SuppressWarnings("unused")
    private final User currentUser;
    private final StudentDAO studentDAO = new StudentDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    public ManageStudentsPanel(User user) {
        this.currentUser = user;
        setBackground(UITheme.PRIMARY_DARK);
        setLayout(new BorderLayout(0, 15));
        build();
        loadStudents();
    }

    private void build() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY_DARK);
        header.add(UITheme.sectionTitle("Manage Students"), BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setBackground(UITheme.PRIMARY_DARK);
        searchField = UITheme.styledTextField();
        searchField.setPreferredSize(new Dimension(220, 36));
        searchField.putClientProperty("JTextField.placeholderText", "Search by name or roll no...");
        JButton searchBtn = UITheme.primaryButton("Search");
        JButton refreshBtn = UITheme.primaryButton("↺ Refresh");
        JButton deleteBtn = UITheme.dangerButton("Delete Selected");

        searchBtn.addActionListener(e -> searchStudents(searchField.getText().trim()));
        refreshBtn.addActionListener(e -> { searchField.setText(""); loadStudents(); });
        deleteBtn.addActionListener(e -> deleteSelected());

        headerRight.add(searchField);
        headerRight.add(searchBtn);
        headerRight.add(refreshBtn);
        headerRight.add(deleteBtn);
        header.add(headerRight, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"Roll No", "Student Name", "Branch", "Year", "Section", "User ID"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = UITheme.styledTable(cols, new Object[0][]);
        table.setModel(tableModel);
        table.getColumnModel().getColumn(5).setMaxWidth(0);
        table.getColumnModel().getColumn(5).setMinWidth(0);
        table.getColumnModel().getColumn(5).setWidth(0);

        add(UITheme.styledScrollPane(table), BorderLayout.CENTER);
    }

    private void loadStudents() {
        SwingWorker<List<Student>, Void> w = new SwingWorker<>() {
            @Override protected List<Student> doInBackground() { return studentDAO.getAllStudents(); }
            @Override protected void done() {
                try {
                    tableModel.setRowCount(0);
                    for (Student s : get()) {
                        tableModel.addRow(new Object[]{
                            s.getRollNo(), s.getStudentName(), s.getBranchName(),
                            s.getYear(), s.getSection(), s.getUserId()
                        });
                    }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void searchStudents(String query) {
        if (query.isEmpty()) { loadStudents(); return; }
        List<Student> all = studentDAO.getAllStudents();
        tableModel.setRowCount(0);
        for (Student s : all) {
            if (s.getStudentName().toLowerCase().contains(query.toLowerCase()) ||
                s.getRollNo().toLowerCase().contains(query.toLowerCase())) {
                tableModel.addRow(new Object[]{
                    s.getRollNo(), s.getStudentName(), s.getBranchName(),
                    s.getYear(), s.getSection(), s.getUserId()
                });
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String rollNo = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete student: " + name + " (" + rollNo + ")?\nThis will also delete their attendance and marks.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (studentDAO.deleteStudent(rollNo)) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                loadStudents();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete student.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
