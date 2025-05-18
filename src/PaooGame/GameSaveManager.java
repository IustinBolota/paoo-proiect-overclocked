package PaooGame;

import java.sql.*;
import java.util.ArrayList;

public class GameSaveManager {
    private static final String DB_URL = "jdbc:sqlite:game_saves.db";

    public GameSaveManager() {
            try {
                Class.forName("org.sqlite.JDBC");
                System.out.println("Driver SQLite încărcat.");
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS saves (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT UNIQUE," +
                    "level INTEGER," +
                    "heroX REAL," +
                    "heroY REAL," +
                    "hitsTaken INTEGER)";
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Working directory: " + System.getProperty("user.dir"));
    }

    public void saveGame(String name, int level, float heroX, float heroY, int hitsTaken) {
        String sql = "INSERT OR REPLACE INTO saves(name, level, heroX, heroY, hitsTaken) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, level);
            pstmt.setFloat(3, heroX);
            pstmt.setFloat(4, heroY);
            pstmt.setInt(5, hitsTaken);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<String> getSaveNames() {
        ArrayList<String> names = new ArrayList<>();
        String sql = "SELECT name FROM saves";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return names;
    }

    public SavedGame loadGame(String name) {
        String sql = "SELECT * FROM saves WHERE name = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new SavedGame(
                            rs.getInt("level"),
                            rs.getFloat("heroX"),
                            rs.getFloat("heroY"),
                            rs.getInt("hitsTaken")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static class SavedGame {
        public final int level;
        public final float heroX, heroY;
        public final int hitsTaken;

        public SavedGame(int level, float heroX, float heroY, int hitsTaken) {
            this.level = level;
            this.heroX = heroX;
            this.heroY = heroY;
            this.hitsTaken = hitsTaken;
        }
    }
}
