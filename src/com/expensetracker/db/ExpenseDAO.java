package com.expensetracker.db;

import com.expensetracker.model.Expense;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDAO {

    public boolean add(Expense expense) {
        String sql = "INSERT INTO expenses (user_id, category_id, title, amount, type, date, note) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, expense.getUserId());
            ps.setInt(2, expense.getCategoryId());
            ps.setString(3, expense.getTitle());
            ps.setBigDecimal(4, expense.getAmount());
            ps.setString(5, expense.getType());
            ps.setDate(6, expense.getDate());
            ps.setString(7, expense.getNote());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Expense> getByUser(int userId) {
        List<Expense> list = new ArrayList<>();
        String sql = "SELECT e.*, c.name AS category_name FROM expenses e " +
                     "JOIN categories c ON e.category_id = c.id " +
                     "WHERE e.user_id = ? ORDER BY e.date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Expense> getByUserAndMonth(int userId, int month, int year) {
        List<Expense> list = new ArrayList<>();
        String sql = "SELECT e.*, c.name AS category_name FROM expenses e " +
                     "JOIN categories c ON e.category_id = c.id " +
                     "WHERE e.user_id = ? AND MONTH(e.date) = ? AND YEAR(e.date) = ? ORDER BY e.date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean update(Expense expense) {
        String sql = "UPDATE expenses SET category_id=?, title=?, amount=?, type=?, date=?, note=? WHERE id=? AND user_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, expense.getCategoryId());
            ps.setString(2, expense.getTitle());
            ps.setBigDecimal(3, expense.getAmount());
            ps.setString(4, expense.getType());
            ps.setDate(5, expense.getDate());
            ps.setString(6, expense.getNote());
            ps.setInt(7, expense.getId());
            ps.setInt(8, expense.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id, int userId) {
        String sql = "DELETE FROM expenses WHERE id = ? AND user_id = ?";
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

    public BigDecimal getTotalByType(int userId, String type, int month, int year) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE user_id=? AND type=? AND MONTH(date)=? AND YEAR(date)=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, type);
            ps.setInt(3, month);
            ps.setInt(4, year);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    public List<Object[]> getCategorySummary(int userId, String type, int month, int year) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT c.name, SUM(e.amount) FROM expenses e " +
                     "JOIN categories c ON e.category_id = c.id " +
                     "WHERE e.user_id=? AND e.type=? AND MONTH(e.date)=? AND YEAR(e.date)=? " +
                     "GROUP BY c.name ORDER BY SUM(e.amount) DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, type);
            ps.setInt(3, month);
            ps.setInt(4, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Object[]{rs.getString(1), rs.getBigDecimal(2)});
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Expense mapRow(ResultSet rs) throws SQLException {
        Expense e = new Expense();
        e.setId(rs.getInt("id"));
        e.setUserId(rs.getInt("user_id"));
        e.setCategoryId(rs.getInt("category_id"));
        e.setCategoryName(rs.getString("category_name"));
        e.setTitle(rs.getString("title"));
        e.setAmount(rs.getBigDecimal("amount"));
        e.setType(rs.getString("type"));
        e.setDate(rs.getDate("date"));
        e.setNote(rs.getString("note"));
        e.setCreatedAt(rs.getTimestamp("created_at"));
        return e;
    }
}
