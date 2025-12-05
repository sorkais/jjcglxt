package com.jjcglxt.db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import org.mindrot.jbcrypt.BCrypt;

public class Database {
    private static final String DB_PATH = "data" + File.separator + "furniture_store.db";
    private static final String JDBC_URL = "jdbc:sqlite:" + DB_PATH;

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL);
    }

    public static void init() {
        try {
            File dir = new File("data");
            if (!dir.exists()) dir.mkdirs();
            try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "username TEXT UNIQUE NOT NULL," +
                        "password_hash TEXT NOT NULL," +
                        "role TEXT NOT NULL," +
                        "created_at TEXT NOT NULL)");
                st.executeUpdate("CREATE TABLE IF NOT EXISTS furniture (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT NOT NULL," +
                        "category TEXT," +
                        "price REAL NOT NULL," +
                        "stock INTEGER NOT NULL," +
                        "description TEXT," +
                        "user_id INTEGER," +
                        "created_at TEXT NOT NULL," +
                        "updated_at TEXT NOT NULL)");
                st.executeUpdate("CREATE TABLE IF NOT EXISTS sales (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "furniture_id INTEGER NOT NULL," +
                        "user_id INTEGER NOT NULL," +
                        "quantity INTEGER NOT NULL," +
                        "created_at TEXT NOT NULL)");
            }
            try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
                try (ResultSet rs = st.executeQuery("PRAGMA table_info(furniture)")) {
                    boolean hasUserId = false;
                    while (rs.next()) {
                        if ("user_id".equalsIgnoreCase(rs.getString("name"))) { hasUserId = true; break; }
                    }
                    if (!hasUserId) {
                        st.executeUpdate("ALTER TABLE furniture ADD COLUMN user_id INTEGER");
                        Integer adminId = null;
                        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM users WHERE username=? LIMIT 1")) {
                            ps.setString(1, "admin");
                            try (ResultSet r2 = ps.executeQuery()) {
                                if (r2.next()) adminId = r2.getInt(1);
                            }
                        }
                        if (adminId != null) {
                            try (PreparedStatement up = conn.prepareStatement("UPDATE furniture SET user_id=? WHERE user_id IS NULL")) {
                                up.setInt(1, adminId);
                                up.executeUpdate();
                            }
                        }
                    }
                }
            }
            try (Connection conn = getConnection()) {
                try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE username = ?")) {
                    ps.setString(1, "admin");
                    try (ResultSet rs = ps.executeQuery()) {
                        boolean exists = rs.next() && rs.getInt(1) > 0;
                        if (!exists) {
                            String hash = BCrypt.hashpw("admin123", BCrypt.gensalt());
                            try (PreparedStatement ins = conn.prepareStatement("INSERT INTO users(username,password_hash,role,created_at) VALUES(?,?,?,?)")) {
                                ins.setString(1, "admin");
                                ins.setString(2, hash);
                                ins.setString(3, "管理员");
                                ins.setString(4, LocalDateTime.now().toString());
                                ins.executeUpdate();
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

