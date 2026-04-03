package com.airline.reservation.booking;

import java.rmi.RemoteException;

import javax.ejb.CreateException;
import javax.ejb.EJBHome;

public interface BookingServiceHome extends EJBHome {
    BookingServiceRemote create() throws CreateException, RemoteException;
}
