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

-- Re-runnable demonstration records. Three routes are observed on five dates.
INSERT INTO transport_route (code,name,origin,destination,active) VALUES
  ('R01','North Shuttle (Demo)','North Pickup Point (Demo)','Techno India University, Kolkata',TRUE),
  ('R02','Central Shuttle (Demo)','Central Pickup Point (Demo)','Techno India University, Kolkata',TRUE),
  ('R03','East Shuttle (Demo)','East Pickup Point (Demo)','Techno India University, Kolkata',TRUE)
ON DUPLICATE KEY UPDATE name=VALUES(name),origin=VALUES(origin),destination=VALUES(destination),active=VALUES(active);

-- Convert the earlier generic demo bus labels when this seed is rerun on an existing project database.
UPDATE bus SET registration_number=CASE registration_number
  WHEN 'KA-01-AB-1001' THEN 'TIU-DEMO-01'
  WHEN 'KA-01-AB-1002' THEN 'TIU-DEMO-02'
  WHEN 'KA-01-AB-1003' THEN 'TIU-DEMO-03'
  ELSE registration_number END
WHERE registration_number IN ('KA-01-AB-1001','KA-01-AB-1002','KA-01-AB-1003');

INSERT INTO bus (registration_number,capacity,route_id,active) VALUES
  ('TIU-DEMO-01',40,(SELECT id FROM transport_route WHERE code='R01'),TRUE),
  ('TIU-DEMO-02',36,(SELECT id FROM transport_route WHERE code='R02'),TRUE),
  ('TIU-DEMO-03',42,(SELECT id FROM transport_route WHERE code='R03'),TRUE)
ON DUPLICATE KEY UPDATE capacity=VALUES(capacity),route_id=VALUES(route_id),active=VALUES(active);

INSERT INTO arrival_observation (bus_id,route_id,observation_date,stop_name,scheduled_time,actual_time)
SELECT b.id,r.id,d.observation_date,'Main Gate',d.scheduled_time,d.actual_time
FROM (
  SELECT 'R01' route_code, DATE '2026-11-30' observation_date, TIME '07:30:00' scheduled_time, TIME '07:42:00' actual_time UNION ALL
  SELECT 'R01', DATE '2026-12-01', TIME '07:30:00', TIME '07:39:00' UNION ALL
  SELECT 'R01', DATE '2026-12-02', TIME '07:30:00', TIME '07:51:00' UNION ALL
  SELECT 'R01', DATE '2026-12-03', TIME '07:30:00', TIME '07:36:00' UNION ALL
  SELECT 'R01', DATE '2026-12-04', TIME '07:30:00', TIME '07:48:00' UNION ALL
  SELECT 'R02', DATE '2026-11-30', TIME '08:00:00', TIME '07:58:00' UNION ALL
  SELECT 'R02', DATE '2026-12-01', TIME '08:00:00', TIME '08:02:00' UNION ALL
  SELECT 'R02', DATE '2026-12-02', TIME '08:00:00', TIME '08:00:00' UNION ALL
  SELECT 'R02', DATE '2026-12-03', TIME '08:00:00', TIME '07:59:00' UNION ALL
  SELECT 'R02', DATE '2026-12-04', TIME '08:00:00', TIME '08:04:00' UNION ALL
  SELECT 'R03', DATE '2026-11-30', TIME '07:45:00', TIME '07:50:00' UNION ALL
  SELECT 'R03', DATE '2026-12-01', TIME '07:45:00', TIME '07:44:00' UNION ALL
  SELECT 'R03', DATE '2026-12-02', TIME '07:45:00', TIME '07:58:00' UNION ALL
  SELECT 'R03', DATE '2026-12-03', TIME '07:45:00', TIME '07:46:00' UNION ALL
  SELECT 'R03', DATE '2026-12-04', TIME '07:45:00', TIME '07:45:00'
) d
JOIN transport_route r ON r.code=d.route_code
JOIN bus b ON b.route_id=r.id AND b.registration_number=CASE r.code
  WHEN 'R01' THEN 'TIU-DEMO-01'
  WHEN 'R02' THEN 'TIU-DEMO-02'
  ELSE 'TIU-DEMO-03' END
ON DUPLICATE KEY UPDATE route_id=VALUES(route_id),scheduled_time=VALUES(scheduled_time),actual_time=VALUES(actual_time);

UPDATE route_feedback
SET message='The TIU North Shuttle has arrived late several mornings this week.'
WHERE message='The Garden Town bus has arrived late several mornings this week.';

INSERT INTO route_feedback (route_id,category,rating,message)
SELECT id,'Delay',3,'The TIU North Shuttle has arrived late several mornings this week.' FROM transport_route WHERE code='R01'
AND NOT EXISTS (SELECT 1 FROM route_feedback f WHERE f.route_id=transport_route.id AND f.message='The TIU North Shuttle has arrived late several mornings this week.');
