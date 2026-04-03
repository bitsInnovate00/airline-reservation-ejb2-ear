CREATE TABLE flight_inventory (
    flight_number VARCHAR(20) NOT NULL,
    travel_date VARCHAR(10) NOT NULL,
    available_seats INT NOT NULL,
    PRIMARY KEY (flight_number, travel_date)
);

CREATE TABLE reservations (
    reservation_code VARCHAR(64) PRIMARY KEY,
    customer_name VARCHAR(120) NOT NULL,
    flight_number VARCHAR(20) NOT NULL,
    travel_date VARCHAR(10) NOT NULL,
    seat_count INT NOT NULL,
    status VARCHAR(32) NOT NULL
);

INSERT INTO flight_inventory (flight_number, travel_date, available_seats)
VALUES ('AI101', '2026-03-30', 120);
