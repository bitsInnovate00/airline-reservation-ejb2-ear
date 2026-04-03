package com.airline.reservation.inventory;

import java.rmi.RemoteException;
import java.sql.Connection;
import java.sql.SQLException;

import javax.ejb.CreateException;
import javax.ejb.EJBException;
import javax.ejb.SessionBean;
import javax.ejb.SessionContext;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

import com.airline.reservation.inventory.dao.InventoryDao;

public class InventoryServiceBean implements SessionBean {
    private static final long serialVersionUID = 1L;

    private transient SessionContext sessionContext;
    private final InventoryDao inventoryDao = new InventoryDao();

    public void ejbCreate() throws CreateException {
        // Required EJB 2.x lifecycle method for stateless session bean.
    }

    @Override
    public void setSessionContext(SessionContext sessionContext) throws EJBException, RemoteException {
        this.sessionContext = sessionContext;
    }

    @Override
    public void ejbRemove() throws EJBException, RemoteException {
    }

    @Override
    public void ejbActivate() throws EJBException, RemoteException {
    }

    @Override
    public void ejbPassivate() throws EJBException, RemoteException {
    }

    public int getAvailableSeats(String flightNumber, String travelDate) {
        try (Connection connection = lookupDataSource().getConnection()) {
            return inventoryDao.findAvailableSeats(connection, flightNumber, travelDate);
        } catch (SQLException | NamingException ex) {
            throw new EJBException("Failed to query seat inventory", ex);
        }
    }

    public boolean reserveSeats(String flightNumber, String travelDate, int seatsRequested) {
        try (Connection connection = lookupDataSource().getConnection()) {
            return inventoryDao.decrementSeats(connection, flightNumber, travelDate, seatsRequested);
        } catch (SQLException | NamingException ex) {
            sessionContext.setRollbackOnly();
            throw new EJBException("Failed to reserve inventory", ex);
        }
    }

    private DataSource lookupDataSource() throws NamingException {
        InitialContext context = new InitialContext();
        return (DataSource) context.lookup("java:/jdbc/AirlineDS");
    }
}
