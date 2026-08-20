CREATE DATABASE IF NOT EXISTS weatherwise;
USE weatherwise;

CREATE TABLE IF NOT EXISTS search_history (
    id INT PRIMARY KEY AUTO_INCREMENT,
    city VARCHAR(100) NOT NULL,
    searched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO search_history(city) VALUES
('Belagavi'),
('Bengaluru'),
('Mumbai');
