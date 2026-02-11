-- Quiz Application Database Setup
-- Database name: CompetitionDB (as per assignment requirement)

CREATE DATABASE IF NOT EXISTS CompetitionDB;
USE CompetitionDB;

-- Drop existing tables if they exist
DROP TABLE IF EXISTS CompetitorScores;
DROP TABLE IF EXISTS Competitors;
DROP TABLE IF EXISTS Questions;
DROP TABLE IF EXISTS Users;

-- Users table (for both Admin and Players)
CREATE TABLE Users (
    userID INT AUTO_INCREMENT PRIMARY KEY,
    firstName VARCHAR(50) NOT NULL,
    lastName VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role ENUM('Admin', 'Player') NOT NULL DEFAULT 'Player',
    level ENUM('Beginner', 'Intermediate', 'Advanced') DEFAULT 'Beginner',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Competitors table (stores competitor profile for each player)
CREATE TABLE Competitors (
    competitorID INT PRIMARY KEY,
    firstName VARCHAR(50) NOT NULL,
    lastName VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    level ENUM('Beginner', 'Intermediate', 'Advanced') DEFAULT 'Beginner',
    overallScore DOUBLE DEFAULT 0.0,
    roundsPlayed INT DEFAULT 0,
    registeredAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (competitorID) REFERENCES Users(userID) ON DELETE CASCADE
);

-- Questions table
CREATE TABLE Questions (
    questionID INT AUTO_INCREMENT PRIMARY KEY,
    questionText TEXT NOT NULL,
    optionA VARCHAR(255) NOT NULL,
    optionB VARCHAR(255) NOT NULL,
    optionC VARCHAR(255) NOT NULL,
    optionD VARCHAR(255) NOT NULL,
    correctOption CHAR(1) NOT NULL CHECK (correctOption IN ('A', 'B', 'C', 'D')),
    difficulty ENUM('Beginner', 'Intermediate', 'Advanced') NOT NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- CompetitorScores table (stores up to 5 scores per player PER LEVEL)
CREATE TABLE CompetitorScores (
    scoreID INT AUTO_INCREMENT PRIMARY KEY,
    competitorID INT NOT NULL,
    level ENUM('Beginner', 'Intermediate', 'Advanced') NOT NULL,
    score1 INT DEFAULT NULL,
    score2 INT DEFAULT NULL,
    score3 INT DEFAULT NULL,
    score4 INT DEFAULT NULL,
    score5 INT DEFAULT NULL,
    roundsPlayed INT DEFAULT 0,
    lastPlayed TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_competitor_level (competitorID, level),
    FOREIGN KEY (competitorID) REFERENCES Users(userID) ON DELETE CASCADE
);

-- Insert sample admin user
INSERT INTO Users (firstName, lastName, email, password, role, level) VALUES
('Admin', 'User', 'admin@quiz.com', 'admin123', 'Admin', 'Advanced');

-- Insert sample players (matching assignment example)
INSERT INTO Users (firstName, lastName, email, password, role, level) VALUES
('Alice', 'Green', 'alice@email.com', 'pass123', 'Player', 'Beginner'),
('Bob', 'Brown', 'bob@email.com', 'pass123', 'Player', 'Intermediate'),
('Carol', 'White', 'carol@email.com', 'pass123', 'Player', 'Advanced'),
('David', 'Black', 'david@email.com', 'pass123', 'Player', 'Advanced');

-- Insert sample players into Competitors table
INSERT INTO Competitors (competitorID, firstName, lastName, email, level, overallScore, roundsPlayed) VALUES
(2, 'Alice', 'Green', 'alice@email.com', 'Beginner', 3.6, 5),
(3, 'Bob', 'Brown', 'bob@email.com', 'Intermediate', 4.1, 5),
(4, 'Carol', 'White', 'carol@email.com', 'Advanced', 4.6, 5),
(5, 'David', 'Black', 'david@email.com', 'Advanced', 4.5, 5);

-- Insert sample scores (matching assignment example) - scores per level
-- Alice Green plays Beginner: 4, 3, 5, 2, 4
INSERT INTO CompetitorScores (competitorID, level, score1, score2, score3, score4, score5, roundsPlayed) VALUES
(2, 'Beginner', 4, 3, 5, 2, 4, 5);

-- Bob Brown plays Intermediate: 3, 4, 4, 5, 4
INSERT INTO CompetitorScores (competitorID, level, score1, score2, score3, score4, score5, roundsPlayed) VALUES
(3, 'Intermediate', 3, 4, 4, 5, 4, 5);

-- Carol White plays Advanced: 5, 5, 4, 4, 5
INSERT INTO CompetitorScores (competitorID, level, score1, score2, score3, score4, score5, roundsPlayed) VALUES
(4, 'Advanced', 5, 5, 4, 4, 5, 5);

-- David Black plays Advanced: 4, 4, 5, 5, 4 AND Beginner: 3, 4, 5
INSERT INTO CompetitorScores (competitorID, level, score1, score2, score3, score4, score5, roundsPlayed) VALUES
(5, 'Advanced', 4, 4, 5, 5, 4, 5),
(5, 'Beginner', 3, 4, 5, NULL, NULL, 3);

-- Insert sample questions - Beginner level
INSERT INTO Questions (questionText, optionA, optionB, optionC, optionD, correctOption, difficulty) VALUES
('What is the largest continent on Earth?', 'Africa', 'Europe', 'Asia', 'North America', 'C', 'Beginner'),
('How many legs does a spider have?', '6', '8', '10', '4', 'B', 'Beginner'),
('Which gas do plants absorb from the air?', 'Oxygen', 'Nitrogen', 'Carbon Dioxide', 'Hydrogen', 'C', 'Beginner'),
('What is the boiling point of water in Celsius?', '50', '75', '100', '150', 'C', 'Beginner'),
('Which shape has three sides?', 'Square', 'Circle', 'Rectangle', 'Triangle', 'D', 'Beginner'),
('What is the currency of Japan?', 'Yuan', 'Won', 'Yen', 'Rupee', 'C', 'Beginner'),
('Which organ pumps blood through the body?', 'Brain', 'Liver', 'Lungs', 'Heart', 'D', 'Beginner'),
('How many vowels are in the English alphabet?', '3', '4', '5', '6', 'C', 'Beginner');

-- Insert sample questions - Intermediate level
INSERT INTO Questions (questionText, optionA, optionB, optionC, optionD, correctOption, difficulty) VALUES
('What is the smallest prime number?', '0', '1', '2', '3', 'C', 'Intermediate'),
('Which planet has the most moons?', 'Jupiter', 'Saturn', 'Uranus', 'Neptune', 'B', 'Intermediate'),
('What does DNA stand for?', 'Deoxyribose Nucleic Acid', 'Deoxyribonucleic Acid', 'Dinitro Nucleic Acid', 'Dynamic Nucleic Acid', 'B', 'Intermediate'),
('In which country is the Great Barrier Reef located?', 'Brazil', 'Indonesia', 'Australia', 'Philippines', 'C', 'Intermediate'),
('Who invented the telephone?', 'Thomas Edison', 'Nikola Tesla', 'Alexander Graham Bell', 'Guglielmo Marconi', 'C', 'Intermediate'),
('What is the chemical formula for table salt?', 'NaO', 'KCl', 'NaCl', 'CaCl2', 'C', 'Intermediate'),
('Which blood type is the universal donor?', 'A positive', 'B negative', 'AB positive', 'O negative', 'D', 'Intermediate'),
('What is the tallest mountain in the world?', 'K2', 'Kangchenjunga', 'Mount Everest', 'Lhotse', 'C', 'Intermediate');

-- Insert sample questions - Advanced level
INSERT INTO Questions (questionText, optionA, optionB, optionC, optionD, correctOption, difficulty) VALUES
('What is the powerhouse of a cell?', 'Nucleus', 'Ribosome', 'Mitochondria', 'Golgi Body', 'C', 'Advanced'),
('What is the integral of 2x with respect to x?', 'x', '2x', 'x squared', 'x squared plus C', 'D', 'Advanced'),
('Which sorting algorithm has the best average time complexity?', 'Bubble Sort', 'Selection Sort', 'Merge Sort', 'Insertion Sort', 'C', 'Advanced'),
('What is Heisenbergs Uncertainty Principle about?', 'Energy conservation', 'Position and momentum', 'Speed of light', 'Gravity waves', 'B', 'Advanced'),
('Which data structure uses FIFO ordering?', 'Stack', 'Queue', 'Tree', 'Graph', 'B', 'Advanced'),
('What is the Big O notation for accessing an element in a hash table?', 'O(n)', 'O(log n)', 'O(1)', 'O(n log n)', 'C', 'Advanced'),
('Which protocol is used for secure web communication?', 'HTTP', 'FTP', 'HTTPS', 'SMTP', 'C', 'Advanced'),
('What is the value of Eulers number (e) to two decimal places?', '2.14', '2.72', '3.14', '1.62', 'B', 'Advanced');

-- Create indexes for better performance
CREATE INDEX idx_users_email ON Users(email);
CREATE INDEX idx_users_role ON Users(role);
CREATE INDEX idx_questions_difficulty ON Questions(difficulty);
CREATE INDEX idx_scores_competitor ON CompetitorScores(competitorID);
CREATE INDEX idx_competitors_level ON Competitors(level);

-- Verify data
SELECT 'Database setup complete!' AS Status;
SELECT COUNT(*) AS 'Total Users' FROM Users;
SELECT COUNT(*) AS 'Total Competitors' FROM Competitors;
SELECT COUNT(*) AS 'Total Questions' FROM Questions;
SELECT COUNT(*) AS 'Total Score Records' FROM CompetitorScores;

-- Show competitor table as per assignment requirement
SELECT '--- Competitor Table ---' AS Info;
SELECT 
    c.competitorID AS 'Competitor ID',
    CONCAT(c.firstName, ' ', c.lastName) AS 'Name',
    c.level AS 'Level',
    c.overallScore AS 'Overall Score',
    c.roundsPlayed AS 'Rounds Played'
FROM Competitors c
ORDER BY c.competitorID;