package com.attendance.ui;

import com.attendance.dao.*;
import com.attendance.model.*;
import com.attendance.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class StudentDashboard extends BaseFrame {
    private String rollNo;

    public StudentDashboard(User user) {
        super(user, "Student Dashboard");
        // Task 14 fix: Get rollNo from DB only, no hardcoded fallback
        StudentDAO studentDAO = new StudentDAO();
        this.rollNo = studentDAO.getRollNumberByUsername(user.getUsername());
    }

    @Override
    protected String[] getNavItems() {
        return new String[]{
            "\uD83C\uDFE0  Dashboard",
            "\uD83D\uDCCA  My Attendance",
            "\uD83C\uDF93  My Marks",
            "\uD83D\uDCE2  Announcements",
            "\uD83D\uDC64  Profile"
        };
    }

    @Override
    protected JPanel createPanel(String navItem) {
        if (navItem.contains("Dashboard"))    return buildDashboard();
        if (navItem.contains("My Attendance")) return buildAttendancePanel();
        if (navItem.contains("My Marks"))     return buildMarksPanel();
        if (navItem.contains("Announcements")) return new AnnouncementsPanel(currentUser, false);
        if (navItem.contains("Profile"))      return new ProfilePanel(currentUser);
        return new JPanel();
    }

    private JPanel buildDashboard() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(UITheme.PRIMARY_DARK);

        JPanel titleRow = new JPanel(new GridLayout(2, 1));
        titleRow.setBackground(UITheme.PRIMARY_DARK);
        JLabel title = new JLabel("Student Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Roll No: " + (rollNo != null ? rollNo : "Not assigned"));
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        titleRow.add(title); titleRow.add(sub);
        panel.add(titleRow, BorderLayout.NORTH);

        if (rollNo == null) {
            JLabel warn = new JLabel("Your student profile is not fully set up. Please contact Admin.", SwingConstants.CENTER);
            warn.setForeground(UITheme.ACCENT_RED);
            warn.setFont(UITheme.FONT_SUBTITLE);
            panel.add(warn, BorderLayout.CENTER);
            return panel;
        }

        AttendanceDAO attDAO = new AttendanceDAO();
        List<AttendanceStat> stats = attDAO.getAttendanceStats(rollNo);

        // Stat cards
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 15, 0));
        statsRow.setBackground(UITheme.PRIMARY_DARK);
        statsRow.setPreferredSize(new Dimension(0, 120));

        double overallPct = stats.isEmpty() ? 0 : stats.stream().mapToDouble(AttendanceStat::getPercentage).average().orElse(0);
        int totalSubjects = stats.size();
        long lowCount = stats.stream().filter(s -> s.getPercentage() < 75).count();

        buildStatCard(statsRow, "Avg Attendance", String.format("%.1f%%", overallPct),
            overallPct >= 75 ? UITheme.ACCENT_GREEN : UITheme.ACCENT_RED);
        buildStatCard(statsRow, "Subjects Tracked", String.valueOf(totalSubjects), UITheme.ACCENT_CYAN);
        buildStatCard(statsRow, "Low Attendance Subjects", String.valueOf(lowCount), UITheme.ACCENT_ORANGE);

        // Attendance table
        JPanel attCard = UITheme.cardPanel("Attendance by Subject");
        attCard.setLayout(new BorderLayout());
        String[] cols = {"Subject", "Attended", "Total Classes", "Percentage", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (AttendanceStat s : stats) {
            String status = s.getPercentage() >= 75 ? "\u2705 Good" : "\u26A0\uFE0F Low";
            model.addRow(new Object[]{s.getSubject(), s.getAttended(), s.getTotalClasses(),
                String.format("%.1f%%", s.getPercentage()), status});
        }
        JTable table = UITheme.styledTable(cols, new Object[0][]);
        table.setModel(model);
        attCard.add(UITheme.styledScrollPane(table), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(UITheme.PRIMARY_DARK);
        center.add(statsRow, BorderLayout.NORTH);
        center.add(attCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void buildStatCard(JPanel parent, String title, String value, Color color) {
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 15, 15);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        JPanel inner = new JPanel(new GridLayout(2, 1));
        inner.setOpaque(false);
        JLabel v = new JLabel(value, SwingConstants.CENTER);
        v.setFont(UITheme.FONT_STAT);
        v.setForeground(color);
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(UITheme.FONT_SMALL);
        t.setForeground(UITheme.TEXT_SECONDARY);
        inner.add(v); inner.add(t);
        card.add(inner);
        parent.add(card);
    }

    private JPanel buildAttendancePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(UITheme.PRIMARY_DARK);
        panel.add(UITheme.sectionTitle("My Attendance Records"), BorderLayout.NORTH);

        if (rollNo == null) {
            JLabel warn = new JLabel("Student profile not found. Contact admin.", SwingConstants.CENTER);
            warn.setForeground(UITheme.ACCENT_RED);
            panel.add(warn, BorderLayout.CENTER);
            return panel;
        }

        AttendanceDAO attDAO = new AttendanceDAO();
        List<Map<String, String>> records = attDAO.getStudentAttendance(rollNo);

        String[] cols = {"Subject", "Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Map<String, String> r : records) {
            model.addRow(new Object[]{r.get("subject"), r.get("date"), r.get("status")});
        }
        JTable table = UITheme.styledTable(cols, new Object[0][]);
        table.setModel(model);

        JLabel info = new JLabel("Total records: " + records.size() + "   |   Roll No: " + rollNo);
        info.setFont(UITheme.FONT_SMALL);
        info.setForeground(UITheme.TEXT_MUTED);
        info.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        panel.add(info, BorderLayout.SOUTH);
        panel.add(UITheme.styledScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMarksPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(UITheme.PRIMARY_DARK);
        panel.add(UITheme.sectionTitle("My Academic Marks"), BorderLayout.NORTH);

        if (rollNo == null) {
            JLabel warn = new JLabel("Student profile not found. Contact admin.", SwingConstants.CENTER);
            warn.setForeground(UITheme.ACCENT_RED);
            panel.add(warn, BorderLayout.CENTER);
            return panel;
        }

        MarksDAO marksDAO = new MarksDAO();
        List<Map<String, Object>> marks = marksDAO.getStudentMarks(rollNo);

        String[] cols = {"Subject", "Exam Type", "Marks Obtained", "Max Marks", "Percentage", "Remarks"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Map<String, Object> m : marks) {
            double obtained = (Double) m.get("marks_obtained");
            double max = (Double) m.get("max_marks");
            String pct = max > 0 ? String.format("%.1f%%", obtained * 100 / max) : "-";
            model.addRow(new Object[]{m.get("subject"), m.get("exam_type"), obtained, max, pct, m.get("remarks")});
        }
        JTable table = UITheme.styledTable(cols, new Object[0][]);
        table.setModel(model);
        panel.add(UITheme.styledScrollPane(table), BorderLayout.CENTER);
        return panel;
    }
}
