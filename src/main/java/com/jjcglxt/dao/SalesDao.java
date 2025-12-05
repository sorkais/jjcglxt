package com.jjcglxt.dao;

import com.jjcglxt.db.Database;
import com.jjcglxt.model.SaleRecord;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SalesDao {
    public void createSale(int furnitureId, int userId, int quantity) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("INSERT INTO sales(furniture_id,user_id,quantity,created_at) VALUES(?,?,?,?)")) {
            ps.setInt(1, furnitureId);
            ps.setInt(2, userId);
            ps.setInt(3, quantity);
            ps.setString(4, LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<SaleRecord> list(Boolean adminView, Integer userIdFilter) {
        List<SaleRecord> list = new ArrayList<>();
        String base = "SELECT s.id, s.furniture_id, f.name AS furniture_name, s.user_id, u.username, s.quantity, s.created_at " +
                "FROM sales s JOIN furniture f ON s.furniture_id=f.id JOIN users u ON s.user_id=u.id";
        String where = "";
        if (adminView == null || !adminView) {
            where = " WHERE s.user_id = ?";
        }
        String sql = base + where + " ORDER BY s.id DESC";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (adminView == null || !adminView) ps.setInt(1, userIdFilter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new SaleRecord(
                            rs.getInt("id"),
                            rs.getInt("furniture_id"),
                            rs.getString("furniture_name"),
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getInt("quantity"),
                            LocalDateTime.parse(rs.getString("created_at"))
                    ));
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }
}

