package com.expensetracker.db;

import com.expensetracker.model.Budget;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BudgetDAO {

    public boolean save(Budget budget) {
        String check = "SELECT id FROM budgets WHERE user_id=? AND category_id=? AND month=? AND year=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(check)) {
            ps.setInt(1, budget.getUserId());
            ps.setInt(2, budget.getCategoryId());
            ps.setInt(3, budget.getMonth());
            ps.setInt(4, budget.getYear());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String update = "UPDATE budgets SET monthly_limit=? WHERE id=?";
                PreparedStatement up = conn.prepareStatement(update);
                up.setBigDecimal(1, budget.getMonthlyLimit());
                up.setInt(2, rs.getInt("id"));
                return up.executeUpdate() > 0;
            } else {
                String insert = "INSERT INTO budgets (user_id, category_id, monthly_limit, month, year) VALUES (?,?,?,?,?)";
                PreparedStatement in = conn.prepareStatement(insert);
                in.setInt(1, budget.getUserId());
                in.setInt(2, budget.getCategoryId());
                in.setBigDecimal(3, budget.getMonthlyLimit());
                in.setInt(4, budget.getMonth());
                in.setInt(5, budget.getYear());
                return in.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Budget> getByUserAndMonth(int userId, int month, int year) {
        List<Budget> list = new ArrayList<>();
        String sql = "SELECT b.*, c.name AS category_name FROM budgets b " +
                     "JOIN categories c ON b.category_id = c.id " +
                     "WHERE b.user_id=? AND b.month=? AND b.year=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Budget b = new Budget();
                b.setId(rs.getInt("id"));
                b.setUserId(rs.getInt("user_id"));
                b.setCategoryId(rs.getInt("category_id"));
                b.setCategoryName(rs.getString("category_name"));
                b.setMonthlyLimit(rs.getBigDecimal("monthly_limit"));
                b.setMonth(rs.getInt("month"));
                b.setYear(rs.getInt("year"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean delete(int id, int userId) {
        String sql = "DELETE FROM budgets WHERE id=? AND user_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
