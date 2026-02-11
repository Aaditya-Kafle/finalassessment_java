package quizassessment.util;

import quizassessment.db.DBConnection;
import quizassessment.model.AKCompetitor;

import java.sql.*;
import java.util.*;

/**
 * CompetitorList class that manages a list of competitors and generates reports.
 * 
 * <p>This class provides methods to retrieve competitor data from the CompetitionDB
 * MySQL database, generate full and short details for individual competitors,
 * print all competitor details, and produce statistical summaries including
 * score frequencies.</p>
 * 
 * <p>The class connects to the database using {@link quizassessment.db.DBConnection} and retrieves
 * data from the Users and CompetitorScores tables.</p>
 * 
 * <h2>Overall Score Calculation</h2>
 * <p>Overall scores are calculated using a weighted average method where later 
 * rounds carry more weight to reward improvement:</p>
 * <ul>
 *   <li>Round 1: Weight = 1</li>
 *   <li>Round 2: Weight = 2</li>
 *   <li>Round 3: Weight = 3</li>
 *   <li>Round 4: Weight = 4</li>
 *   <li>Round 5: Weight = 5</li>
 * </ul>
 * <p>Formula: (Score1×1 + Score2×2 + Score3×3 + Score4×4 + Score5×5) / (1+2+3+4+5)</p>
 * 
 * <h2>Usage Example</h2>
 * <pre>
 *     // Get a single competitor
 *     AKCompetitor comp = CompetitorList.getCompetitor(2);
 *     
 *     // Print full details to console
 *     CompetitorList.printFullDetails(2);
 *     
 *     // Print short details to console
 *     CompetitorList.printShortDetails(2);
 *     
 *     // Print statistical summary
 *     CompetitorList.printStatisticalSummary();
 * </pre>
 * 
 * @author AK
 * @version 1.0
 * @see quizassessment.model.AKCompetitor
 * @see quizassessment.db.DBConnection
 */
public class CompetitorList {

    /**
     * Retrieves a AKCompetitor object from the database by competitor ID.
     * Loads scores matching the user's registered level.
     * 
     * @param competitorID the unique ID of the competitor to retrieve
     * @return AKCompetitor object if found, null if not found or on error
     */
    public static AKCompetitor getCompetitor(int competitorID) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT u.userID, u.firstName, u.lastName, u.email, u.password, u.level " +
                         "FROM Users u WHERE u.userID = ? AND u.role = 'Player'";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, competitorID);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return null;

            String userLevel = rs.getString("level");
            AKCompetitor comp = new AKCompetitor(
                rs.getInt("userID"),
                rs.getString("firstName"),
                rs.getString("lastName"),
                rs.getString("email"),
                rs.getString("password"),
                userLevel
            );

            // Load scores for the user's registered level
            loadScoresForLevel(conn, comp, userLevel);
            return comp;

        } catch (SQLException e) {
            System.err.println("Error retrieving competitor: " + e.getMessage());
            return null;
        }
    }

    /**
     * Retrieves a AKCompetitor object from the database by competitor ID and specific level.
     * This allows retrieving scores for any level the competitor has played.
     * 
     * @param competitorID the unique ID of the competitor to retrieve
     * @param level the difficulty level to load scores for
     * @return AKCompetitor object if found, null if not found or on error
     */
    public static AKCompetitor getCompetitor(int competitorID, String level) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT u.userID, u.firstName, u.lastName, u.email, u.password, u.level " +
                         "FROM Users u WHERE u.userID = ? AND u.role = 'Player'";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, competitorID);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return null;

            AKCompetitor comp = new AKCompetitor(
                rs.getInt("userID"),
                rs.getString("firstName"),
                rs.getString("lastName"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getString("level")
            );

            // Load scores for the specified level
            loadScoresForLevel(conn, comp, level);
            return comp;

        } catch (SQLException e) {
            System.err.println("Error retrieving competitor: " + e.getMessage());
            return null;
        }
    }

    /**
     * Helper method to load scores from CompetitorScores for a specific level.
     * 
     * @param conn active database connection
     * @param comp the competitor object to populate scores on
     * @param level the difficulty level to load scores for
     * @throws SQLException if a database error occurs
     */
    private static void loadScoresForLevel(Connection conn, AKCompetitor comp, String level) throws SQLException {
        String scoreSql = "SELECT score1, score2, score3, score4, score5, roundsPlayed " +
                          "FROM CompetitorScores WHERE competitorID = ? AND level = ?";
        PreparedStatement sps = conn.prepareStatement(scoreSql);
        sps.setInt(1, comp.getCompetitorID());
        sps.setString(2, level);
        ResultSet srs = sps.executeQuery();

        if (srs.next()) {
            int rounds = srs.getInt("roundsPlayed");
            if (rounds > 0) {
                comp.setScores(
                    srs.getObject("score1") != null ? srs.getInt("score1") : 0,
                    srs.getObject("score2") != null ? srs.getInt("score2") : 0,
                    srs.getObject("score3") != null ? srs.getInt("score3") : 0,
                    srs.getObject("score4") != null ? srs.getInt("score4") : 0,
                    srs.getObject("score5") != null ? srs.getInt("score5") : 0,
                    rounds
                );
            }
        }
    }

    /**
     * Retrieves all competitors from the database.
     * 
     * <p>For each player, retrieves a competitor object with scores for their
     * registered level. Players with no scores are also included.</p>
     * 
     * @return ArrayList of all AKCompetitor objects, empty list if none found
     */
    public static ArrayList<AKCompetitor> getAllCompetitors() {
        ArrayList<AKCompetitor> competitors = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT userID FROM Users WHERE role = 'Player' ORDER BY userID";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                AKCompetitor comp = getCompetitor(rs.getInt("userID"));
                if (comp != null) competitors.add(comp);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all competitors: " + e.getMessage());
        }
        return competitors;
    }

    /**
     * Retrieves all competitor-level combinations from the database.
     * 
     * <p>A player who has played multiple levels will appear multiple times,
     * once per level they have scores for. This gives a complete view of
     * all scores across all levels.</p>
     * 
     * @return ArrayList of AKCompetitor objects (one per competitor-level pair)
     */
    public static ArrayList<AKCompetitor> getAllCompetitorsAllLevels() {
        ArrayList<AKCompetitor> competitors = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT DISTINCT u.userID, cs.level " +
                         "FROM Users u JOIN CompetitorScores cs ON u.userID = cs.competitorID " +
                         "WHERE u.role = 'Player' ORDER BY u.userID, cs.level";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                AKCompetitor comp = getCompetitor(rs.getInt("userID"), rs.getString("level"));
                if (comp != null) competitors.add(comp);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all competitors all levels: " + e.getMessage());
        }
        return competitors;
    }

    /**
     * Prints full details for a specific competitor to the console.
     * 
     * <p>Output format:</p>
     * <pre>
     * Full Details for CompetitorID 200:
     * CompetitorID 200, name Alice Green. Alice is a Beginner and received these scores: 4, 3, 5, 2, 4.
     * This gives them an overall score of 3.6.
     * </pre>
     * 
     * @param competitorID the unique ID of the competitor
     */
    public static void printFullDetails(int competitorID) {
        AKCompetitor comp = getCompetitor(competitorID);
        if (comp == null) {
            System.out.println("Competitor with ID " + competitorID + " not found.");
            return;
        }
        System.out.println("Full Details for CompetitorID " + competitorID + ":");
        System.out.println(comp.getFullDetails());
    }

    /**
     * Prints short details for a specific competitor to the console.
     * 
     * <p>Output format:</p>
     * <pre>
     * Short Details for CompetitorID 202:
     * CN 202 (CW) has overall score 4.6.
     * </pre>
     * 
     * @param competitorID the unique ID of the competitor
     */
    public static void printShortDetails(int competitorID) {
        AKCompetitor comp = getCompetitor(competitorID);
        if (comp == null) {
            System.out.println("Competitor with ID " + competitorID + " not found.");
            return;
        }
        System.out.println("Short Details for CompetitorID " + competitorID + ":");
        System.out.println(comp.getShortDetails());
    }

    /**
     * Prints full and short details for all competitors in the database.
     * 
     * <p>Iterates through all competitors and prints both full and short
     * details for each one, separated by divider lines.</p>
     */
    public static void printAllCompetitorDetails() {
        ArrayList<AKCompetitor> competitors = getAllCompetitors();
        System.out.println("\n========== ALL COMPETITOR DETAILS ==========\n");

        for (AKCompetitor comp : competitors) {
            System.out.println("Full Details for CompetitorID " + comp.getCompetitorID() + ":");
            System.out.println(comp.getFullDetails());
            System.out.println();
            System.out.println("Short Details for CompetitorID " + comp.getCompetitorID() + ":");
            System.out.println(comp.getShortDetails());
            System.out.println("\n--------------------------------------------\n");
        }
    }

    /**
     * Prints statistical summary to the console including:
     * <ul>
     *   <li>Total number of competitors</li>
     *   <li>Competitor with the highest weighted average score</li>
     *   <li>Frequency table of individual scores</li>
     * </ul>
     * 
     * <p>Example output:</p>
     * <pre>
     * ========== STATISTICAL SUMMARY ==========
     * 
     * Total number of competitors: 4
     * Competitor with the highest score: Carol White with an overall score of 4.6
     * Frequency of individual scores:
     * Score:     2   3   4   5
     * Frequency: 1   6   10  7
     * 
     * ==========================================
     * </pre>
     */
    public static void printStatisticalSummary() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("\n========== STATISTICAL SUMMARY ==========\n");

            // Total number of competitors
            String countSql = "SELECT COUNT(DISTINCT userID) as total FROM Users WHERE role = 'Player'";
            Statement countStmt = conn.createStatement();
            ResultSet countRs = countStmt.executeQuery(countSql);
            countRs.next();
            int totalCompetitors = countRs.getInt("total");
            System.out.println("Total number of competitors: " + totalCompetitors);

            // Competitor with highest overall score (weighted average)
            ArrayList<AKCompetitor> all = getAllCompetitorsAllLevels();
            AKCompetitor highest = null;
            for (AKCompetitor comp : all) {
                if (comp.getRoundsPlayed() > 0 && (highest == null || comp.getOverallScore() > highest.getOverallScore())) {
                    highest = comp;
                }
            }
            if (highest != null) {
                System.out.println("Competitor with the highest score: " + 
                    highest.getName().getFullName() + " with an overall score of " + 
                    highest.getOverallScore());
            }

            // Highest score per level - query DB directly per level
            String[] levels = {"Beginner", "Intermediate", "Advanced"};
            System.out.println("\nHighest score per level:");
            for (String level : levels) {
                AKCompetitor best = null;
                double bestScore = -1;
                String lvlSql = "SELECT u.userID, cs.score1, cs.score2, cs.score3, cs.score4, cs.score5, cs.roundsPlayed " +
                                "FROM Users u JOIN CompetitorScores cs ON u.userID = cs.competitorID " +
                                "WHERE u.role = 'Player' AND cs.level = ? AND cs.roundsPlayed > 0";
                PreparedStatement lvlPs = conn.prepareStatement(lvlSql);
                lvlPs.setString(1, level);
                ResultSet lvlRs = lvlPs.executeQuery();
                while (lvlRs.next()) {
                    int rounds = lvlRs.getInt("roundsPlayed");
                    int[] sc = {lvlRs.getInt("score1"), lvlRs.getInt("score2"), lvlRs.getInt("score3"),
                                lvlRs.getInt("score4"), lvlRs.getInt("score5")};
                    double wSum = 0; int wt = 0;
                    for (int i = 0; i < rounds; i++) { wSum += sc[i] * (i + 1); wt += (i + 1); }
                    double overall = Math.round(wSum / wt * 10.0) / 10.0;
                    if (overall > bestScore) {
                        bestScore = overall;
                        best = getCompetitor(lvlRs.getInt("userID"), level);
                    }
                }
                if (best != null) {
                    System.out.println("  " + level + ": " + best.getName().getFullName() + 
                        " with overall score " + best.getOverallScore());
                } else {
                    System.out.println("  " + level + ": No competitors yet");
                }
            }

            // Frequency of individual scores
            String freqSql = "SELECT score, COUNT(*) as frequency FROM (" +
                             "SELECT score1 as score FROM CompetitorScores WHERE score1 IS NOT NULL " +
                             "UNION ALL SELECT score2 FROM CompetitorScores WHERE score2 IS NOT NULL " +
                             "UNION ALL SELECT score3 FROM CompetitorScores WHERE score3 IS NOT NULL " +
                             "UNION ALL SELECT score4 FROM CompetitorScores WHERE score4 IS NOT NULL " +
                             "UNION ALL SELECT score5 FROM CompetitorScores WHERE score5 IS NOT NULL" +
                             ") AS allScores GROUP BY score ORDER BY score";
            Statement freqStmt = conn.createStatement();
            ResultSet freqRs = freqStmt.executeQuery(freqSql);

            Map<Integer, Integer> scoreFrequency = new TreeMap<>();
            while (freqRs.next()) {
                scoreFrequency.put(freqRs.getInt("score"), freqRs.getInt("frequency"));
            }

            if (!scoreFrequency.isEmpty()) {
                System.out.println("Frequency of individual scores:");
                StringBuilder scores = new StringBuilder("Score:     ");
                StringBuilder frequencies = new StringBuilder("Frequency: ");

                for (Map.Entry<Integer, Integer> entry : scoreFrequency.entrySet()) {
                    scores.append(String.format("%-4d", entry.getKey()));
                    frequencies.append(String.format("%-4d", entry.getValue()));
                }
                System.out.println(scores.toString());
                System.out.println(frequencies.toString());
            }

            System.out.println("\n==========================================\n");

        } catch (SQLException e) {
            System.err.println("Error generating statistical summary: " + e.getMessage());
        }
    }

    /**
     * Returns statistical summary as a formatted string for GUI display.
     * 
     * <p>Generates the same information as {@link #printStatisticalSummary()}
     * but returns it as a String instead of printing to console.</p>
     * 
     * @return formatted statistical summary string
     */
    public static String getStatisticalSummaryText() {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = DBConnection.getConnection()) {
            String countSql = "SELECT COUNT(DISTINCT userID) as total FROM Users WHERE role = 'Player'";
            Statement countStmt = conn.createStatement();
            ResultSet countRs = countStmt.executeQuery(countSql);
            countRs.next();
            sb.append("Statistical Summary:\n\n");
            sb.append("• Total number of competitors: ").append(countRs.getInt("total")).append("\n\n");

            ArrayList<AKCompetitor> all = getAllCompetitorsAllLevels();
            AKCompetitor highest = null;
            for (AKCompetitor comp : all) {
                if (comp.getRoundsPlayed() > 0 && (highest == null || comp.getOverallScore() > highest.getOverallScore())) {
                    highest = comp;
                }
            }
            if (highest != null) {
                sb.append("• Competitor with the highest score: ")
                  .append(highest.getName().getFullName())
                  .append(" with an overall score of ").append(highest.getOverallScore()).append("\n\n");
            }

            // Highest score per level - query DB directly per level
            String[] levels = {"Beginner", "Intermediate", "Advanced"};
            sb.append("• Highest score per level:\n");
            for (String level : levels) {
                String bestName = null;
                double bestScore = -1;
                String lvlSql = "SELECT u.userID, u.firstName, u.lastName, " +
                                "cs.score1, cs.score2, cs.score3, cs.score4, cs.score5, cs.roundsPlayed " +
                                "FROM Users u JOIN CompetitorScores cs ON u.userID = cs.competitorID " +
                                "WHERE u.role = 'Player' AND cs.level = ? AND cs.roundsPlayed > 0";
                PreparedStatement lvlPs = conn.prepareStatement(lvlSql);
                lvlPs.setString(1, level);
                ResultSet lvlRs = lvlPs.executeQuery();
                while (lvlRs.next()) {
                    int rounds = lvlRs.getInt("roundsPlayed");
                    int[] sc = {lvlRs.getInt("score1"), lvlRs.getInt("score2"), lvlRs.getInt("score3"),
                                lvlRs.getInt("score4"), lvlRs.getInt("score5")};
                    double wSum = 0; int wt = 0;
                    for (int i = 0; i < rounds; i++) { wSum += sc[i] * (i + 1); wt += (i + 1); }
                    double overall = Math.round(wSum / wt * 10.0) / 10.0;
                    if (overall > bestScore) {
                        bestScore = overall;
                        bestName = lvlRs.getString("firstName") + " " + lvlRs.getString("lastName");
                    }
                }
                if (bestName != null) {
                    sb.append("    ").append(level).append(": ")
                      .append(bestName)
                      .append(" with overall score ").append(bestScore).append("\n");
                } else {
                    sb.append("    ").append(level).append(": No competitors yet\n");
                }
            }
            sb.append("\n");

            String freqSql = "SELECT score, COUNT(*) as frequency FROM (" +
                             "SELECT score1 as score FROM CompetitorScores WHERE score1 IS NOT NULL " +
                             "UNION ALL SELECT score2 FROM CompetitorScores WHERE score2 IS NOT NULL " +
                             "UNION ALL SELECT score3 FROM CompetitorScores WHERE score3 IS NOT NULL " +
                             "UNION ALL SELECT score4 FROM CompetitorScores WHERE score4 IS NOT NULL " +
                             "UNION ALL SELECT score5 FROM CompetitorScores WHERE score5 IS NOT NULL" +
                             ") AS allScores GROUP BY score ORDER BY score";
            Statement freqStmt = conn.createStatement();
            ResultSet freqRs = freqStmt.executeQuery(freqSql);

            Map<Integer, Integer> scoreFrequency = new TreeMap<>();
            while (freqRs.next()) {
                scoreFrequency.put(freqRs.getInt("score"), freqRs.getInt("frequency"));
            }

            if (!scoreFrequency.isEmpty()) {
                sb.append("• Frequency of individual scores:\n");
                StringBuilder scores = new StringBuilder("  Score:     ");
                StringBuilder frequencies = new StringBuilder("  Frequency: ");
                for (Map.Entry<Integer, Integer> entry : scoreFrequency.entrySet()) {
                    scores.append(String.format("%-6d", entry.getKey()));
                    frequencies.append(String.format("%-6d", entry.getValue()));
                }
                sb.append(scores).append("\n").append(frequencies).append("\n");
            }

        } catch (SQLException e) {
            sb.append("Error: ").append(e.getMessage());
        }
        return sb.toString();
    }
}