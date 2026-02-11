package quizassessment.gui;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Color;
import java.awt.Cursor;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import quizassessment.model.AKCompetitor;

/**
 * Quiz result screen showing the player's score, percentage, and feedback.
 * Displays emoji and colour-coded messages based on performance.
 * 
 * @author AK
 * @version 2.0
 */
public class ResultScreen extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					ResultScreen frame = new ResultScreen(null, 3, 5, "Beginner");
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public ResultScreen(AKCompetitor player, int correct, int total, String level) {
		setTitle("FinalAssessment - Results");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1200, 700);
		setLocationRelativeTo(null);

		contentPane = new JPanel();
		contentPane.setBackground(new Color(245, 247, 250));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		JPanel cardPanel = new JPanel();
		cardPanel.setBackground(Color.WHITE);
		cardPanel.setBounds(390, 60, 420, 480);
		cardPanel.setLayout(null);
		contentPane.add(cardPanel);

		double percentage = Math.round(correct * 100.0 / total * 10.0) / 10.0;
		String emoji; Color scoreColor; String message;
		if (percentage >= 80) { emoji = "\uD83C\uDFC6"; scoreColor = new Color(22, 163, 74); message = "Excellent! Outstanding performance!"; }
		else if (percentage >= 60) { emoji = "\u2B50"; scoreColor = new Color(234, 179, 8); message = "Good job! Keep improving!"; }
		else { emoji = "\uD83D\uDCAA"; scoreColor = new Color(220, 38, 38); message = "Keep practicing! You'll do better!"; }

		JLabel lblComplete = new JLabel("Quiz Complete!", SwingConstants.CENTER);
		lblComplete.setFont(new Font("Segoe UI", Font.BOLD, 26));
		lblComplete.setForeground(new Color(17, 24, 39));
		lblComplete.setBounds(0, 95, 420, 35);
		cardPanel.add(lblComplete);

		String pName = player != null ? player.getFullName() : "Player";

		JLabel lblPlayer = new JLabel("Player: " + pName, SwingConstants.CENTER);
		lblPlayer.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		lblPlayer.setForeground(new Color(107, 114, 128));
		lblPlayer.setBounds(0, 145, 420, 22);
		cardPanel.add(lblPlayer);

		JLabel lblLevel = new JLabel("Level: " + level, SwingConstants.CENTER);
		lblLevel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		lblLevel.setForeground(new Color(107, 114, 128));
		lblLevel.setBounds(0, 170, 420, 22);
		cardPanel.add(lblLevel);

		JLabel lblScore = new JLabel("Score: " + correct + " / " + total, SwingConstants.CENTER);
		lblScore.setFont(new Font("Segoe UI", Font.BOLD, 16));
		lblScore.setForeground(new Color(17, 24, 39));
		lblScore.setBounds(0, 200, 420, 25);
		cardPanel.add(lblScore);

		JLabel lblPercent = new JLabel(percentage + "%", SwingConstants.CENTER);
		lblPercent.setFont(new Font("Segoe UI", Font.BOLD, 48));
		lblPercent.setForeground(scoreColor);
		lblPercent.setBounds(0, 240, 420, 55);
		cardPanel.add(lblPercent);

		JLabel lblMessage = new JLabel(message, SwingConstants.CENTER);
		lblMessage.setFont(new Font("Segoe UI", Font.ITALIC, 13));
		lblMessage.setForeground(new Color(107, 114, 128));
		lblMessage.setBounds(0, 305, 420, 22);
		cardPanel.add(lblMessage);

		JButton btnBack = new JButton("BACK TO MENU");
		btnBack.setFont(new Font("Segoe UI", Font.BOLD, 14));
		btnBack.setBackground(new Color(37, 99, 235));
		btnBack.setForeground(Color.WHITE);
		btnBack.setFocusPainted(false);
		btnBack.setBorderPainted(false);
		btnBack.setOpaque(true);
		btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnBack.setBounds(125, 360, 170, 44);
		cardPanel.add(btnBack);

		btnBack.addActionListener(e -> { dispose(); if (player != null) new PlayerScreen(player); });
		setVisible(true); 
	}
}