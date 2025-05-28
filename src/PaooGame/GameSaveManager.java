package PaooGame;

import PaooGame.Graphics.Camera;
import PaooGame.Items.*;
import PaooGame.Items.Character;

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
                    "hitsTaken INTEGER," +
                    "score)";
            stmt.execute(sql);
            String createEnemiesTable = "CREATE TABLE IF NOT EXISTS enemies (\n" +
                    "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                    "    save_name TEXT,\n" +
                    "    level INTEGER,\n" +
                    "    x REAL,\n" +
                    "    y REAL,\n" +
                    "    xStart REAL,\n"+
                    "    hitsTaken INTEGER,\n" +
                    "    type TEXT,\n" +
                    "    FOREIGN KEY (save_name) REFERENCES saves(name))";
            stmt.execute(createEnemiesTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Working directory: " + System.getProperty("user.dir"));
    }

    public void saveGame(String name, int level, float heroX, float heroY, int hitsTaken, int score) {
        String sql = "INSERT OR REPLACE INTO saves(name, level, heroX, heroY, hitsTaken, score) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, level);
            pstmt.setFloat(3, heroX);
            pstmt.setFloat(4, heroY);
            pstmt.setInt(5, hitsTaken);
            pstmt.setInt(6, score);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void saveEnemies(String saveName, int level, ArrayList<EnemyRifle> enemies) {
        String deleteSQL = "DELETE FROM enemies WHERE save_name = ? AND level = ?";
        String insertSQL = "INSERT INTO enemies(save_name, level, x, y, xStart, hitsTaken, type) VALUES(?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement deleteStmt = conn.prepareStatement(deleteSQL);
             PreparedStatement insertStmt = conn.prepareStatement(insertSQL)) {

            deleteStmt.setString(1, saveName);
            deleteStmt.setInt(2, level);
            deleteStmt.executeUpdate();

            for (EnemyRifle enemy : enemies) {
                insertStmt.setString(1, saveName);
                insertStmt.setInt(2, level);
                insertStmt.setFloat(3, enemy.GetX());
                insertStmt.setFloat(4, enemy.GetY());
                insertStmt.setFloat(5, enemy.getxStart());
                insertStmt.setInt(6, enemy.getHitsTaken());
                insertStmt.setString(7, enemy.getType());
                insertStmt.addBatch();
            }
            insertStmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void saveRockets(String saveName, int level, ArrayList<EnemyRocket> enemies) {
        String deleteSQL = "DELETE FROM enemies WHERE save_name = ? AND level = ? AND type = ?";
        String insertSQL = "INSERT INTO enemies(save_name, level, x, y, hitsTaken, type) VALUES(?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement deleteStmt = conn.prepareStatement(deleteSQL);
             PreparedStatement insertStmt = conn.prepareStatement(insertSQL)) {

            deleteStmt.setString(1, saveName);
            deleteStmt.setInt(2, level);
            deleteStmt.setString(3,"EnemyRocket");
            deleteStmt.executeUpdate();

            for (EnemyRocket enemy : enemies) {
                insertStmt.setString(1, saveName);
                insertStmt.setInt(2, level);
                insertStmt.setFloat(3, enemy.GetX());
                insertStmt.setFloat(4, enemy.GetY());
                insertStmt.setInt(5, enemy.getHitsTaken());
                insertStmt.setString(6, enemy.getType());
                insertStmt.addBatch();
            }
            insertStmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void saveAsteroids(String saveName, int level, ArrayList<Asteroid> enemies) {
        String deleteSQL = "DELETE FROM enemies WHERE save_name = ? AND level = ? AND type = ?";
        String insertSQL = "INSERT INTO enemies(save_name, level, x, y, hitsTaken, type) VALUES(?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement deleteStmt = conn.prepareStatement(deleteSQL);
             PreparedStatement insertStmt = conn.prepareStatement(insertSQL)) {

            deleteStmt.setString(1, saveName);
            deleteStmt.setInt(2, level);
            deleteStmt.setString(3,"Asteroid");
            deleteStmt.executeUpdate();

            for (Asteroid enemy : enemies) {
                insertStmt.setString(1, saveName);
                insertStmt.setInt(2, level);
                insertStmt.setFloat(3, enemy.GetX());
                insertStmt.setFloat(4, enemy.GetY());
                insertStmt.setInt(5, enemy.getHitsTaken());
                insertStmt.setString(6, enemy.getType()); // sau alt tip, în funcție de clasă
                insertStmt.addBatch();
            }
            insertStmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void saveSlayer(String saveName, int level, FinalEnemy enemy){
        String deleteSQL = "DELETE FROM enemies WHERE save_name = ? AND level = ? AND type = ?";
        String insertSQL = "INSERT INTO enemies(save_name, level, x, y, hitsTaken, type) VALUES(?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement deleteStmt = conn.prepareStatement(deleteSQL);
             PreparedStatement insertStmt = conn.prepareStatement(insertSQL)) {

            deleteStmt.setString(1, saveName);
            deleteStmt.setInt(2, level);
            deleteStmt.setString(3,"FinalEnemy");
            deleteStmt.executeUpdate();
            insertStmt.setString(1, saveName);
            insertStmt.setInt(2, level);
            insertStmt.setFloat(3, enemy.GetX());
            insertStmt.setFloat(4, enemy.GetY());
            insertStmt.setInt(5, enemy.getHitsTaken());
            insertStmt.setString(6, enemy.getType()); // sau alt tip, în funcție de clasă
            insertStmt.addBatch();
            insertStmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public FinalEnemy loadSlayer(String saveName, int level, RefLinks refLink, Camera camera, Character hero){
        String sql = "SELECT * FROM enemies WHERE save_name = ? AND level = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, saveName);
            pstmt.setInt(2, level);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                float x = rs.getFloat("x");
                float y = rs.getFloat("y");
                float xStart = rs.getFloat("xStart");
                int hits = rs.getInt("hitsTaken");
                String type = rs.getString("type");

                // Adaptează pentru alți inamici în funcție de tip și nivel
                if ("FinalEnemy".equals(type) && level == 3) {
                    FinalEnemy enemy =  new FinalEnemy(refLink, x, y, camera, hero);
                    enemy.setHitsTaken(hits);
                    System.out.println("Loading enemies for save: " + saveName + ", level: " + level);
                    System.out.println("Found enemy type: " + type + " at (" + x + ", " + y + ")");
                    return enemy;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public ArrayList<EnemyRifle> loadEnemies(String saveName, int level, RefLinks refLink, Camera camera, Character hero) {
        ArrayList<EnemyRifle> enemies = new ArrayList<>();
        String sql = "SELECT * FROM enemies WHERE save_name = ? AND level = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, saveName);
            pstmt.setInt(2, level);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                float x = rs.getFloat("x");
                float y = rs.getFloat("y");
                float xStart = rs.getFloat("xStart");
                int hits = rs.getInt("hitsTaken");
                String type = rs.getString("type");

                // Adaptează pentru alți inamici în funcție de tip și nivel
                if ("EnemyRifle".equals(type) && level == 1) {
                    Factory factory = new EnemyFactory();
                    EnemyRifle enemy = (EnemyRifle) factory.createEnemy("EnemyRifle",refLink, x, y, camera, hero);
                    enemy.setHitsTaken(hits);
                    enemy.setxStart(xStart);
                    enemy.setxEnd();
                    enemies.add(enemy);
                    System.out.println("Loading enemies for save: " + saveName + ", level: " + level);
                    System.out.println("Found enemy type: " + type + " at (" + x + ", " + y + ")");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return enemies;
    }

    public ArrayList<EnemyRocket> loadRockets(String saveName, int level, RefLinks refLink, Camera camera, Character hero) {
        ArrayList<EnemyRocket> enemies = new ArrayList<>();
        String sql = "SELECT * FROM enemies WHERE save_name = ? AND level = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, saveName);
            pstmt.setInt(2, level);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                float x = rs.getFloat("x");
                float y = rs.getFloat("y");
                int hits = rs.getInt("hitsTaken");
                String type = rs.getString("type");

                // Adaptează pentru alți inamici în funcție de tip și nivel
                if ("EnemyRocket".equals(type) && level == 1) {
                    Factory factory = new EnemyFactory();
                    EnemyRocket enemy = (EnemyRocket) factory.createEnemy("EnemyRocket",refLink, x, y, camera, hero);
                    enemy.setHitsTaken(hits);
                    enemies.add(enemy);
                    System.out.println("Loading enemies for save: " + saveName + ", level: " + level);
                    System.out.println("Found enemy type: " + type + " at (" + x + ", " + y + ")");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return enemies;
    }

    public ArrayList<Asteroid> loadAsterois(String saveName, int level, RefLinks refLink, Camera camera, Character hero) {
        ArrayList<Asteroid> enemies = new ArrayList<>();
        String sql = "SELECT * FROM enemies WHERE save_name = ? AND level = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, saveName);
            pstmt.setInt(2, level);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                float x = rs.getFloat("x");
                float y = rs.getFloat("y");
                int hits = rs.getInt("hitsTaken");
                String type = rs.getString("type");

                // Adaptează pentru alți inamici în funcție de tip și nivel
                if ("Asteroid".equals(type) && level == 2) {
                    Factory factory = new EnemyFactory();
                    Asteroid enemy = (Asteroid) factory.createEnemy("Asteroid",refLink, x, y, camera, hero);
                    enemy.setHitsTaken(hits);
                    enemies.add(enemy);
                    System.out.println("Loading enemies for save: " + saveName + ", level: " + level);
                    System.out.println("Found enemy type: " + type + " at (" + x + ", " + y + ")");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return enemies;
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
                            rs.getInt("hitsTaken"),
                            rs.getInt("score")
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
        public final int score;

        public SavedGame(int level, float heroX, float heroY, int hitsTaken, int score) {
            this.level = level;
            this.heroX = heroX;
            this.heroY = heroY;
            this.hitsTaken = hitsTaken;
            this.score=score;
        }
    }
}
