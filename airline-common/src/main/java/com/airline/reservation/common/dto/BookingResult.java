package com.airline.reservation.common.dto;

import java.io.Serializable;

public class BookingResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private String reservationCode;
    private String status;

    public String getReservationCode() {
        return reservationCode;
    }

    public void setReservationCode(String reservationCode) {
        this.reservationCode = reservationCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
