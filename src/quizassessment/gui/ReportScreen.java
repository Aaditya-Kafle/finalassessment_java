package quizassessment.gui;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Color;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import quizassessment.db.DBConnection;
import quizassessment.model.AKCompetitor;
import java.sql.*;

/**
 * Report screen displaying a player's individual performance history.
 * Shows scores for each round and the overall weighted score.
 * 
 * @author AK
 * @version 2.0
 */
public class ReportScreen extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					ReportScreen frame = new ReportScreen(null);
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public ReportScreen(AKCompetitor player) {
		setTitle("FinalAssessment - My Report");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 480, 550);
		setLocationRelativeTo(null);

		contentPane = new JPanel();
		contentPane.setBackground(Color.WHITE);
		contentPane.setBorder(new EmptyBorder(25, 30, 25, 30));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		JLabel lblTitle = new JLabel("My Report");
		lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
		lblTitle.setForeground(new Color(17, 24, 39));
		lblTitle.setBounds(30, 20, 200, 28);
		contentPane.add(lblTitle);

		int y = 65;
		String pName = player != null ? player.getFullName() : "N/A";
		String pLevel = player != null ? player.getLevel() : "N/A";

		addLabel("Name:  " + pName, y, true); y += 30;
		addLabel("Level:  " + pLevel, y, false); y += 30;

		if (player != null) {
			try (Connection conn = DBConnection.getConnection()) {
				PreparedStatement ps = conn.prepareStatement(
					"SELECT cs.level, cs.score1, cs.score2, cs.score3, cs.score4, cs.score5, cs.roundsPlayed " +
					"FROM CompetitorScores cs WHERE cs.competitorID = ? ORDER BY cs.level");
				ps.setInt(1, player.getUserID());
				ResultSet rs = ps.executeQuery();
				boolean hasScores = false;
				while (rs.next()) {
					hasScores = true;
					String quizLevel = rs.getString("level");
					int rounds = rs.getInt("roundsPlayed");
					addLabel("Quiz Level:  " + quizLevel, y, true); y += 25;
					addLabel("Rounds Played:  " + rounds, y, false); y += 25;

					StringBuilder scoresStr = new StringBuilder();
					int[] scores = new int[5];
					for (int i = 1; i <= 5; i++) {
						Integer s = rs.getObject("score" + i) != null ? rs.getInt("score" + i) : null;
						if (s != null) { scores[i - 1] = s; if (scoresStr.length() > 0) scoresStr.append(", "); scoresStr.append(s); }
					}
					addLabel("Scores:  " + (scoresStr.length() == 0 ? "None" : scoresStr), y, false); y += 25;

					if (rounds > 0) {
						double sum = 0; int wt = 0;
						for (int i = 0; i < rounds; i++) { sum += scores[i] * (i + 1); wt += (i + 1); }
						double overall = Math.round(sum / wt * 10.0) / 10.0;
						addLabel("Overall Score:  " + overall, y, false); y += 30;
					}
				}
				if (!hasScores) {
					addLabel("No scores yet. Play a quiz!", y, false);
				}
			} catch (SQLException e) { e.printStackTrace(); }
		}

		JButton btnClose = new JButton("CLOSE");
		btnClose.setFont(new Font("Segoe UI", Font.BOLD, 12));
		btnClose.setBackground(new Color(229, 231, 235));
		btnClose.setFocusPainted(false);
		btnClose.setBorderPainted(false);
		btnClose.setOpaque(true);
		btnClose.setBounds(340, 470, 100, 35);
		btnClose.addActionListener(e -> dispose());
		contentPane.add(btnClose);
		setVisible(true);
	}

	private void addLabel(String text, int y, boolean bold) {
		JLabel lbl = new JLabel(text);
		lbl.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, 14));
		lbl.setForeground(bold ? new Color(17, 24, 39) : new Color(107, 114, 128));
		lbl.setBounds(30, y, 400, 22);
		contentPane.add(lbl);
	}
}