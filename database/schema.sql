-- Techno India University, Kolkata — Transport Delay and Route Feedback System
-- Demo rows below are illustrative sample observations and route names, not verified university records.
CREATE DATABASE IF NOT EXISTS college_transport CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE college_transport;

CREATE TABLE IF NOT EXISTS transport_route (
  id INT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(12) NOT NULL UNIQUE,
  name VARCHAR(80) NOT NULL,
  origin VARCHAR(80) NOT NULL,
  destination VARCHAR(80) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS bus (
  id INT PRIMARY KEY AUTO_INCREMENT,
  registration_number VARCHAR(20) NOT NULL UNIQUE,
  capacity TINYINT UNSIGNED NOT NULL,
  route_id INT NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_bus_route FOREIGN KEY (route_id) REFERENCES transport_route(id),
  CONSTRAINT chk_bus_capacity CHECK (capacity BETWEEN 1 AND 100)
);

CREATE TABLE IF NOT EXISTS arrival_observation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  bus_id INT NOT NULL,
  route_id INT NOT NULL,
  observation_date DATE NOT NULL,
  stop_name VARCHAR(80) NOT NULL,
  scheduled_time TIME NOT NULL,
  actual_time TIME NOT NULL,
  recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_observation_bus FOREIGN KEY (bus_id) REFERENCES bus(id),
  CONSTRAINT fk_observation_route FOREIGN KEY (route_id) REFERENCES transport_route(id),
  CONSTRAINT uq_bus_stop_day UNIQUE (bus_id, observation_date, stop_name),
  INDEX idx_observation_date_route (observation_date, route_id)
);

CREATE TABLE IF NOT EXISTS route_feedback (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  route_id INT NOT NULL,
  category ENUM('Delay','Safety','Cleanliness','Crowding','Driver','Other') NOT NULL,
  rating TINYINT UNSIGNED NOT NULL,
  message VARCHAR(1000) NOT NULL,
  submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_feedback_route FOREIGN KEY (route_id) REFERENCES transport_route(id),
  CONSTRAINT chk_feedback_rating CHECK (rating BETWEEN 1 AND 5),
  INDEX idx_feedback_route_time (route_id, submitted_at)
);

-- Default route and bus directory matching the five campus shuttle routes (editable on Buses & routes).
-- arrival_observation and route_feedback intentionally start empty for real student/field data.
INSERT INTO transport_route (code,name,origin,destination,active) VALUES
  ('R01','Salt Lake Sector V','Salt Lake Sector V','Techno India University, Kolkata',TRUE),
  ('R02','Howrah','Howrah','Techno India University, Kolkata',TRUE),
  ('R03','Garia','Garia','Techno India University, Kolkata',TRUE),
  ('R04','Barasat','Barasat','Techno India University, Kolkata',TRUE),
  ('R05','Behala','Behala','Techno India University, Kolkata',TRUE)
ON DUPLICATE KEY UPDATE name=VALUES(name),origin=VALUES(origin),destination=VALUES(destination),active=VALUES(active);

INSERT INTO bus (registration_number,capacity,route_id,active) VALUES
  ('TIU-BUS-01',40,(SELECT id FROM transport_route WHERE code='R01'),TRUE),
  ('TIU-BUS-02',40,(SELECT id FROM transport_route WHERE code='R02'),TRUE),
  ('TIU-BUS-03',40,(SELECT id FROM transport_route WHERE code='R03'),TRUE),
  ('TIU-BUS-04',40,(SELECT id FROM transport_route WHERE code='R04'),TRUE),
  ('TIU-BUS-05',40,(SELECT id FROM transport_route WHERE code='R05'),TRUE)
ON DUPLICATE KEY UPDATE capacity=VALUES(capacity),route_id=VALUES(route_id),active=VALUES(active);
