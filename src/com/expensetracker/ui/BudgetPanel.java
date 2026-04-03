package com.expensetracker.ui;

import com.expensetracker.db.BudgetDAO;
import com.expensetracker.db.CategoryDAO;
import com.expensetracker.db.ExpenseDAO;
import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import com.expensetracker.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.List;

public class BudgetPanel extends JPanel {

    private final User user;
    private final BudgetDAO budgetDAO = new BudgetDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ExpenseDAO expenseDAO = new ExpenseDAO();

    private DefaultTableModel tableModel;
    private List<Budget> budgets;
    private final int currentMonth = Calendar.getInstance().get(Calendar.MONTH) + 1;
    private final int currentYear  = Calendar.getInstance().get(Calendar.YEAR);

    public BudgetPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(8, 0, 0, 0));
        build();
    }

    private void build() {
        JLabel header = UITheme.headerLabel("🎯 Budget Manager");
        header.setFont(UITheme.FONT_TITLE);
        add(header, BorderLayout.NORTH);

        String[] cols = {"#", "Category", "Monthly Limit (₹)", "Spent (₹)", "Remaining (₹)", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        UITheme.styleTable(table);

        JPanel center = UITheme.card();
        center.setLayout(new BorderLayout(0, 8));
        center.add(buildToolbar(table), BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        loadData();
    }

    private JPanel buildToolbar(JTable table) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setBackground(UITheme.CARD_BG);

        JButton set = UITheme.accentButton("+ Set Budget");
        JButton del = UITheme.dangerButton("🗑 Remove");

        set.addActionListener(e -> openForm());
        del.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showError("Select a budget."); return; }
            if (JOptionPane.showConfirmDialog(this, "Remove this budget?", "Confirm", JOptionPane.YES_NO_OPTION) == 0) {
                budgetDAO.delete(budgets.get(row).getId(), user.getId());
                loadData();
            }
        });

        bar.add(set); bar.add(del);
        return bar;
    }

    private void loadData() {
        budgets = budgetDAO.getByUserAndMonth(user.getId(), currentMonth, currentYear);
        tableModel.setRowCount(0);
        int i = 1;
        for (Budget b : budgets) {
            BigDecimal spent = expenseDAO.getTotalByType(user.getId(), "EXPENSE", currentMonth, currentYear);
            // Per-category spent
            List<Object[]> summary = expenseDAO.getCategorySummary(user.getId(), "EXPENSE", currentMonth, currentYear);
            BigDecimal catSpent = summary.stream()
                .filter(row -> row[0].equals(b.getCategoryName()))
                .map(row -> (BigDecimal) row[1])
                .findFirst().orElse(BigDecimal.ZERO);
            BigDecimal remaining = b.getMonthlyLimit().subtract(catSpent);
            String status = remaining.compareTo(BigDecimal.ZERO) >= 0 ? "✅ On Track" : "⚠️ Over Budget";
            tableModel.addRow(new Object[]{i++, b.getCategoryName(), b.getMonthlyLimit(), catSpent, remaining, status});
        }
    }

    private void openForm() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Set Budget", true);
        dialog.setSize(360, 240);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CARD_BG);
        form.setBorder(new EmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 4, 8, 4);

        List<Category> cats = categoryDAO.getByUserAndType(user.getId(), "EXPENSE");
        JComboBox<Category> catBox = new JComboBox<>(cats.toArray(new Category[0]));
        catBox.setFont(UITheme.FONT_BODY);
        JTextField limitField = UITheme.styledField();

        gbc.gridx = 0; gbc.gridy = 0; form.add(UITheme.mutedLabel("Category"), gbc);
        gbc.gridx = 1; form.add(catBox, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(UITheme.mutedLabel("Monthly Limit (₹)"), gbc);
        gbc.gridx = 1; form.add(limitField, gbc);

        JButton save = UITheme.primaryButton("Save Budget");
        save.addActionListener(e -> {
            try {
                Category cat = (Category) catBox.getSelectedItem();
                BigDecimal limit = new BigDecimal(limitField.getText().trim());
                if (cat == null || limit.compareTo(BigDecimal.ZERO) <= 0) { showError("Invalid input."); return; }
                Budget b = new Budget(user.getId(), cat.getId(), limit, currentMonth, currentYear);
                if (budgetDAO.save(b)) { dialog.dispose(); loadData(); }
                else showError("Failed to save budget.");
            } catch (Exception ex) {
                showError("Invalid amount.");
            }
        });

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(save, gbc);
        dialog.add(form);
        dialog.setVisible(true);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
