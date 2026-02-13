package com.train.book;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class BookingConcurrencyTest {

    public static void main(String[] args) throws Exception {

        int totalSeats = 50;
        int totalThreads = 20;
        long testDurationMillis = 60_000; // 1 menit

        Train train = new Train(totalSeats);
        BookingService service = new BookingService(train); // BUGGY

        ExecutorService executor = Executors.newFixedThreadPool(totalThreads);

        AtomicInteger successCounter = new AtomicInteger();
        AtomicInteger failedCounter = new AtomicInteger();

        long endTime = System.currentTimeMillis() + testDurationMillis;

        System.out.println("  Starting concurrency test for 1 minute...");

        for (int i = 0; i < totalThreads; i++) {
            executor.submit(() -> {
                while (System.currentTimeMillis() < endTime) {
                    if (service.bookSeat()) {
                        successCounter.incrementAndGet();
                    } else {
                        failedCounter.incrementAndGet();
                    }

                    // simulasi user think-time
                    try {
                        Thread.sleep(30);
                    } catch (InterruptedException ignored) {}
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(2, TimeUnit.MINUTES);

        System.out.println("===== CONCURRENCY TEST RESULT (1 MINUTE) =====");
        System.out.println("Total Threads : " + totalThreads);
        System.out.println("Success Booking: " + successCounter.get());
        System.out.println("Failed Booking : " + failedCounter.get());
        System.out.println("Remaining Seats: " + train.getAvailableSeats());

        if (successCounter.get() > totalSeats) {
            System.out.println(" OVERBOOKING DETECTED!");
        } else {
            System.out.println(" Booking is consistent.");
        }
    }
}
