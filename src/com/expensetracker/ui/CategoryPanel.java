package com.expensetracker.ui;

import com.expensetracker.db.CategoryDAO;
import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import com.expensetracker.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CategoryPanel extends JPanel {

    private final User user;
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Category> categories;

    public CategoryPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(8, 0, 0, 0));
        build();
    }

    private void build() {
        JLabel header = UITheme.headerLabel("🏷️ Category Manager");
        header.setFont(UITheme.FONT_TITLE);
        add(header, BorderLayout.NORTH);

        String[] cols = {"#", "Category Name", "Type"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);

        JPanel center = UITheme.card();
        center.setLayout(new BorderLayout(0, 8));
        center.add(buildToolbar(), BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        loadData();
        seedDefaultCategories();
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
            if (row < 0) { showError("Select a category."); return; }
            openForm(categories.get(row));
        });
        del.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showError("Select a category."); return; }
            if (JOptionPane.showConfirmDialog(this, "Delete this category?", "Confirm", JOptionPane.YES_NO_OPTION) == 0) {
                categoryDAO.delete(categories.get(row).getId(), user.getId());
                loadData();
            }
        });

        bar.add(add); bar.add(edit); bar.add(del);
        return bar;
    }

    private void loadData() {
        categories = categoryDAO.getByUser(user.getId());
        tableModel.setRowCount(0);
        int i = 1;
        for (Category c : categories) {
            tableModel.addRow(new Object[]{i++, c.getName(), c.getType()});
        }
    }

    private void seedDefaultCategories() {
        if (!categories.isEmpty()) return;
        String[][] defaults = {
            {"Food & Dining", "EXPENSE"}, {"Transport", "EXPENSE"}, {"Shopping", "EXPENSE"},
            {"Bills & Utilities", "EXPENSE"}, {"Health", "EXPENSE"}, {"Entertainment", "EXPENSE"},
            {"Salary", "INCOME"}, {"Freelance", "INCOME"}, {"Investment", "INCOME"}
        };
        for (String[] d : defaults) {
            categoryDAO.add(new Category(d[0], d[1], user.getId()));
        }
        loadData();
    }

    private void openForm(Category existing) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            existing == null ? "Add Category" : "Edit Category", true);
        dialog.setSize(340, 220);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CARD_BG);
        form.setBorder(new EmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 4, 8, 4);

        JTextField nameField = UITheme.styledField();
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"EXPENSE", "INCOME"});
        typeBox.setFont(UITheme.FONT_BODY);

        if (existing != null) {
            nameField.setText(existing.getName());
            typeBox.setSelectedItem(existing.getType());
        }

        gbc.gridx = 0; gbc.gridy = 0; form.add(UITheme.mutedLabel("Name"), gbc);
        gbc.gridx = 1; form.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(UITheme.mutedLabel("Type"), gbc);
        gbc.gridx = 1; form.add(typeBox, gbc);

        JButton save = UITheme.primaryButton(existing == null ? "Add" : "Update");
        save.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) { showError("Name is required."); return; }
            Category cat = existing != null ? existing : new Category();
            cat.setName(name);
            cat.setType((String) typeBox.getSelectedItem());
            cat.setUserId(user.getId());
            boolean ok = existing == null ? categoryDAO.add(cat) : categoryDAO.update(cat);
            if (ok) { dialog.dispose(); loadData(); }
            else showError("Operation failed.");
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
