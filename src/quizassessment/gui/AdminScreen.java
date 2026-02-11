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

import quizassessment.model.User;

/**
 * Dashboard screen for logged-in administrators.
 * Provides navigation to question management, scores, leaderboard,
 * statistics, and console reports.
 * 
 * @author AK
 * @version 2.0
 */
public class AdminScreen extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private User admin;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					AdminScreen frame = new AdminScreen(null);
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public AdminScreen(User admin) {
		this.admin = admin;
		setTitle("FinalAssessment - Admin Dashboard");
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
		cardPanel.setBounds(370, 40, 460, 580);
		cardPanel.setLayout(null);
		contentPane.add(cardPanel);

		String aName = admin != null ? admin.getFullName() : "Admin";

		JLabel lblBadge = new JLabel("ADMIN PANEL", SwingConstants.CENTER);
		lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
		lblBadge.setForeground(new Color(37, 99, 235));
		lblBadge.setBounds(0, 25, 460, 20);
		cardPanel.add(lblBadge);

		JLabel lblName = new JLabel("Welcome, " + aName, SwingConstants.CENTER);
		lblName.setFont(new Font("Segoe UI", Font.BOLD, 24));
		lblName.setForeground(new Color(17, 24, 39));
		lblName.setBounds(0, 50, 460, 35);
		cardPanel.add(lblName);

		int x = 55;
		int w = 350;
		int h = 48;
		int y = 110;
		int gap = 58;

		JButton btnQuestions = createMenuButton("MANAGE QUESTIONS", new Color(37, 99, 235), Color.WHITE);
		btnQuestions.setBounds(x, y, w, h); cardPanel.add(btnQuestions); y += gap;

		JButton btnScores = createMenuButton("VIEW ALL SCORES", new Color(229, 231, 235), new Color(17, 24, 39));
		btnScores.setBounds(x, y, w, h); cardPanel.add(btnScores); y += gap;

		JButton btnLeader = createMenuButton("LEADERBOARD", new Color(229, 231, 235), new Color(17, 24, 39));
		btnLeader.setBounds(x, y, w, h); cardPanel.add(btnLeader); y += gap;

		JButton btnStats = createMenuButton("STATISTICS", new Color(229, 231, 235), new Color(17, 24, 39));
		btnStats.setBounds(x, y, w, h); cardPanel.add(btnStats); y += gap;

		JButton btnConsole = createMenuButton("CONSOLE REPORTS", new Color(22, 163, 74), Color.WHITE);
		btnConsole.setBounds(x, y, w, h); cardPanel.add(btnConsole); y += gap;

		JButton btnLogout = createMenuButton("LOGOUT", new Color(220, 38, 38), Color.WHITE);
		btnLogout.setBounds(x, y, w, h); cardPanel.add(btnLogout);

		btnQuestions.addActionListener(e -> new QuestionManagerScreen(this));
		btnScores.addActionListener(e -> new ScoresScreen());
		btnLeader.addActionListener(e -> new LeaderScreen());
		btnStats.addActionListener(e -> new StatsScreen());
		btnConsole.addActionListener(e -> {
			new Thread(() -> {
				System.out.println(" Console Reports");
				ConsoleManager.runMenu();
			}).start();
		});
		btnLogout.addActionListener(e -> {
			if (JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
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