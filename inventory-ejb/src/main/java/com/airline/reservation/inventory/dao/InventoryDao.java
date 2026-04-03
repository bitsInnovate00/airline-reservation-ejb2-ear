package com.airline.reservation.inventory.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class InventoryDao {

    public int findAvailableSeats(Connection connection, String flightNumber, String travelDate) throws SQLException {
        ensureSchema(connection);
        String sql = "SELECT available_seats FROM flight_inventory WHERE flight_number = ? AND travel_date = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, flightNumber);
            statement.setString(2, travelDate);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        }
    }

    public boolean decrementSeats(Connection connection, String flightNumber, String travelDate, int seatsRequested)
            throws SQLException {
        ensureSchema(connection);
        String sql = "UPDATE flight_inventory "
                + "SET available_seats = available_seats - ? "
                + "WHERE flight_number = ? AND travel_date = ? AND available_seats >= ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, seatsRequested);
            statement.setString(2, flightNumber);
            statement.setString(3, travelDate);
            statement.setInt(4, seatsRequested);
            return statement.executeUpdate() == 1;
        }
    }

    private void ensureSchema(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS flight_inventory ("
                    + "flight_number VARCHAR(20) NOT NULL, "
                    + "travel_date VARCHAR(10) NOT NULL, "
                    + "available_seats INT NOT NULL, "
                    + "PRIMARY KEY (flight_number, travel_date)"
                    + ")");

            statement.execute("CREATE TABLE IF NOT EXISTS reservations ("
                    + "reservation_code VARCHAR(64) PRIMARY KEY, "
                    + "customer_name VARCHAR(120) NOT NULL, "
                    + "flight_number VARCHAR(20) NOT NULL, "
                    + "travel_date VARCHAR(10) NOT NULL, "
                    + "seat_count INT NOT NULL, "
                    + "status VARCHAR(32) NOT NULL"
                    + ")");

                statement.execute("INSERT INTO flight_inventory (flight_number, travel_date, available_seats) "
                    + "SELECT 'AI101', '2026-03-30', 120 WHERE NOT EXISTS ("
                    + "SELECT 1 FROM flight_inventory WHERE flight_number = 'AI101' AND travel_date = '2026-03-30')");
        }
    }
}
