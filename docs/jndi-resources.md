# Required JNDI Resources

- JDBC DataSource: `java:/jdbc/AirlineDS`
- JMS XA ConnectionFactory: `java:/JmsXA`
- JMS Queue: `queue/ReservationNotificationQueue`
- EJB JNDI:
  - `ejb/InventoryService`
  - `ejb/BookingService`
