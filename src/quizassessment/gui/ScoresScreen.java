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
 * Scores screen displaying all competitors' scores in a table.
 * Shows player name, level, individual round scores, and overall score.
 * Supports filtering by difficulty level (Beginner, Intermediate, Advanced).
 * High scores are sorted by level and then by overall score descending.
 * 
 * @author AK
 * @version 2.0
 */
public class ScoresScreen extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private DefaultTableModel tableModel;
	private JComboBox<String> levelFilter;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					ScoresScreen frame = new ScoresScreen();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public ScoresScreen() {
		setTitle("FinalAssessment - All Scores");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 900, 520);
		setLocationRelativeTo(null);

		contentPane = new JPanel();
		contentPane.setBackground(Color.WHITE);
		contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		JLabel lblTitle = new JLabel("All Player Scores");
		lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
		lblTitle.setForeground(new Color(17, 24, 39));
		lblTitle.setBounds(20, 15, 300, 28);
		contentPane.add(lblTitle);

		// Level filter dropdown
		JLabel lblFilter = new JLabel("Filter by Level:");
		lblFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblFilter.setForeground(new Color(107, 114, 128));
		lblFilter.setBounds(570, 18, 100, 25);
		contentPane.add(lblFilter);

		levelFilter = new JComboBox<>(new String[]{"All Levels", "Beginner", "Intermediate", "Advanced"});
		levelFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		levelFilter.setBounds(675, 16, 150, 30);
		levelFilter.addActionListener(e -> loadScores());
		contentPane.add(levelFilter);

		String[] cols = {"ID", "Name", "Level", "R1", "R2", "R3", "R4", "R5", "Rounds", "Overall"};
		tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
		JTable table = new JTable(tableModel);
		table.setRowHeight(32);
		table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
		table.getTableHeader().setBackground(new Color(249, 250, 251));

		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBounds(20, 55, 845, 375);
		contentPane.add(scrollPane);

		JButton btnClose = new JButton("CLOSE");
		btnClose.setFont(new Font("Segoe UI", Font.BOLD, 12));
		btnClose.setBackground(new Color(229, 231, 235));
		btnClose.setFocusPainted(false);
		btnClose.setBorderPainted(false);
		btnClose.setOpaque(true);
		btnClose.setBounds(745, 440, 120, 35);
		btnClose.addActionListener(e -> dispose());
		contentPane.add(btnClose);

		loadScores();
		setVisible(true);
	}

	/**
	 * Loads score data from the database, optionally filtered by level.
	 * Results are sorted by level (Beginner, Intermediate, Advanced)
	 * and then by overall weighted score in descending order.
	 */
	private void loadScores() {
		tableModel.setRowCount(0);
		String selectedLevel = (String) levelFilter.getSelectedItem();

		try (Connection conn = DBConnection.getConnection()) {
			String sql = "SELECT u.userID, u.firstName, u.lastName, cs.level, " +
				"cs.score1, cs.score2, cs.score3, cs.score4, cs.score5, cs.roundsPlayed " +
				"FROM Users u JOIN CompetitorScores cs ON u.userID = cs.competitorID " +
				"WHERE u.role = 'Player'";

			if (!"All Levels".equals(selectedLevel)) {
				sql += " AND cs.level = ?";
			}

			sql += " ORDER BY FIELD(cs.level, 'Beginner', 'Intermediate', 'Advanced'), u.userID";

			PreparedStatement ps = conn.prepareStatement(sql);
			if (!"All Levels".equals(selectedLevel)) {
				ps.setString(1, selectedLevel);
			}

			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				int rounds = rs.getInt("roundsPlayed"); double overall = 0;
				if (rounds > 0) {
					int[] sc = {rs.getInt("score1"), rs.getInt("score2"), rs.getInt("score3"), rs.getInt("score4"), rs.getInt("score5")};
					double sum = 0; int wt = 0;
					for (int i = 0; i < rounds; i++) { sum += sc[i] * (i + 1); wt += (i + 1); }
					overall = Math.round(sum / wt * 10.0) / 10.0;
				}
				tableModel.addRow(new Object[]{rs.getInt("userID"), rs.getString("firstName") + " " + rs.getString("lastName"),
					rs.getString("level"), rs.getObject("score1"), rs.getObject("score2"), rs.getObject("score3"),
					rs.getObject("score4"), rs.getObject("score5"), rounds, overall});
			}
		} catch (SQLException e) { e.printStackTrace(); }
	}
}