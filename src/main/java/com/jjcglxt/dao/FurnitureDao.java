package com.jjcglxt.dao;

import com.jjcglxt.db.Database;
import com.jjcglxt.model.Furniture;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FurnitureDao {
    public List<Furniture> list(String keyword, Integer userIdFilter) {
        List<Furniture> list = new ArrayList<>();
        String base = "SELECT f.id,f.name,f.category,f.price,f.stock,f.description,f.user_id,u.username AS owner_name,f.created_at,f.updated_at, IFNULL(SUM(s.quantity),0) AS sold_qty FROM furniture f LEFT JOIN sales s ON s.furniture_id=f.id LEFT JOIN users u ON f.user_id=u.id";
        String where = "";
        if (!(keyword == null || keyword.isBlank())) {
            where += (where.isEmpty()?" WHERE ":" AND ") + "(name LIKE ? OR category LIKE ?)";
        }
        if (userIdFilter != null) {
            where += (where.isEmpty()?" WHERE ":" AND ") + "f.user_id = ?";
        }
        String sql = base + where + " GROUP BY f.id ORDER BY f.id DESC";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            if (!(keyword == null || keyword.isBlank())) {
                String k = "%" + keyword + "%";
                ps.setString(idx++, k);
                ps.setString(idx++, k);
            }
            if (userIdFilter != null) {
                ps.setInt(idx++, userIdFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Furniture f = new Furniture(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getDouble("price"),
                            rs.getInt("stock"),
                            rs.getString("description"),
                            rs.getInt("user_id"),
                            LocalDateTime.parse(rs.getString("created_at")),
                            LocalDateTime.parse(rs.getString("updated_at"))
                    );
                    f.setSoldCount(rs.getInt("sold_qty"));
                    f.setOwnerUsername(rs.getString("owner_name"));
                    list.add(f);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public Furniture insert(Furniture f) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("INSERT INTO furniture(name,category,price,stock,description,user_id,created_at,updated_at) VALUES(?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            LocalDateTime now = LocalDateTime.now();
            ps.setString(1, f.getName());
            ps.setString(2, f.getCategory());
            ps.setDouble(3, f.getPrice());
            ps.setInt(4, f.getStock());
            ps.setString(5, f.getDescription());
            ps.setInt(6, f.getUserId() == null ? 0 : f.getUserId());
            ps.setString(7, now.toString());
            ps.setString(8, now.toString());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) f.setId(keys.getInt(1));
            }
            f.setCreatedAt(now);
            f.setUpdatedAt(now);
            return f;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Furniture update(Furniture f) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("UPDATE furniture SET name=?,category=?,price=?,stock=?,description=?,updated_at=? WHERE id=?")) {
            LocalDateTime now = LocalDateTime.now();
            ps.setString(1, f.getName());
            ps.setString(2, f.getCategory());
            ps.setDouble(3, f.getPrice());
            ps.setInt(4, f.getStock());
            ps.setString(5, f.getDescription());
            ps.setString(6, now.toString());
            ps.setInt(7, f.getId());
            ps.executeUpdate();
            f.setUpdatedAt(now);
            return f;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateStock(int id, int newStock) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("UPDATE furniture SET stock=?, updated_at=? WHERE id=?")) {
            ps.setInt(1, newStock);
            ps.setString(2, LocalDateTime.now().toString());
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void delete(int id) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM furniture WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

