package com.airline.reservation.booking;

import java.rmi.RemoteException;

import javax.ejb.EJBObject;

import com.airline.reservation.common.dto.BookingRequest;
import com.airline.reservation.common.dto.BookingResult;

public interface BookingServiceRemote extends EJBObject {
    BookingResult createBooking(BookingRequest request) throws RemoteException;
}
