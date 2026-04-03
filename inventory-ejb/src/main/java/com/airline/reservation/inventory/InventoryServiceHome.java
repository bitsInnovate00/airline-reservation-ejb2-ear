package com.airline.reservation.inventory;

import java.rmi.RemoteException;

import javax.ejb.CreateException;
import javax.ejb.EJBHome;

public interface InventoryServiceHome extends EJBHome {
    InventoryServiceRemote create() throws CreateException, RemoteException;
}
