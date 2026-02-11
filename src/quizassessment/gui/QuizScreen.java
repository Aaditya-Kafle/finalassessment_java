package quizassessment.gui;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import quizassessment.db.DBConnection;
import quizassessment.model.AKCompetitor;
import quizassessment.model.Question;

/**
 * Quiz screen - 10 MCQ questions per round with Previous/Next.
 * Questions shuffled using Collections.shuffle().
 * @author AK
 * @version 2.0
 */
public class QuizScreen extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private static final int QUESTIONS_PER_ROUND = 10;

	private AKCompetitor player;
	private String level;
	private ArrayList<Question> questions;
	private int currentIndex = 0;
	private char[] userAnswers;

	private JLabel lblQuestionNum;
	private JLabel lblQuestionText;
	private JRadioButton optA, optB, optC, optD;
	private ButtonGroup optionGroup;
	private JButton btnPrev, btnNext;
	private JPanel progressPanel;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					QuizScreen frame = new QuizScreen(null, "Beginner");
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public QuizScreen(AKCompetitor player, String level) {
		this.player = player;
		this.level = level;
		this.questions = new ArrayList<>();

		setTitle("FinalAssessment - " + level + " Quiz");
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		setBounds(100, 100, 1200, 700);
		setLocationRelativeTo(null);

		addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) {
				if (JOptionPane.showConfirmDialog(QuizScreen.this, "Exit quiz? Progress will be lost.",
					"Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
					dispose(); new PlayerScreen(player);
				}
			}
		});

		contentPane = new JPanel();
		contentPane.setBackground(new Color(245, 247, 250));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		loadQuestions();

		if (questions.isEmpty()) {
			JOptionPane.showMessageDialog(this, "No questions available for " + level);
			dispose();
			if (player != null) new PlayerScreen(player);
			return;
		}

		Collections.shuffle(questions);
		userAnswers = new char[questions.size()];

		// Card
		JPanel cardPanel = new JPanel();
		cardPanel.setBackground(Color.WHITE);
		cardPanel.setBounds(250, 50, 700, 540);
		cardPanel.setLayout(null);
		contentPane.add(cardPanel);

		// Header
		JLabel lblTitle = new JLabel(level + " Quiz", SwingConstants.CENTER);
		lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
		lblTitle.setForeground(new Color(37, 99, 235));
		lblTitle.setBounds(0, 15, 700, 30);
		cardPanel.add(lblTitle);

		lblQuestionNum = new JLabel("Question 1 of " + questions.size(), SwingConstants.CENTER);
		lblQuestionNum.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblQuestionNum.setForeground(new Color(107, 114, 128));
		lblQuestionNum.setBounds(0, 45, 700, 20);
		cardPanel.add(lblQuestionNum);

		// Progress
		progressPanel = new JPanel();
		progressPanel.setBackground(Color.WHITE);
		progressPanel.setBounds(200, 70, 300, 25);
		cardPanel.add(progressPanel);

		// Question Text
		lblQuestionText = new JLabel();
		lblQuestionText.setFont(new Font("Segoe UI", Font.BOLD, 16));
		lblQuestionText.setForeground(new Color(17, 24, 39));
		lblQuestionText.setVerticalAlignment(SwingConstants.TOP);
		lblQuestionText.setBounds(40, 105, 620, 55);
		cardPanel.add(lblQuestionText);

		// Radio Options
		optA = createRadio();
		optA.setBounds(40, 170, 620, 42);
		cardPanel.add(optA);

		optB = createRadio();
		optB.setBounds(40, 220, 620, 42);
		cardPanel.add(optB);

		optC = createRadio();
		optC.setBounds(40, 270, 620, 42);
		cardPanel.add(optC);

		optD = createRadio();
		optD.setBounds(40, 320, 620, 42);
		cardPanel.add(optD);

		optionGroup = new ButtonGroup();
		optionGroup.add(optA);
		optionGroup.add(optB);
		optionGroup.add(optC);
		optionGroup.add(optD);

		// Navigation
		btnPrev = new JButton("\u2190 PREVIOUS");
		btnPrev.setFont(new Font("Segoe UI", Font.BOLD, 13));
		btnPrev.setBackground(new Color(229, 231, 235));
		btnPrev.setForeground(new Color(17, 24, 39));
		btnPrev.setFocusPainted(false);
		btnPrev.setBorderPainted(false);
		btnPrev.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnPrev.setBounds(40, 480, 150, 42);
		cardPanel.add(btnPrev);

		btnNext = new JButton("NEXT \u2192");
		btnNext.setFont(new Font("Segoe UI", Font.BOLD, 13));
		btnNext.setBackground(new Color(37, 99, 235));
		btnNext.setForeground(Color.WHITE);
		btnNext.setFocusPainted(false);
		btnNext.setBorderPainted(false);
		btnNext.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnNext.setBounds(510, 480, 150, 42);
		cardPanel.add(btnNext);

		btnPrev.addActionListener(e -> { saveAnswer(); if (currentIndex > 0) { currentIndex--; displayQuestion(); } });
		btnNext.addActionListener(e -> { saveAnswer(); if (currentIndex < questions.size() - 1) { currentIndex++; displayQuestion(); } else { finishQuiz(); } });

		displayQuestion();
		setVisible(true);
	}

	private JRadioButton createRadio() {
		JRadioButton opt = new JRadioButton();
		opt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		opt.setBackground(new Color(249, 250, 251));
		opt.setForeground(new Color(17, 24, 39));
		opt.setFocusPainted(false);
		opt.setOpaque(true);
		opt.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return opt;
	}

	private void loadQuestions() {
		try (Connection conn = DBConnection.getConnection()) {
			PreparedStatement ps = conn.prepareStatement("SELECT * FROM Questions WHERE difficulty = ? ORDER BY RAND() LIMIT ?");
			ps.setString(1, level);
			ps.setInt(2, QUESTIONS_PER_ROUND);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				questions.add(new Question(rs.getInt("questionID"), rs.getString("questionText"),
					rs.getString("optionA"), rs.getString("optionB"), rs.getString("optionC"), rs.getString("optionD"),
					rs.getString("correctOption").charAt(0), rs.getString("difficulty")));
			}
		} catch (SQLException e) { e.printStackTrace(); }
	}

	private void updateProgressDots() {
		progressPanel.removeAll();
		for (int i = 0; i < questions.size(); i++) {
			JLabel dot = new JLabel(" \u25CF ");
			dot.setFont(new Font("Segoe UI", Font.PLAIN, 16));
			if (i == currentIndex) dot.setForeground(new Color(37, 99, 235));
			else if (userAnswers[i] != '\0') dot.setForeground(new Color(22, 163, 74));
			else dot.setForeground(new Color(229, 231, 235));
			progressPanel.add(dot);
		}
		progressPanel.revalidate();
		progressPanel.repaint();
	}

	private void displayQuestion() {
		Question q = questions.get(currentIndex);
		lblQuestionNum.setText("Question " + (currentIndex + 1) + " of " + questions.size());
		lblQuestionText.setText("<html><body style='width:580px'>" + q.getQuestionText() + "</body></html>");
		optA.setText("A)  " + q.getOptionA());
		optB.setText("B)  " + q.getOptionB());
		optC.setText("C)  " + q.getOptionC());
		optD.setText("D)  " + q.getOptionD());
		optionGroup.clearSelection();
		if (userAnswers[currentIndex] != '\0') {
			switch (userAnswers[currentIndex]) {
				case 'A': optA.setSelected(true); break;
				case 'B': optB.setSelected(true); break;
				case 'C': optC.setSelected(true); break;
				case 'D': optD.setSelected(true); break;
			}
		}
		btnPrev.setEnabled(currentIndex > 0);
		btnNext.setText(currentIndex == questions.size() - 1 ? "FINISH \u2713" : "NEXT \u2192");
		updateProgressDots();
	}

	private void saveAnswer() {
		if (optA.isSelected()) userAnswers[currentIndex] = 'A';
		else if (optB.isSelected()) userAnswers[currentIndex] = 'B';
		else if (optC.isSelected()) userAnswers[currentIndex] = 'C';
		else if (optD.isSelected()) userAnswers[currentIndex] = 'D';
	}

	private void finishQuiz() {
		saveAnswer();
		int correct = 0;
		for (int i = 0; i < questions.size(); i++) {
			if (userAnswers[i] == questions.get(i).getCorrectOption()) correct++;
		}
		
		if (player == null) {
			JOptionPane.showMessageDialog(this, "Error: Player not found. Score cannot be saved.", 
				"Error", JOptionPane.ERROR_MESSAGE);
			dispose();
			new LoginScreen();
			return;
		}
		
		try (Connection conn = DBConnection.getConnection()) {
			System.out.println("DEBUG: Saving score for playerID=" + player.getUserID() + 
				", level=" + level + ", correct=" + correct);
			
			// Check if a score row already exists for this player and level
			PreparedStatement chk = conn.prepareStatement(
				"SELECT roundsPlayed FROM CompetitorScores WHERE competitorID = ? AND level = ?");
			chk.setInt(1, player.getUserID());
			chk.setString(2, level);
			ResultSet cr = chk.executeQuery();
			int rounds = 0; 
			boolean exists = false;
			if (cr.next()) { 
				exists = true; 
				rounds = cr.getInt("roundsPlayed"); 
			}
			
			System.out.println("DEBUG: exists=" + exists + ", rounds=" + rounds);
			
			if (rounds >= 5) {
				JOptionPane.showMessageDialog(this, 
					"All 5 rounds completed for " + level + " level! Score not saved.", 
					"Max Rounds", JOptionPane.WARNING_MESSAGE);
			} else if (!exists) {
				// First time playing this level - INSERT new row
				PreparedStatement ins = conn.prepareStatement(
					"INSERT INTO CompetitorScores (competitorID, level, score1, roundsPlayed) VALUES (?, ?, ?, 1)");
				ins.setInt(1, player.getUserID()); 
				ins.setString(2, level); 
				ins.setInt(3, correct); 
				int rowsAffected = ins.executeUpdate();
				System.out.println("DEBUG INSERT: rows affected=" + rowsAffected);
				if (rowsAffected == 0) {
					JOptionPane.showMessageDialog(this, "Warning: Score may not have been saved.", 
						"Warning", JOptionPane.WARNING_MESSAGE);
				}
			} else {
				// Update existing row with next round score
				int nextRound = rounds + 1;
				String updateSql = "UPDATE CompetitorScores SET score" + nextRound + 
					" = ?, roundsPlayed = ? WHERE competitorID = ? AND level = ?";
				PreparedStatement upd = conn.prepareStatement(updateSql);
				upd.setInt(1, correct); 
				upd.setInt(2, nextRound); 
				upd.setInt(3, player.getUserID()); 
				upd.setString(4, level); 
				int rowsAffected = upd.executeUpdate();
				System.out.println("DEBUG UPDATE: round=" + nextRound + ", rows affected=" + rowsAffected);
				if (rowsAffected == 0) {
					JOptionPane.showMessageDialog(this, "Warning: Score may not have been saved.", 
						"Warning", JOptionPane.WARNING_MESSAGE);
				}
			}
			
			// Update Competitors table with latest overall score and total rounds
			updateCompetitorsTable(conn, player.getUserID());
			
		} catch (Exception e) { 
			e.printStackTrace(); 
			JOptionPane.showMessageDialog(this, 
				"Error saving score: " + e.getClass().getSimpleName() + " - " + e.getMessage(), 
				"Database Error", JOptionPane.ERROR_MESSAGE);
		}
		
		dispose();
		new ResultScreen(player, correct, questions.size(), level);
	}
	
	/**
	 * Updates the Competitors table with the player's best overall score
	 * and total rounds played across all levels.
	 */
	private void updateCompetitorsTable(Connection conn, int userID) {
		try {
			// Calculate best overall score and total rounds across all levels
			String sql = "SELECT score1, score2, score3, score4, score5, roundsPlayed " +
						 "FROM CompetitorScores WHERE competitorID = ? AND roundsPlayed > 0";
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setInt(1, userID);
			ResultSet rs = ps.executeQuery();
			
			double bestOverall = 0.0;
			int totalRounds = 0;
			
			while (rs.next()) {
				int rounds = rs.getInt("roundsPlayed");
				totalRounds += rounds;
				int[] scores = {rs.getInt("score1"), rs.getInt("score2"), rs.getInt("score3"),
								rs.getInt("score4"), rs.getInt("score5")};
				double weightedSum = 0;
				int totalWeight = 0;
				for (int i = 0; i < rounds; i++) {
					weightedSum += scores[i] * (i + 1);
					totalWeight += (i + 1);
				}
				double overall = Math.round(weightedSum / totalWeight * 10.0) / 10.0;
				if (overall > bestOverall) bestOverall = overall;
			}
			
			// Update Competitors table
			PreparedStatement upd = conn.prepareStatement(
				"UPDATE Competitors SET overallScore = ?, roundsPlayed = ? WHERE competitorID = ?");
			upd.setDouble(1, bestOverall);
			upd.setInt(2, totalRounds);
			upd.setInt(3, userID);
			upd.executeUpdate();
			
		} catch (SQLException e) {
			System.err.println("Error updating Competitors table: " + e.getMessage());
		}
	}
}