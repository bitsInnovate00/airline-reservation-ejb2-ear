package com.airline.reservation.booking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

import com.airline.reservation.common.dto.BookingRequest;

public class BookingDao {

    public void insertBooking(Connection connection, String reservationCode, BookingRequest request) throws SQLException {
    ensureSchema(connection);
        String sql = "INSERT INTO reservations (reservation_code, customer_name, flight_number, travel_date, seat_count, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, reservationCode);
            statement.setString(2, request.getCustomerName());
            statement.setString(3, request.getFlightNumber());
            statement.setString(4, request.getTravelDate());
            statement.setInt(5, request.getRequestedSeats());
            statement.setString(6, "CONFIRMED");
            statement.executeUpdate();
        }
    }

    private void ensureSchema(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS reservations ("
                    + "reservation_code VARCHAR(64) PRIMARY KEY, "
                    + "customer_name VARCHAR(120) NOT NULL, "
                    + "flight_number VARCHAR(20) NOT NULL, "
                    + "travel_date VARCHAR(10) NOT NULL, "
                    + "seat_count INT NOT NULL, "
                    + "status VARCHAR(32) NOT NULL"
                    + ")");
        }
    }
}
