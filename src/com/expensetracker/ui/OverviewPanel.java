package com.expensetracker.ui;

import com.expensetracker.db.ExpenseDAO;
import com.expensetracker.model.User;
import com.expensetracker.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.List;

public class OverviewPanel extends JPanel {

    private final User user;
    private final ExpenseDAO expenseDAO = new ExpenseDAO();

    public OverviewPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(8, 0, 0, 0));
        build();
    }

    private void build() {
        int month = Calendar.getInstance().get(Calendar.MONTH) + 1;
        int year  = Calendar.getInstance().get(Calendar.YEAR);

        BigDecimal income  = expenseDAO.getTotalByType(user.getId(), "INCOME", month, year);
        BigDecimal expense = expenseDAO.getTotalByType(user.getId(), "EXPENSE", month, year);
        BigDecimal balance = income.subtract(expense);

        // Header
        JLabel header = UITheme.headerLabel("📊 Overview — " + getMonthName(month) + " " + year);
        header.setFont(UITheme.FONT_TITLE);
        add(header, BorderLayout.NORTH);

        // Summary cards
        JPanel cards = new JPanel(new GridLayout(1, 3, 16, 0));
        cards.setBackground(UITheme.BG);
        cards.add(summaryCard("Total Income", "₹ " + income, UITheme.ACCENT));
        cards.add(summaryCard("Total Expenses", "₹ " + expense, UITheme.DANGER));
        cards.add(summaryCard("Net Balance", "₹ " + balance, balance.compareTo(BigDecimal.ZERO) >= 0 ? UITheme.PRIMARY : UITheme.DANGER));

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setBackground(UITheme.BG);
        top.add(cards, BorderLayout.NORTH);

        // Recent transactions
        top.add(buildRecentTable(), BorderLayout.CENTER);
        add(top, BorderLayout.CENTER);
    }

    private JPanel summaryCard(String title, String value, Color accent) {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 8));

        JLabel t = UITheme.mutedLabel(title.toUpperCase());
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 24));
        v.setForeground(accent);

        JPanel bar = new JPanel();
        bar.setBackground(accent);
        bar.setPreferredSize(new Dimension(0, 4));

        card.add(bar, BorderLayout.NORTH);
        card.add(t, BorderLayout.CENTER);
        card.add(v, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildRecentTable() {
        JPanel panel = UITheme.card();
        panel.setLayout(new BorderLayout(0, 8));

        JLabel lbl = UITheme.headerLabel("Recent Transactions");
        panel.add(lbl, BorderLayout.NORTH);

        List<com.expensetracker.model.Expense> recent = expenseDAO.getByUser(user.getId());
        String[] cols = {"Date", "Title", "Category", "Type", "Amount"};
        Object[][] data = recent.stream().limit(10).map(e -> new Object[]{
            e.getDate(), e.getTitle(), e.getCategoryName(), e.getType(),
            (e.getType().equals("INCOME") ? "+ ₹" : "- ₹") + e.getAmount()
        }).toArray(Object[][]::new);

        JTable table = new JTable(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        UITheme.styleTable(table);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private String getMonthName(int m) {
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        return months[m - 1];
    }
}
