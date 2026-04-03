package com.expensetracker.ui;

import com.expensetracker.db.ExpenseDAO;
import com.expensetracker.model.User;
import com.expensetracker.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.List;

public class ReportPanel extends JPanel {

    private final User user;
    private final ExpenseDAO expenseDAO = new ExpenseDAO();

    private JComboBox<String> monthBox, yearBox;
    private DefaultTableModel incomeModel, expenseModel;
    private JLabel incomeTotal, expenseTotal, balanceLabel;

    public ReportPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(8, 0, 0, 0));
        build();
    }

    private void build() {
        JLabel header = UITheme.headerLabel("📈 Monthly Reports");
        header.setFont(UITheme.FONT_TITLE);
        add(header, BorderLayout.NORTH);

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setBackground(UITheme.BG);

        String[] months = {"January","February","March","April","May","June",
                           "July","August","September","October","November","December"};
        monthBox = new JComboBox<>(months);
        monthBox.setFont(UITheme.FONT_BODY);
        monthBox.setSelectedIndex(Calendar.getInstance().get(Calendar.MONTH));

        int yr = Calendar.getInstance().get(Calendar.YEAR);
        String[] years = new String[5];
        for (int i = 0; i < 5; i++) years[i] = String.valueOf(yr - i);
        yearBox = new JComboBox<>(years);
        yearBox.setFont(UITheme.FONT_BODY);

        JButton load = UITheme.primaryButton("Generate Report");
        load.addActionListener(e -> loadReport());

        filterBar.add(UITheme.mutedLabel("Month:"));
        filterBar.add(monthBox);
        filterBar.add(UITheme.mutedLabel("Year:"));
        filterBar.add(yearBox);
        filterBar.add(load);

        // Summary cards
        JPanel summaryRow = new JPanel(new GridLayout(1, 3, 12, 0));
        summaryRow.setBackground(UITheme.BG);
        incomeTotal  = buildSummaryCard(summaryRow, "Total Income", UITheme.ACCENT);
        expenseTotal = buildSummaryCard(summaryRow, "Total Expenses", UITheme.DANGER);
        balanceLabel = buildSummaryCard(summaryRow, "Net Balance", UITheme.PRIMARY);

        // Tables
        String[] cols = {"Category", "Amount (₹)"};
        incomeModel  = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        expenseModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };

        JTable incomeTable  = new JTable(incomeModel);
        JTable expenseTable = new JTable(expenseModel);
        UITheme.styleTable(incomeTable);
        UITheme.styleTable(expenseTable);

        JPanel tables = new JPanel(new GridLayout(1, 2, 12, 0));
        tables.setBackground(UITheme.BG);
        tables.add(wrapTable("Income Breakdown", incomeTable));
        tables.add(wrapTable("Expense Breakdown", expenseTable));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setBackground(UITheme.BG);
        top.add(filterBar, BorderLayout.NORTH);
        top.add(summaryRow, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setBackground(UITheme.BG);
        center.add(top, BorderLayout.NORTH);
        center.add(tables, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        loadReport();
    }

    private JLabel buildSummaryCard(JPanel parent, String title, Color color) {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 6));
        JLabel t = UITheme.mutedLabel(title.toUpperCase());
        JLabel v = new JLabel("₹ 0.00");
        v.setFont(new Font("Segoe UI", Font.BOLD, 20));
        v.setForeground(color);
        JPanel bar = new JPanel();
        bar.setBackground(color);
        bar.setPreferredSize(new Dimension(0, 4));
        card.add(bar, BorderLayout.NORTH);
        card.add(t, BorderLayout.CENTER);
        card.add(v, BorderLayout.SOUTH);
        parent.add(card);
        return v;
    }

    private JPanel wrapTable(String title, JTable table) {
        JPanel panel = UITheme.card();
        panel.setLayout(new BorderLayout(0, 8));
        panel.add(UITheme.headerLabel(title), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadReport() {
        int month = monthBox.getSelectedIndex() + 1;
        int year  = Integer.parseInt((String) yearBox.getSelectedItem());

        BigDecimal income  = expenseDAO.getTotalByType(user.getId(), "INCOME", month, year);
        BigDecimal expense = expenseDAO.getTotalByType(user.getId(), "EXPENSE", month, year);
        BigDecimal balance = income.subtract(expense);

        incomeTotal.setText("₹ " + income);
        expenseTotal.setText("₹ " + expense);
        balanceLabel.setText("₹ " + balance);
        balanceLabel.setForeground(balance.compareTo(BigDecimal.ZERO) >= 0 ? UITheme.PRIMARY : UITheme.DANGER);

        List<Object[]> incomeCats  = expenseDAO.getCategorySummary(user.getId(), "INCOME", month, year);
        List<Object[]> expenseCats = expenseDAO.getCategorySummary(user.getId(), "EXPENSE", month, year);

        incomeModel.setRowCount(0);
        expenseModel.setRowCount(0);
        incomeCats.forEach(r  -> incomeModel.addRow(new Object[]{r[0], "₹ " + r[1]}));
        expenseCats.forEach(r -> expenseModel.addRow(new Object[]{r[0], "₹ " + r[1]}));
    }
}
