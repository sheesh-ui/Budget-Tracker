package budgettrackingsystem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BudgetDAO {
    public static List<Budget> getBudgetsForUser(int userId) throws SQLException {
        String sql = "SELECT * FROM budgets WHERE user_id = ? ORDER BY date DESC";
        List<Budget> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Budget b = new Budget(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getDate("date"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getDouble("amount"),
                        rs.getString("type")
                    );
                    list.add(b);
                }
            }
        }
        return list;
    }

    public static void addBudget(Budget b) throws SQLException {
        String sql = "INSERT INTO budgets (user_id, date, category, description, amount, type) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, b.getUserId());
            ps.setDate(2, b.getDate());
            ps.setString(3, b.getCategory());
            ps.setString(4, b.getDescription());
            ps.setDouble(5, b.getAmount());
            ps.setString(6, b.getType());
            ps.executeUpdate();
        }
    }

    public static void updateBudget(Budget b) throws SQLException {
        String sql = "UPDATE budgets SET date=?, category=?, description=?, amount=?, type=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, b.getDate());
            ps.setString(2, b.getCategory());
            ps.setString(3, b.getDescription());
            ps.setDouble(4, b.getAmount());
            ps.setString(5, b.getType());
            ps.setInt(6, b.getId());
            ps.executeUpdate();
        }
    }

    public static void deleteBudget(int id) throws SQLException {
        String sql = "DELETE FROM budgets WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public static double getTotalIncome(int userId) throws SQLException {
    String sql = "SELECT IFNULL(SUM(amount),0) FROM budgets WHERE user_id = ? AND type='INCOME'";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, userId);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        }
    }
    return 0;
}

    public static double getTotalExpense(int userId) throws SQLException {
    String sql = "SELECT IFNULL(SUM(amount),0) FROM budgets WHERE user_id = ? AND type='EXPENSE'";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, userId);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        }
    }
    return 0;
    }
}