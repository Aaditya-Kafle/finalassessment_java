package quizassessment.gui;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Color;
import java.awt.Cursor;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import quizassessment.model.AKCompetitor;

/**
 * Dashboard screen for logged-in players.
 * Provides navigation to quiz, reports, leaderboard, and scores screens.
 * 
 * @author AK
 * @version 2.0
 */
public class PlayerScreen extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private AKCompetitor player;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					PlayerScreen frame = new PlayerScreen(null);
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public PlayerScreen(AKCompetitor player) {
		this.player = player;
		setTitle("FinalAssessment - Player");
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
		cardPanel.setBounds(390, 60, 420, 530);
		cardPanel.setLayout(null);
		contentPane.add(cardPanel);

		String pName = player != null ? player.getFullName() : "Player";
		String pLevel = player != null ? player.getLevel() : "Beginner";

		JLabel lblWelcome = new JLabel("Welcome back,", SwingConstants.CENTER);
		lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		lblWelcome.setForeground(new Color(107, 114, 128));
		lblWelcome.setBounds(0, 25, 420, 20);
		cardPanel.add(lblWelcome);

		JLabel lblName = new JLabel(pName, SwingConstants.CENTER);
		lblName.setFont(new Font("Segoe UI", Font.BOLD, 28));
		lblName.setForeground(new Color(17, 24, 39));
		lblName.setBounds(0, 48, 420, 35);
		cardPanel.add(lblName);

		JLabel lblLevel = new JLabel("Level: " + pLevel, SwingConstants.CENTER);
		lblLevel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblLevel.setForeground(new Color(37, 99, 235));
		lblLevel.setBounds(0, 86, 420, 20);
		cardPanel.add(lblLevel);

		int x = 50;
		int w = 320;
		int h = 48;
		int y = 130;
		int gap = 58;

		JButton btnPlay = createMenuButton("PLAY QUIZ", new Color(37, 99, 235), Color.WHITE);
		btnPlay.setBounds(x, y, w, h);
		cardPanel.add(btnPlay);
		y += gap;

		JButton btnReport = createMenuButton("MY REPORT", new Color(229, 231, 235), new Color(17, 24, 39));
		btnReport.setBounds(x, y, w, h);
		cardPanel.add(btnReport);
		y += gap;

		JButton btnLeader = createMenuButton("LEADERBOARD", new Color(229, 231, 235), new Color(17, 24, 39));
		btnLeader.setBounds(x, y, w, h);
		cardPanel.add(btnLeader);
		y += gap;

		JButton btnScores = createMenuButton("HIGH SCORES", new Color(229, 231, 235), new Color(17, 24, 39));
		btnScores.setBounds(x, y, w, h);
		cardPanel.add(btnScores);
		y += gap;

		JButton btnLogout = createMenuButton("LOGOUT", new Color(220, 38, 38), Color.WHITE);
		btnLogout.setBounds(x, y, w, h);
		cardPanel.add(btnLogout);

		// Actions
		btnPlay.addActionListener(e -> {
			String[] levels = {"Beginner", "Intermediate", "Advanced"};
			String level = (String) JOptionPane.showInputDialog(this, "Select difficulty level:", "Start Quiz",
				JOptionPane.QUESTION_MESSAGE, null, levels, player != null ? player.getLevel() : "Beginner");
			if (level != null) { dispose(); new QuizScreen(player, level); }
		});
		btnReport.addActionListener(e -> new ReportScreen(player));
		btnLeader.addActionListener(e -> new LeaderScreen());
		btnScores.addActionListener(e -> new ScoresScreen());
		btnLogout.addActionListener(e -> {
			if (JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
				dispose(); new LoginScreen();
			}
		});
		setVisible(true);
	}

	private JButton createMenuButton(String text, Color bg, Color fg) {
		JButton btn = new JButton(text);
		btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
		btn.setBackground(bg);
		btn.setForeground(fg);
		btn.setFocusPainted(false);
		btn.setBorderPainted(false);
		btn.setOpaque(true);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return btn;
	}
}