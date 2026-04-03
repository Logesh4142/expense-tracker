package com.expensetracker.ui;

import com.expensetracker.db.CategoryDAO;
import com.expensetracker.db.ExpenseDAO;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

public class ExpensePanel extends JPanel {

    private final User user;
    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private DefaultTableModel tableModel;
    private JTable table;
    private List<Expense> expenses;

    public ExpensePanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(8, 0, 0, 0));
        build();
    }

    private void build() {
        JLabel header = UITheme.headerLabel("💸 Expense & Income Manager");
        header.setFont(UITheme.FONT_TITLE);
        add(header, BorderLayout.NORTH);

        String[] cols = {"#", "Date", "Title", "Category", "Type", "Amount", "Note"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        table.getColumnModel().getColumn(4).setMaxWidth(80);
        table.getColumnModel().getColumn(5).setMaxWidth(100);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));

        JPanel center = UITheme.card();
        center.setLayout(new BorderLayout(0, 8));
        center.add(buildToolbar(), BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        loadData();
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setBackground(UITheme.CARD_BG);

        JButton add  = UITheme.accentButton("+ Add");
        JButton edit = UITheme.primaryButton("✏ Edit");
        JButton del  = UITheme.dangerButton("🗑 Delete");

        add.addActionListener(e -> openForm(null));
        edit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showError("Select a record to edit."); return; }
            openForm(expenses.get(row));
        });
        del.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showError("Select a record to delete."); return; }
            if (JOptionPane.showConfirmDialog(this, "Delete this record?", "Confirm", JOptionPane.YES_NO_OPTION) == 0) {
                expenseDAO.delete(expenses.get(row).getId(), user.getId());
                loadData();
            }
        });

        bar.add(add); bar.add(edit); bar.add(del);
        return bar;
    }

    private void loadData() {
        expenses = expenseDAO.getByUser(user.getId());
        tableModel.setRowCount(0);
        int i = 1;
        for (Expense e : expenses) {
            tableModel.addRow(new Object[]{
                i++, e.getDate(), e.getTitle(), e.getCategoryName(), e.getType(),
                (e.getType().equals("INCOME") ? "+ ₹" : "- ₹") + e.getAmount(),
                e.getNote() != null ? e.getNote() : ""
            });
        }
    }

    private void openForm(Expense existing) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            existing == null ? "Add Transaction" : "Edit Transaction", true);
        dialog.setSize(420, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CARD_BG);
        form.setBorder(new EmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        JTextField titleField = UITheme.styledField();
        JTextField amountField = UITheme.styledField();
        JTextField dateField = UITheme.styledField();
        JTextField noteField = UITheme.styledField();
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"EXPENSE", "INCOME"});
        typeBox.setFont(UITheme.FONT_BODY);

        List<Category> cats = categoryDAO.getByUser(user.getId());
        JComboBox<Category> catBox = new JComboBox<>(cats.toArray(new Category[0]));
        catBox.setFont(UITheme.FONT_BODY);

        typeBox.addActionListener(e -> {
            String type = (String) typeBox.getSelectedItem();
            cats.clear();
            cats.addAll(categoryDAO.getByUserAndType(user.getId(), type));
            catBox.removeAllItems();
            cats.forEach(catBox::addItem);
        });

        if (existing != null) {
            titleField.setText(existing.getTitle());
            amountField.setText(existing.getAmount().toString());
            dateField.setText(existing.getDate().toString());
            noteField.setText(existing.getNote() != null ? existing.getNote() : "");
            typeBox.setSelectedItem(existing.getType());
            for (int i = 0; i < catBox.getItemCount(); i++) {
                if (catBox.getItemAt(i).getId() == existing.getCategoryId()) {
                    catBox.setSelectedIndex(i); break;
                }
            }
        } else {
            dateField.setText(new java.util.Date().toString().substring(0, 10));
            dateField.setText(java.time.LocalDate.now().toString());
        }

        String[][] fields = {{"Title", null}, {"Amount (₹)", null}, {"Date (YYYY-MM-DD)", null}, {"Note", null}};
        JComponent[] components = {titleField, amountField, dateField, noteField};
        String[] labels = {"Title", "Amount (₹)", "Date (YYYY-MM-DD)", "Note", "Type", "Category"};
        JComponent[] allComps = {titleField, amountField, dateField, noteField, typeBox, catBox};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.3;
            form.add(UITheme.mutedLabel(labels[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 0.7;
            form.add(allComps[i], gbc);
        }

        JButton save = UITheme.primaryButton(existing == null ? "Add" : "Update");
        save.addActionListener(e -> {
            try {
                String title = titleField.getText().trim();
                BigDecimal amount = new BigDecimal(amountField.getText().trim());
                Date date = Date.valueOf(dateField.getText().trim());
                String type = (String) typeBox.getSelectedItem();
                Category cat = (Category) catBox.getSelectedItem();
                String note = noteField.getText().trim();

                if (title.isEmpty() || cat == null) { showError("Fill required fields."); return; }

                Expense exp = existing != null ? existing : new Expense();
                exp.setUserId(user.getId());
                exp.setCategoryId(cat.getId());
                exp.setTitle(title);
                exp.setAmount(amount);
                exp.setType(type);
                exp.setDate(date);
                exp.setNote(note);

                boolean ok = existing == null ? expenseDAO.add(exp) : expenseDAO.update(exp);
                if (ok) { dialog.dispose(); loadData(); }
                else showError("Operation failed.");
            } catch (Exception ex) {
                showError("Invalid input: " + ex.getMessage());
            }
        });

        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 4, 4, 4);
        form.add(save, gbc);

        dialog.add(new JScrollPane(form));
        dialog.setVisible(true);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
