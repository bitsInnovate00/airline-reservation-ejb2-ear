package com.airline.reservation.rest;

import java.rmi.RemoteException;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.CreateException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;

import com.airline.reservation.booking.BookingServiceHome;
import com.airline.reservation.booking.BookingServiceRemote;
import com.airline.reservation.common.dto.BookingRequest;
import com.airline.reservation.common.dto.BookingResult;
import com.airline.reservation.inventory.InventoryServiceHome;
import com.airline.reservation.inventory.InventoryServiceRemote;

@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookingResource {

    @POST
    public BookingResult createBooking(BookingRequest request) {
        validateBookingRequest(request);

        try {
            BookingServiceRemote bookingService = lookupBookingService();
            return bookingService.createBooking(request);
        } catch (Exception ex) {
            throw new WebApplicationException("Booking API failed: " + ex.getMessage(), 500);
        }
    }

    @GET
    @Path("/availability")
    public Map<String, Object> getAvailability(@QueryParam("flightNumber") String flightNumber,
            @QueryParam("travelDate") String travelDate) {
        if (isBlank(flightNumber) || isBlank(travelDate)) {
            throw new WebApplicationException("flightNumber and travelDate are required", 400);
        }

        try {
            InventoryServiceRemote inventoryService = lookupInventoryService();
            int availableSeats = inventoryService.getAvailableSeats(flightNumber, travelDate);

            Map<String, Object> response = new HashMap<>();
            response.put("flightNumber", flightNumber);
            response.put("travelDate", travelDate);
            response.put("availableSeats", availableSeats);
            return response;
        } catch (Exception ex) {
            throw new WebApplicationException("Inventory API failed: " + ex.getMessage(), 500);
        }
    }

    private BookingServiceRemote lookupBookingService() throws NamingException, CreateException, RemoteException {
        InitialContext context = new InitialContext();
        BookingServiceHome home = (BookingServiceHome) lookupFirst(context,
                "ejb/BookingService",
                "java:app/booking-ejb-1.0.0-SNAPSHOT/BookingServiceEJB!com.airline.reservation.booking.BookingServiceHome",
                "java:global/airline-ear-1.0.0-SNAPSHOT/booking-ejb-1.0.0-SNAPSHOT/BookingServiceEJB!com.airline.reservation.booking.BookingServiceHome");
        return home.create();
    }

    private InventoryServiceRemote lookupInventoryService() throws NamingException, CreateException, RemoteException {
        InitialContext context = new InitialContext();
        InventoryServiceHome home = (InventoryServiceHome) lookupFirst(context,
                "ejb/InventoryService",
                "java:app/inventory-ejb-1.0.0-SNAPSHOT/InventoryServiceEJB!com.airline.reservation.inventory.InventoryServiceHome",
                "java:global/airline-ear-1.0.0-SNAPSHOT/inventory-ejb-1.0.0-SNAPSHOT/InventoryServiceEJB!com.airline.reservation.inventory.InventoryServiceHome");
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

    private void validateBookingRequest(BookingRequest request) {
        if (request == null || isBlank(request.getCustomerName()) || isBlank(request.getFlightNumber())
                || isBlank(request.getTravelDate()) || request.getRequestedSeats() <= 0) {
            throw new WebApplicationException("Invalid booking request payload", 400);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
