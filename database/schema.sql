CREATE DATABASE IF NOT EXISTS bus_reservation;
CREATE USER IF NOT EXISTS 'busapp'@'localhost' IDENTIFIED BY 'change_me';
GRANT SELECT,INSERT,UPDATE,DELETE ON bus_reservation.* TO 'busapp'@'localhost';
FLUSH PRIVILEGES;
USE bus_reservation;
CREATE TABLE users(id BIGINT PRIMARY KEY AUTO_INCREMENT,full_name VARCHAR(100) NOT NULL,email VARCHAR(150) NOT NULL UNIQUE,password_hash VARCHAR(100) NOT NULL,created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);
CREATE TABLE buses(id BIGINT PRIMARY KEY AUTO_INCREMENT,bus_name VARCHAR(100) NOT NULL,bus_number VARCHAR(30) NOT NULL UNIQUE,bus_type VARCHAR(50) NOT NULL DEFAULT 'AC',total_seats INT NOT NULL DEFAULT 40);
CREATE TABLE routes(id BIGINT PRIMARY KEY AUTO_INCREMENT,source_city VARCHAR(100) NOT NULL,destination_city VARCHAR(100) NOT NULL,distance_km INT);
CREATE TABLE schedules(id BIGINT PRIMARY KEY AUTO_INCREMENT,bus_id BIGINT NOT NULL,route_id BIGINT NOT NULL,departure_time DATETIME NOT NULL,arrival_time DATETIME NOT NULL,fare DECIMAL(10,2) NOT NULL,FOREIGN KEY(bus_id) REFERENCES buses(id),FOREIGN KEY(route_id) REFERENCES routes(id),INDEX idx_departure(departure_time));
CREATE TABLE bookings(id BIGINT PRIMARY KEY AUTO_INCREMENT,user_id BIGINT NOT NULL,schedule_id BIGINT NOT NULL,booking_reference VARCHAR(50) NOT NULL UNIQUE,booking_status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',total_amount DECIMAL(10,2) NOT NULL,created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(user_id) REFERENCES users(id),FOREIGN KEY(schedule_id) REFERENCES schedules(id));
CREATE TABLE booking_seats(id BIGINT PRIMARY KEY AUTO_INCREMENT,schedule_id BIGINT NOT NULL,booking_id BIGINT NOT NULL,seat_number VARCHAR(8) NOT NULL,FOREIGN KEY(schedule_id) REFERENCES schedules(id),FOREIGN KEY(booking_id) REFERENCES bookings(id),UNIQUE KEY unique_schedule_seat(schedule_id,seat_number));
INSERT IGNORE INTO buses(bus_name,bus_number,bus_type,total_seats) VALUES('Demo Express','MH-12-DEMO-01','AC Sleeper',40);
INSERT INTO routes(source_city,destination_city,distance_km) SELECT 'Pune','Mumbai',150 WHERE NOT EXISTS(SELECT 1 FROM routes WHERE source_city='Pune' AND destination_city='Mumbai');
INSERT INTO schedules(bus_id,route_id,departure_time,arrival_time,fare)
SELECT b.id,r.id,DATE_ADD(CURRENT_DATE,INTERVAL 1 DAY)+INTERVAL 22 HOUR,DATE_ADD(CURRENT_DATE,INTERVAL 2 DAY)+INTERVAL 2 HOUR,650
FROM buses b JOIN routes r ON r.source_city='Pune' AND r.destination_city='Mumbai'
WHERE b.bus_number='MH-12-DEMO-01' AND NOT EXISTS(SELECT 1 FROM schedules s WHERE s.bus_id=b.id AND DATE(s.departure_time)=DATE_ADD(CURRENT_DATE,INTERVAL 1 DAY));
