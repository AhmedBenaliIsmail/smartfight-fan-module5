package tn.smartfight.services;

import tn.smartfight.database.DBConnection;
import tn.smartfight.models.Ranking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RankingService {

    private final Connection conn;

    public RankingService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Returns all rankings for the current season, optionally filtered by discipline name.
     * Pass null or "All Disciplines" to get everything.
     */
    public List<Ranking> getRankings(String disciplineName) {
        List<Ranking> list = new ArrayList<>();

        boolean filterDiscipline = disciplineName != null
                && !disciplineName.equalsIgnoreCase("All Disciplines");

        String sql = """
                SELECT r.id, r.rank_position, r.points, r.season,
                       u.first_name, u.last_name, f.nickname,
                       d.name AS discipline_name,
                       wc.name AS weight_class,
                       f.wins, f.losses, f.draws,
                       r.fighter_id
                FROM ranking r
                JOIN fighter f      ON r.fighter_id    = f.id
                JOIN user    u      ON f.user_id        = u.id
                LEFT JOIN discipline  d  ON r.discipline_id = d.id
                LEFT JOIN weight_class wc ON f.weight_class_id = wc.id
                """
                + (filterDiscipline ? " WHERE d.name = ? " : "")
                + " ORDER BY r.rank_position ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filterDiscipline) ps.setString(1, disciplineName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ranking rk = new Ranking();
                    rk.setId(rs.getInt("id"));
                    rk.setRankPosition(rs.getInt("rank_position"));
                    rk.setPoints(rs.getDouble("points"));
                    rk.setSeason(rs.getString("season"));
                    rk.setFighterName(rs.getString("first_name") + " " + rs.getString("last_name"));
                    rk.setFighterNickname(rs.getString("nickname"));
                    rk.setDisciplineName(rs.getString("discipline_name"));
                    rk.setWeightClass(rs.getString("weight_class"));
                    int w = rs.getInt("wins"), l = rs.getInt("losses"), d = rs.getInt("draws");
                    rk.setRecord(w + "-" + l + "-" + d);
                    rk.setFighterId(rs.getInt("fighter_id"));
                    list.add(rk);
                }
            }
        } catch (SQLException e) {
            System.err.println("[RankingService] getRankings: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns all distinct discipline names present in the rankings table.
     */
    public List<String> getDisciplineNamesInRankings() {
        List<String> list = new ArrayList<>();
        list.add("All Disciplines");
        String sql = """
                SELECT DISTINCT d.name
                FROM ranking r
                JOIN discipline d ON r.discipline_id = d.id
                ORDER BY d.name
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString("name"));
        } catch (SQLException e) {
            System.err.println("[RankingService] getDisciplineNames: " + e.getMessage());
        }
        return list;
    }
}
