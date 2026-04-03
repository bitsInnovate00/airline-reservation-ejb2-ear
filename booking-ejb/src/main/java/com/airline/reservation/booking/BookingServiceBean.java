package com.airline.reservation.booking;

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

import com.airline.reservation.booking.dao.BookingDao;
import com.airline.reservation.booking.jms.NotificationPublisher;
import com.airline.reservation.common.dto.BookingRequest;
import com.airline.reservation.common.dto.BookingResult;
import com.airline.reservation.common.util.ReservationCodeGenerator;
import com.airline.reservation.inventory.InventoryServiceHome;
import com.airline.reservation.inventory.InventoryServiceRemote;

public class BookingServiceBean implements SessionBean {
    private static final long serialVersionUID = 1L;

    private transient SessionContext sessionContext;
    private final BookingDao bookingDao = new BookingDao();
    private final NotificationPublisher publisher = new NotificationPublisher();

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

    public BookingResult createBooking(BookingRequest request) {
        String reservationCode = ReservationCodeGenerator.nextCode(request.getFlightNumber());

        try {
            InventoryServiceRemote inventoryService = lookupInventoryService();
            boolean reserved = inventoryService.reserveSeats(
                    request.getFlightNumber(),
                    request.getTravelDate(),
                    request.getRequestedSeats());

            if (!reserved) {
                throw new EJBException("Not enough seats available");
            }

            try (Connection connection = lookupDataSource().getConnection()) {
                bookingDao.insertBooking(connection, reservationCode, request);
            }

            publisher.publishReservationCreated(reservationCode);

            BookingResult result = new BookingResult();
            result.setReservationCode(reservationCode);
            result.setStatus("CONFIRMED");
            return result;
        } catch (Exception ex) {
            sessionContext.setRollbackOnly();
            throw new EJBException("Booking transaction failed", ex);
        }
    }

    private InventoryServiceRemote lookupInventoryService() throws NamingException, CreateException, RemoteException {
        InitialContext context = new InitialContext();
        Object reference = lookupFirst(context,
                "ejb/InventoryService",
                "java:app/inventory-ejb-1.0.0-SNAPSHOT/InventoryServiceEJB!com.airline.reservation.inventory.InventoryServiceHome",
                "java:global/airline-ear-1.0.0-SNAPSHOT/inventory-ejb-1.0.0-SNAPSHOT/InventoryServiceEJB!com.airline.reservation.inventory.InventoryServiceHome");
        InventoryServiceHome home = (InventoryServiceHome) reference;
        return home.create();
    }

    private Object lookupFirst(InitialContext context, String... names) throws NamingException {
        NamingException last = null;
        for (String name : names) {
            try {
                return context.lookup(name);
            } catch (NamingException ex) {
                last = ex;
            }
        }
        throw last;
    }

    private DataSource lookupDataSource() throws NamingException {
        InitialContext context = new InitialContext();
        return (DataSource) context.lookup("java:/jdbc/AirlineDS");
    }
}
