package com.airline.reservation.common.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

public final class ReservationCodeGenerator {
    private static final AtomicInteger COUNTER = new AtomicInteger(1000);

    private ReservationCodeGenerator() {
    }

    public static String nextCode(String flightNumber) {
        String timestamp = new SimpleDateFormat("yyMMddHHmmss").format(new Date());
        return flightNumber + "-" + timestamp + "-" + COUNTER.incrementAndGet();
    }
}
