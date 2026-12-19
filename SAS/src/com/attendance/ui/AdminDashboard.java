package com.attendance.ui;

import com.attendance.dao.*;
import com.attendance.model.*;
import com.attendance.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends BaseFrame {

    public AdminDashboard(User user) {
        super(user, "Admin Dashboard");
    }

    @Override
    protected String[] getNavItems() {
        return new String[]{
            "\uD83C\uDFE0  Dashboard",
            "\uD83D\uDC64  Add Student",
            "\uD83D\uDCCB  Manage Students",
            "\uD83D\uDCDD  Mark Attendance",
            "\uD83D\uDCCA  Reports",
            "\uD83D\uDCE2  Announcements",
            "\u2699\uFE0F  Settings",
            "\uD83D\uDC64  Profile"
        };
    }

    @Override
    protected JPanel createPanel(String navItem) {
        if (navItem.contains("Dashboard"))    return buildDashboard();
        if (navItem.contains("Add Student"))  return new AddStudentPanel();
        if (navItem.contains("Manage Students")) return new ManageStudentsPanel(currentUser);
        if (navItem.contains("Mark Attendance")) return new ManageAttendancePanel(currentUser);
        if (navItem.contains("Reports"))      return new ReportsPanel(currentUser);
        if (navItem.contains("Announcements")) return new AnnouncementsPanel(currentUser, true);
        if (navItem.contains("Settings"))     return buildSettingsPanel();
        if (navItem.contains("Profile"))      return new ProfilePanel(currentUser);
        return new JPanel();
    }

    private JPanel buildDashboard() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(UITheme.PRIMARY_DARK);

        // Title
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setBackground(UITheme.PRIMARY_DARK);
        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Welcome back, " + currentUser.getUsername() + "!");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        JPanel titleStack = new JPanel(new GridLayout(2, 1));
        titleStack.setBackground(UITheme.PRIMARY_DARK);
        titleStack.add(title);
        titleStack.add(sub);
        titleRow.add(titleStack, BorderLayout.WEST);
        panel.add(titleRow, BorderLayout.NORTH);

        // Stats row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 15, 0));
        statsRow.setBackground(UITheme.PRIMARY_DARK);
        statsRow.setPreferredSize(new Dimension(0, 130));

        StudentDAO studentDAO = new StudentDAO();
        AttendanceDAO attDAO = new AttendanceDAO();
        AnnouncementDAO annDAO = new AnnouncementDAO();
        SubjectDAO subDAO = new SubjectDAO();

        buildStatCard(statsRow, "Total Students", String.valueOf(studentDAO.getTotalStudents()), "\uD83D\uDC64", UITheme.ACCENT_CYAN);
        buildStatCard(statsRow, "Present Today", String.valueOf(attDAO.getTotalPresentToday()), "\u2705", UITheme.ACCENT_GREEN);
        buildStatCard(statsRow, "Announcements", String.valueOf(annDAO.getTotalAnnouncements()), "\uD83D\uDCE2", UITheme.ACCENT_ORANGE);
        buildStatCard(statsRow, "Subjects", String.valueOf(subDAO.getAllSubjects().size()), "\uD83D\uDCDA", UITheme.ACCENT_PURPLE);

        // Bottom: recent students + quick actions
        JPanel bottom = new JPanel(new GridLayout(1, 2, 15, 0));
        bottom.setBackground(UITheme.PRIMARY_DARK);

        // Recent students table
        JPanel studCard = UITheme.cardPanel("Recent Students");
        studCard.setLayout(new BorderLayout());
        String[] cols = {"Roll No", "Name", "Branch", "Section"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        List<Student> students = studentDAO.getAllStudents();
        for (int i = 0; i < Math.min(8, students.size()); i++) {
            Student s = students.get(i);
            model.addRow(new Object[]{s.getRollNo(), s.getStudentName(), s.getBranchName(), s.getSection()});
        }
        JTable t = UITheme.styledTable(cols, new Object[0][]);
        t.setModel(model);
        studCard.add(UITheme.styledScrollPane(t), BorderLayout.CENTER);

        // Quick actions panel
        JPanel actionsCard = UITheme.cardPanel("Quick Actions");
        actionsCard.setLayout(new GridLayout(4, 1, 0, 12));

        String[][] actions = {
            {"+ Add New Student", "Add Student"},
            {"\uD83D\uDCDD Mark Attendance", "Mark Attendance"},
            {"\uD83D\uDCCA View Reports", "Reports"},
            {"\uD83D\uDCE2 Post Announcement", "Announcements"}
        };
        for (String[] action : actions) {
            JButton btn = UITheme.primaryButton(action[0]);
            btn.addActionListener(e -> navigateTo(
                getNavItems()[java.util.Arrays.stream(getNavItems()).anyMatch(n -> n.contains(action[1])) ?
                    java.util.Arrays.asList(getNavItems()).indexOf(
                        java.util.Arrays.stream(getNavItems()).filter(n -> n.contains(action[1])).findFirst().orElse("")) : 0]
            ));
            actionsCard.add(btn);
        }

        bottom.add(studCard);
        bottom.add(actionsCard);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(UITheme.PRIMARY_DARK);
        center.add(statsRow, BorderLayout.NORTH);
        center.add(bottom, BorderLayout.CENTER);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void buildStatCard(JPanel parent, String title, String value, String icon, Color color) {
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UITheme.CARD_BG, getWidth(), getHeight(),
                    new Color(color.getRed(), color.getGreen(), color.getBlue(), 20));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 15, 15);
                g2.dispose();
            }
        };
        card.setOpaque(false);

        JPanel inner = new JPanel(new BorderLayout(10, 0));
        inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("SansSerif", Font.PLAIN, 32));
        inner.add(iconLbl, BorderLayout.WEST);

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("SansSerif", Font.BOLD, 30));
        valueLbl.setForeground(color);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_SMALL);
        titleLbl.setForeground(UITheme.TEXT_SECONDARY);
        text.add(valueLbl);
        text.add(titleLbl);
        inner.add(text, BorderLayout.CENTER);

        card.add(inner);
        parent.add(card);
    }

    private JPanel buildSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(UITheme.PRIMARY_DARK);
        panel.add(UITheme.sectionTitle("System Settings"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 15, 0));
        grid.setBackground(UITheme.PRIMARY_DARK);

        // Manage Branches
        JPanel branchCard = UITheme.cardPanel("Manage Branches");
        branchCard.setLayout(new BorderLayout(0, 10));
        BranchDAO branchDAO = new BranchDAO();

        DefaultTableModel branchModel = new DefaultTableModel(new String[]{"Branch Name"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (com.attendance.model.Branch b : branchDAO.getAllBranches()) branchModel.addRow(new Object[]{b.getBranchName()});
        JTable branchTable = UITheme.styledTable(new String[]{"Branch Name"}, new Object[0][]);
        branchTable.setModel(branchModel);

        JPanel branchInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        branchInput.setOpaque(false);
        JTextField branchField = UITheme.styledTextField();
        branchField.setPreferredSize(new Dimension(180, 34));
        JButton addBranchBtn = UITheme.successButton("Add");
        addBranchBtn.addActionListener(e -> {
            String name = branchField.getText().trim();
            if (!name.isEmpty() && branchDAO.insertBranch(name)) {
                branchModel.addRow(new Object[]{name});
                branchField.setText("");
            }
        });
        branchInput.add(UITheme.formLabel("Branch Name:"));
        branchInput.add(branchField);
        branchInput.add(addBranchBtn);

        branchCard.add(branchInput, BorderLayout.NORTH);
        branchCard.add(UITheme.styledScrollPane(branchTable), BorderLayout.CENTER);

        // Manage Subjects
        JPanel subjectCard = UITheme.cardPanel("Manage Subjects");
        subjectCard.setLayout(new BorderLayout(0, 10));
        SubjectDAO subjectDAO = new SubjectDAO();

        DefaultTableModel subjectModel = new DefaultTableModel(new String[]{"Subject Name"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Subject s : subjectDAO.getAllSubjects()) subjectModel.addRow(new Object[]{s.getSubjectName()});
        JTable subjectTable = UITheme.styledTable(new String[]{"Subject Name"}, new Object[0][]);
        subjectTable.setModel(subjectModel);

        JPanel subjectInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        subjectInput.setOpaque(false);
        JTextField subjectField = UITheme.styledTextField();
        subjectField.setPreferredSize(new Dimension(180, 34));
        JButton addSubjectBtn = UITheme.successButton("Add");
        addSubjectBtn.addActionListener(e -> {
            String name = subjectField.getText().trim();
            if (!name.isEmpty() && subjectDAO.insertSubject(name)) {
                subjectModel.addRow(new Object[]{name});
                subjectField.setText("");
            }
        });
        subjectInput.add(UITheme.formLabel("Subject Name:"));
        subjectInput.add(subjectField);
        subjectInput.add(addSubjectBtn);

        subjectCard.add(subjectInput, BorderLayout.NORTH);
        subjectCard.add(UITheme.styledScrollPane(subjectTable), BorderLayout.CENTER);

        grid.add(branchCard);
        grid.add(subjectCard);
        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }
}
