package com.expensetracker.ui;

import com.expensetracker.model.User;
import com.expensetracker.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private final User currentUser;
    private JPanel contentArea;
    private OverviewPanel overviewPanel;

    public DashboardFrame(User user) {
        this.currentUser = user;
        setTitle("Expense Tracker — " + user.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG);

        add(buildSidebar(), BorderLayout.WEST);
        add(buildTopBar(), BorderLayout.NORTH);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(UITheme.BG);
        contentArea.setBorder(new EmptyBorder(16, 16, 16, 16));
        add(contentArea, BorderLayout.CENTER);

        showOverview();
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.PRIMARY);
        bar.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("💰 Expense Tracker");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(Color.WHITE);

        JLabel user = new JLabel("👤 " + currentUser.getFullName());
        user.setFont(UITheme.FONT_BODY);
        user.setForeground(new Color(200, 220, 255));

        bar.add(title, BorderLayout.WEST);
        bar.add(user, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.PRIMARY_DARK);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        String[][] navItems = {
            {"📊", "Overview"},
            {"💸", "Expenses"},
            {"🏷️", "Categories"},
            {"🎯", "Budgets"},
            {"📈", "Reports"}
        };

        for (String[] item : navItems) {
            JButton btn = createNavButton(item[0] + "  " + item[1]);
            btn.addActionListener(e -> navigate(item[1]));
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(4));
        }

        sidebar.add(Box.createVerticalGlue());

        JButton logout = createNavButton("🚪  Logout");
        logout.setBackground(UITheme.DANGER);
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        sidebar.add(logout);
        return sidebar;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(Color.WHITE);
        btn.setBackground(UITheme.PRIMARY_DARK);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setMaximumSize(new Dimension(200, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(UITheme.PRIMARY); }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (!btn.getBackground().equals(UITheme.DANGER)) btn.setBackground(UITheme.PRIMARY_DARK);
            }
        });
        return btn;
    }

    private void navigate(String section) {
        contentArea.removeAll();
        switch (section) {
            case "Overview"    -> showOverview();
            case "Expenses"    -> contentArea.add(new ExpensePanel(currentUser), BorderLayout.CENTER);
            case "Categories"  -> contentArea.add(new CategoryPanel(currentUser), BorderLayout.CENTER);
            case "Budgets"     -> contentArea.add(new BudgetPanel(currentUser), BorderLayout.CENTER);
            case "Reports"     -> contentArea.add(new ReportPanel(currentUser), BorderLayout.CENTER);
        }
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void showOverview() {
        overviewPanel = new OverviewPanel(currentUser);
        contentArea.add(overviewPanel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }
}
