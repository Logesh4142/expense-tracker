package com.expensetracker;

import com.expensetracker.ui.LoginFrame;
import com.expensetracker.util.UITheme;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        UITheme.applyLookAndFeel();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
