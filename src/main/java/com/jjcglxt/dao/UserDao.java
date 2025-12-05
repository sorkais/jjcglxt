package com.jjcglxt.dao;

import com.jjcglxt.db.Database;
import com.jjcglxt.model.Role;
import com.jjcglxt.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

public class UserDao {
    public Optional<User> findByUsername(String username) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT id, username, password_hash, role, created_at FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            Role.fromString(rs.getString("role")),
                            LocalDateTime.parse(rs.getString("created_at"))
                    );
                    return Optional.of(u);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public User create(String username, String passwordHash, Role role) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("INSERT INTO users(username,password_hash,role,created_at) VALUES(?,?,?,?)")) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, role.toString());
            ps.setString(4, LocalDateTime.now().toString());
            ps.executeUpdate();
            return findByUsername(username).orElseThrow();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<User> list(String keyword) {
        List<User> list = new ArrayList<>();
        String sql = (keyword == null || keyword.isBlank()) ?
                "SELECT id,username,password_hash,role,created_at FROM users ORDER BY id DESC" :
                "SELECT id,username,password_hash,role,created_at FROM users WHERE username LIKE ? ORDER BY id DESC";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!(keyword == null || keyword.isBlank())) ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            Role.fromString(rs.getString("role")),
                            LocalDateTime.parse(rs.getString("created_at"))
                    ));
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public void deleteById(int id) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void updateRole(int id, Role role) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("UPDATE users SET role=? WHERE id=?")) {
            ps.setString(1, role.toString());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void updatePassword(int id, String passwordHash) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("UPDATE users SET password_hash=? WHERE id=?")) {
            ps.setString(1, passwordHash);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public User createWithPlainPassword(String username, String password, Role role) {
        String hash = org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt());
        return create(username, hash, role);
    }
}

