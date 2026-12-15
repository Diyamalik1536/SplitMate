
CREATE DATABASE IF NOT EXISTS splitmate_db;

USE splitmate_db;

-- Groups table
CREATE TABLE IF NOT EXISTS `groups` (
    group_id INT PRIMARY KEY AUTO_INCREMENT,
    group_name VARCHAR(100) NOT NULL,
    total_budget DECIMAL(12,2) NOT NULL
);

-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE
);

-- Group members table
CREATE TABLE IF NOT EXISTS group_members (
    group_id INT NOT NULL,
    user_id INT NOT NULL,

    PRIMARY KEY (group_id, user_id),

    FOREIGN KEY (group_id)
        REFERENCES `groups`(group_id)
        ON DELETE CASCADE,

    FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- Expenses table
CREATE TABLE IF NOT EXISTS expenses (
    expense_id INT PRIMARY KEY AUTO_INCREMENT,
    group_id INT NOT NULL,
    description VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    paid_by_user_id INT NOT NULL,
    expense_date DATE NOT NULL DEFAULT (CURRENT_DATE),

    FOREIGN KEY (group_id)
        REFERENCES `groups`(group_id)
        ON DELETE CASCADE,

    FOREIGN KEY (paid_by_user_id)
        REFERENCES users(user_id)
);

-- Expense split details
CREATE TABLE IF NOT EXISTS expense_splits (
    split_id INT PRIMARY KEY AUTO_INCREMENT,
    expense_id INT NOT NULL,
    user_id INT NOT NULL,
    split_type VARCHAR(20) NOT NULL,
    percentage DECIMAL(5,2),
    share_amount DECIMAL(12,2) NOT NULL,

    UNIQUE (expense_id, user_id),

    FOREIGN KEY (expense_id)
        REFERENCES expenses(expense_id)
        ON DELETE CASCADE,

    FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);

