-- Training-only table. Safe to drop/recreate. Not OpenClinic production tables.
CREATE DATABASE IF NOT EXISTS training_hospital
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE training_hospital;

CREATE TABLE IF NOT EXISTS patients (
  id INT AUTO_INCREMENT PRIMARY KEY,
  first_name VARCHAR(80) NOT NULL,
  last_name VARCHAR(80) NOT NULL,
  gender CHAR(1) NOT NULL,
  birth_date DATE NULL,
  phone VARCHAR(40) NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO patients (first_name, last_name, gender, birth_date, phone) VALUES
  ('Jean', 'Mukiza', 'M', '1990-05-10', '0788000001'),
  ('Alice', 'Uwase', 'F', '1995-11-22', '0788000002');
