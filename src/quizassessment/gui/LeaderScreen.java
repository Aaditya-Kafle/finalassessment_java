package quizassessment.gui;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Color;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import quizassessment.db.DBConnection;
import java.sql.*;

/**
 * Leaderboard screen displaying top players sorted by overall score.
 * Supports filtering by difficulty level (Beginner, Intermediate, Advanced)
 * as well as an "All Levels" combined view.
 * Each player appears only once with their highest overall score.
 * 
 * @author AK
 * @version 2.0
 */
public class LeaderScreen extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private DefaultTableModel tableModel;
	private JComboBox<String> levelFilter;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					LeaderScreen frame = new LeaderScreen();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public LeaderScreen() {
		setTitle("FinalAssessment - Leaderboard");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 580, 500);
		setLocationRelativeTo(null);

		contentPane = new JPanel();
		contentPane.setBackground(Color.WHITE);
		contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		JLabel lblTitle = new JLabel("Leaderboard");
		lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
		lblTitle.setForeground(new Color(17, 24, 39));
		lblTitle.setBounds(20, 15, 200, 28);
		contentPane.add(lblTitle);

		// Level filter dropdown
		JLabel lblFilter = new JLabel("Filter by Level:");
		lblFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblFilter.setForeground(new Color(107, 114, 128));
		lblFilter.setBounds(290, 18, 100, 25);
		contentPane.add(lblFilter);

		levelFilter = new JComboBox<>(new String[]{"All Levels", "Beginner", "Intermediate", "Advanced"});
		levelFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		levelFilter.setBounds(395, 16, 150, 30);
		levelFilter.addActionListener(e -> loadLeaderboard());
		contentPane.add(levelFilter);

		String[] cols = {"Rank", "Player", "Level", "Score"};
		tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
		JTable table = new JTable(tableModel);
		table.setRowHeight(30);
		table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
		table.getTableHeader().setBackground(new Color(249, 250, 251));

		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBounds(20, 55, 525, 350);
		contentPane.add(scrollPane);

		JButton btnClose = new JButton("CLOSE");
		btnClose.setFont(new Font("Segoe UI", Font.BOLD, 12));
		btnClose.setBackground(new Color(229, 231, 235));
		btnClose.setFocusPainted(false);
		btnClose.setBorderPainted(false);
		btnClose.setOpaque(true);
		btnClose.setBounds(435, 415, 110, 35);
		btnClose.addActionListener(e -> dispose());
		contentPane.add(btnClose);

		loadLeaderboard();
		setVisible(true);
	}

	/**
	 * Loads the leaderboard data from the database, optionally filtered by level.
	 * Players are ranked by their weighted average overall score in descending order.
	 */
	private void loadLeaderboard() {
		tableModel.setRowCount(0);
		String selectedLevel = (String) levelFilter.getSelectedItem();

		try (Connection conn = DBConnection.getConnection()) {
			String sql = "SELECT u.userID, u.firstName, u.lastName, cs.level, " +
				"cs.score1, cs.score2, cs.score3, cs.score4, cs.score5, cs.roundsPlayed " +
				"FROM Users u JOIN CompetitorScores cs ON u.userID = cs.competitorID " +
				"WHERE u.role = 'Player' AND cs.roundsPlayed > 0";

			if (!"All Levels".equals(selectedLevel)) {
				sql += " AND cs.level = ?";
			}

			sql += " ORDER BY u.userID";

			PreparedStatement ps = conn.prepareStatement(sql);
			if (!"All Levels".equals(selectedLevel)) {
				ps.setString(1, selectedLevel);
			}

			ResultSet rs = ps.executeQuery();
			java.util.ArrayList<Object[]> players = new java.util.ArrayList<>();
			while (rs.next()) {
				int rounds = rs.getInt("roundsPlayed");
				int[] sc = {rs.getInt("score1"), rs.getInt("score2"), rs.getInt("score3"), rs.getInt("score4"), rs.getInt("score5")};
				double sum = 0; int wt = 0;
				for (int i = 0; i < rounds; i++) { sum += sc[i] * (i + 1); wt += (i + 1); }
				double overall = Math.round(sum / wt * 10.0) / 10.0;
				players.add(new Object[]{rs.getString("firstName") + " " + rs.getString("lastName"), rs.getString("level"), overall});
			}
			players.sort((a, b) -> Double.compare((double) b[2], (double) a[2]));
			int rank = 1;
			for (Object[] p : players) { tableModel.addRow(new Object[]{rank++, p[0], p[1], p[2]}); }
		} catch (SQLException e) { e.printStackTrace(); }
	}
}