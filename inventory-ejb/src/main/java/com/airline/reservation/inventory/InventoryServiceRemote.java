package com.airline.reservation.inventory;

import java.rmi.RemoteException;

import javax.ejb.EJBObject;

public interface InventoryServiceRemote extends EJBObject {
    boolean reserveSeats(String flightNumber, String travelDate, int seatsRequested) throws RemoteException;

    int getAvailableSeats(String flightNumber, String travelDate) throws RemoteException;
}
