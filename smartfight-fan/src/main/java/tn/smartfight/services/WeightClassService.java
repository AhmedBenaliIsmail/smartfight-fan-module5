package tn.smartfight.services;

import tn.smartfight.database.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WeightClassService {

    private final Connection conn;

    public WeightClassService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Returns all weight classes.
     */
    public List<java.util.Map<String, Object>> getAllWeightClasses() {
        List<java.util.Map<String, Object>> list = new ArrayList<>();
        String sql = """
                SELECT id, name, min_weight, max_weight
                FROM weight_class
                ORDER BY min_weight ASC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                java.util.Map<String, Object> wc = new java.util.HashMap<>();
                wc.put("id", rs.getInt("id"));
                wc.put("name", rs.getString("name"));
                wc.put("min_weight", rs.getDouble("min_weight"));
                wc.put("max_weight", rs.getDouble("max_weight"));
                list.add(wc);
            }
        } catch (SQLException e) {
            System.err.println("[WeightClassService] getAllWeightClasses: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns weight classes by discipline.
     */
    public List<java.util.Map<String, Object>> getWeightClassesByDiscipline(int disciplineId) {
        List<java.util.Map<String, Object>> list = new ArrayList<>();
        String sql = """
                SELECT id, name, min_weight, max_weight
                FROM weight_class
                ORDER BY min_weight ASC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.util.Map<String, Object> wc = new java.util.HashMap<>();
                    wc.put("id", rs.getInt("id"));
                    wc.put("name", rs.getString("name"));
                    wc.put("min_weight", rs.getDouble("min_weight"));
                    wc.put("max_weight", rs.getDouble("max_weight"));
                    list.add(wc);
                }
            }
        } catch (SQLException e) {
            System.err.println("[WeightClassService] getWeightClassesByDiscipline: " + e.getMessage());
        }
        return list;
    }

    /**
     * Gets single weight class by ID.
     */
    public java.util.Map<String, Object> getWeightClassById(int id) {
        String sql = """
                SELECT id, name, min_weight, max_weight
                FROM weight_class
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    java.util.Map<String, Object> wc = new java.util.HashMap<>();
                    wc.put("id", rs.getInt("id"));
                    wc.put("name", rs.getString("name"));
                    wc.put("min_weight", rs.getDouble("min_weight"));
                    wc.put("max_weight", rs.getDouble("max_weight"));
                    return wc;
                }
            }
        } catch (SQLException e) {
            System.err.println("[WeightClassService] getWeightClassById: " + e.getMessage());
        }
        return null;
    }

    /**
     * Determines appropriate weight class for a fighter.
     */
    public java.util.Map<String, Object> determineWeightClass(double weight, int disciplineId) {
        String sql = """
                SELECT id, name, min_weight, max_weight
                FROM weight_class
                WHERE min_weight <= ? AND max_weight >= ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // Current schema does not link weight classes to discipline.
            ps.setDouble(1, weight);
            ps.setDouble(2, weight);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    java.util.Map<String, Object> wc = new java.util.HashMap<>();
                    wc.put("id", rs.getInt("id"));
                    wc.put("name", rs.getString("name"));
                    wc.put("min_weight", rs.getDouble("min_weight"));
                    wc.put("max_weight", rs.getDouble("max_weight"));
                    return wc;
                }
            }
        } catch (SQLException e) {
            System.err.println("[WeightClassService] determineWeightClass: " + e.getMessage());
        }
        return null;
    }

    /**
     * Gets fighters in a specific weight class.
     */
    public List<java.util.Map<String, Object>> getFightersInWeightClass(int weightClassId) {
        List<java.util.Map<String, Object>> list = new ArrayList<>();
        String sql = """
                SELECT f.id, CONCAT(u.first_name, ' ', u.last_name) as name, 
                       f.wins, f.losses, f.status
                FROM fighter f
                JOIN user u ON f.user_id = u.id
                WHERE f.weight_class_id = ? AND f.status = 'ACTIVE'
                ORDER BY f.wins DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, weightClassId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.util.Map<String, Object> fighter = new java.util.HashMap<>();
                    fighter.put("id", rs.getInt("id"));
                    fighter.put("name", rs.getString("name"));
                    fighter.put("record", rs.getInt("wins") + "-" + rs.getInt("losses"));
                    fighter.put("status", rs.getString("status"));
                    list.add(fighter);
                }
            }
        } catch (SQLException e) {
            System.err.println("[WeightClassService] getFightersInWeightClass: " + e.getMessage());
        }
        return list;
    }
}


