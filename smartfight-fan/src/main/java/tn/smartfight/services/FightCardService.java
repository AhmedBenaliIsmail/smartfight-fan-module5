package tn.smartfight.services;

import tn.smartfight.database.DBConnection;
import tn.smartfight.models.FightCard;
import tn.smartfight.models.FightResult;
import tn.smartfight.models.FightStatsRow;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FightCardService {

    private final Connection conn;

    public FightCardService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Returns accepted match proposals for a specific event, enriched with fighter details.
     */
    public List<FightCard> getFightCardForEvent(int eventId) {
        List<FightCard> list = new ArrayList<>();
        String sql = """
                SELECT mp.id AS match_id, mp.event_id,
                       e.name AS event_name,
                       mp.compatibility, mp.status, mp.notes,
                       -- Fighter 1 (Red corner)
                       f1.id  AS f1_id,
                       u1.first_name AS f1_first, u1.last_name AS f1_last,
                       f1.nickname   AS f1_nick,
                       f1.wins AS f1_w, f1.losses AS f1_l, f1.draws AS f1_d,
                       wc1.name AS f1_wc,
                       -- Fighter 2 (Blue corner)
                       f2.id  AS f2_id,
                       u2.first_name AS f2_first, u2.last_name AS f2_last,
                       f2.nickname   AS f2_nick,
                       f2.wins AS f2_w, f2.losses AS f2_l, f2.draws AS f2_d,
                       wc2.name AS f2_wc
                FROM match_proposal mp
                JOIN event   e   ON mp.event_id    = e.id
                JOIN fighter f1  ON mp.fighter1_id = f1.id
                JOIN user    u1  ON f1.user_id      = u1.id
                LEFT JOIN weight_class wc1 ON f1.weight_class_id = wc1.id
                JOIN fighter f2  ON mp.fighter2_id = f2.id
                JOIN user    u2  ON f2.user_id      = u2.id
                LEFT JOIN weight_class wc2 ON f2.weight_class_id = wc2.id
                WHERE mp.event_id = ? AND mp.status = 'ACCEPTED'
                ORDER BY mp.compatibility DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FightCard fc = new FightCard();
                    fc.setMatchId(rs.getInt("match_id"));
                    fc.setEventId(rs.getInt("event_id"));
                    fc.setEventName(rs.getString("event_name"));
                    fc.setCompatibility(rs.getDouble("compatibility"));
                    fc.setStatus(rs.getString("status"));
                    fc.setNotes(rs.getString("notes"));

                    fc.setFighter1Id(rs.getInt("f1_id"));
                    fc.setFighter1Name(rs.getString("f1_first") + " " + rs.getString("f1_last"));
                    fc.setFighter1Nickname(rs.getString("f1_nick"));
                    int w1 = rs.getInt("f1_w"), l1 = rs.getInt("f1_l"), d1 = rs.getInt("f1_d");
                    fc.setFighter1Record(w1 + "-" + l1 + "-" + d1);
                    fc.setFighter1WeightClass(rs.getString("f1_wc"));

                    fc.setFighter2Id(rs.getInt("f2_id"));
                    fc.setFighter2Name(rs.getString("f2_first") + " " + rs.getString("f2_last"));
                    fc.setFighter2Nickname(rs.getString("f2_nick"));
                    int w2 = rs.getInt("f2_w"), l2 = rs.getInt("f2_l"), d2 = rs.getInt("f2_d");
                    fc.setFighter2Record(w2 + "-" + l2 + "-" + d2);
                    fc.setFighter2WeightClass(rs.getString("f2_wc"));

                    list.add(fc);
                }
            }
        } catch (SQLException e) {
            System.err.println("[FightCardService] getFightCardForEvent: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns completed fight results for an event (past bouts).
     */
    public List<FightResult> getResultsForEvent(int eventId) {
        List<FightResult> list = new ArrayList<>();
        String sql = """
                SELECT fr.id, fr.event_id, e.name AS event_name,
                       fr.fighter_red_id, fr.fighter_blue_id,
                       CONCAT(ur.first_name,' ',ur.last_name) AS red_name,
                       CONCAT(ub.first_name,' ',ub.last_name) AS blue_name,
                       CONCAT(uw.first_name,' ',uw.last_name) AS winner_name,
                       fr.method, fr.round_ended, fr.time_ended, fr.fight_date
                FROM fight_result fr
                JOIN event   e   ON fr.event_id        = e.id
                JOIN fighter fr2 ON fr.fighter_red_id  = fr2.id
                JOIN user    ur  ON fr2.user_id         = ur.id
                JOIN fighter fb  ON fr.fighter_blue_id = fb.id
                JOIN user    ub  ON fb.user_id          = ub.id
                LEFT JOIN fighter fw ON fr.winner_id   = fw.id
                LEFT JOIN user    uw ON fw.user_id      = uw.id
                WHERE fr.event_id = ?
                ORDER BY fr.fight_date DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FightResult r = new FightResult();
                    r.setId(rs.getInt("id"));
                    r.setEventId(rs.getInt("event_id"));
                    r.setEventName(rs.getString("event_name"));
                    r.setFighterRedId(rs.getInt("fighter_red_id"));
                    r.setFighterBlueId(rs.getInt("fighter_blue_id"));
                    r.setFighterRedName(rs.getString("red_name"));
                    r.setFighterBlueName(rs.getString("blue_name"));
                    r.setWinnerName(rs.getString("winner_name"));
                    r.setMethod(rs.getString("method"));
                    int round = rs.getInt("round_ended");
                    r.setRoundEnded(rs.wasNull() ? null : round);
                    r.setTimeEnded(rs.getString("time_ended"));
                    Date fd = rs.getDate("fight_date");
                    r.setFightDate(fd != null ? fd.toLocalDate() : null);
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            System.err.println("[FightCardService] getResultsForEvent: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns joined rows for stats tab (fighter names + metrics) in one query.
     */
    public List<FightStatsRow> getStatsRowsForEvent(int eventId) {
        List<FightStatsRow> rows = new ArrayList<>();
        String sql = """
                SELECT fr.id AS fight_result_id,
                       CONCAT(ur.first_name,' ',ur.last_name) AS red_name,
                       CONCAT(ub.first_name,' ',ub.last_name) AS blue_name,
                       fs.fighter_id,
                       CONCAT(uf.first_name,' ',uf.last_name) AS fighter_name,
                       CASE WHEN fs.fighter_id = fr.fighter_red_id THEN 'RED' ELSE 'BLUE' END AS corner,
                       fs.strikes_landed,
                       fs.strikes_thrown,
                       fs.takedowns,
                       fs.submissions,
                       fs.knockdowns
                FROM fight_result fr
                JOIN fighter frd ON fr.fighter_red_id = frd.id
                JOIN user ur ON frd.user_id = ur.id
                JOIN fighter fbd ON fr.fighter_blue_id = fbd.id
                JOIN user ub ON fbd.user_id = ub.id
                JOIN fight_statistic fs ON fs.fight_result_id = fr.id
                JOIN fighter ff ON fs.fighter_id = ff.id
                JOIN user uf ON ff.user_id = uf.id
                WHERE fr.event_id = ?
                ORDER BY fr.fight_date DESC, fr.id DESC, corner DESC
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FightStatsRow row = new FightStatsRow();
                    row.setFightResultId(rs.getInt("fight_result_id"));
                    row.setFightLabel(rs.getString("red_name") + " vs " + rs.getString("blue_name"));
                    row.setFighterId(rs.getInt("fighter_id"));
                    row.setFighterName(rs.getString("fighter_name"));
                    row.setCorner(rs.getString("corner"));
                    row.setStrikesLanded(rs.getInt("strikes_landed"));
                    row.setStrikesThrown(rs.getInt("strikes_thrown"));
                    row.setTakedowns(rs.getInt("takedowns"));
                    row.setSubmissions(rs.getInt("submissions"));
                    row.setKnockdowns(rs.getInt("knockdowns"));
                    rows.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("[FightCardService] getStatsRowsForEvent: " + e.getMessage());
        }

        return rows;
    }
}
