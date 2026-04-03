package com.expensetracker.ui;

import com.expensetracker.db.UserDAO;
import com.expensetracker.model.User;
import com.expensetracker.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();
    private JTabbedPane tabs;

    // Login fields
    private JTextField loginUser;
    private JPasswordField loginPass;

    // Register fields
    private JTextField regName, regUser, regEmail;
    private JPasswordField regPass, regConfirm;

    public LoginFrame() {
        setTitle("Expense Tracker — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(UITheme.BG);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_HEADER);
        tabs.addTab("  Login  ", buildLoginPanel());
        tabs.addTab("  Register  ", buildRegisterPanel());
        tabs.setBackground(UITheme.BG);
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.BG);
        center.setBorder(new EmptyBorder(10, 30, 30, 30));
        center.add(tabs);
        add(center, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(24, 30, 20, 30));

        JLabel logo = new JLabel("💰 Expense Tracker");
        logo.setFont(UITheme.FONT_TITLE);
        logo.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Smart Budget Management");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(200, 220, 255));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 4));
        text.setOpaque(false);
        text.add(logo);
        text.add(sub);
        header.add(text, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;

        JLabel title = UITheme.headerLabel("Welcome Back");
        title.setBorder(new EmptyBorder(10, 0, 6, 0));
        panel.add(title, gbc);

        gbc.gridwidth = 1; gbc.gridy++;
        panel.add(UITheme.mutedLabel("Username"), gbc);
        gbc.gridx = 1;
        loginUser = UITheme.styledField();
        panel.add(loginUser, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(UITheme.mutedLabel("Password"), gbc);
        gbc.gridx = 1;
        loginPass = UITheme.styledPasswordField();
        panel.add(loginPass, gbc);

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        JButton btn = UITheme.primaryButton("Login");
        btn.setPreferredSize(new Dimension(200, 40));
        btn.addActionListener(e -> doLogin());
        panel.add(btn, gbc);

        return panel;
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;

        JLabel title = UITheme.headerLabel("Create Account");
        title.setBorder(new EmptyBorder(10, 0, 6, 0));
        panel.add(title, gbc);

        String[] labels = {"Full Name", "Username", "Email"};
        gbc.gridwidth = 1;
        for (String lbl : labels) {
            gbc.gridx = 0; gbc.gridy++;
            panel.add(UITheme.mutedLabel(lbl), gbc);
            gbc.gridx = 1;
            JTextField f = UITheme.styledField();
            if (lbl.equals("Full Name")) regName = f;
            else if (lbl.equals("Username")) regUser = f;
            else regEmail = f;
            panel.add(f, gbc);
        }

        gbc.gridx = 0; gbc.gridy++;
        panel.add(UITheme.mutedLabel("Password"), gbc);
        gbc.gridx = 1;
        regPass = UITheme.styledPasswordField();
        panel.add(regPass, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(UITheme.mutedLabel("Confirm Password"), gbc);
        gbc.gridx = 1;
        regConfirm = UITheme.styledPasswordField();
        panel.add(regConfirm, gbc);

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        JButton btn = UITheme.accentButton("Register");
        btn.setPreferredSize(new Dimension(200, 40));
        btn.addActionListener(e -> doRegister());
        panel.add(btn, gbc);

        return panel;
    }

    private void doLogin() {
        String username = loginUser.getText().trim();
        String password = new String(loginPass.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }
        User user = userDAO.login(username, password);
        if (user != null) {
            dispose();
            new DashboardFrame(user).setVisible(true);
        } else {
            showError("Invalid username or password.");
        }
    }

    private void doRegister() {
        String name = regName.getText().trim();
        String username = regUser.getText().trim();
        String email = regEmail.getText().trim();
        String pass = new String(regPass.getPassword());
        String confirm = new String(regConfirm.getPassword());

        if (name.isEmpty() || username.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }
        if (!pass.equals(confirm)) {
            showError("Passwords do not match.");
            return;
        }
        if (pass.length() < 6) {
            showError("Password must be at least 6 characters.");
            return;
        }
        if (userDAO.usernameExists(username)) {
            showError("Username already taken.");
            return;
        }
        if (userDAO.emailExists(email)) {
            showError("Email already registered.");
            return;
        }
        User user = new User(username, pass, name, email);
        if (userDAO.register(user)) {
            JOptionPane.showMessageDialog(this, "Account created! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            tabs.setSelectedIndex(0);
        } else {
            showError("Registration failed. Try again.");
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
