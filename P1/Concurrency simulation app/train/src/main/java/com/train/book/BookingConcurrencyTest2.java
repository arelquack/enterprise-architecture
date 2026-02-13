package com.train.book;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ThreadLocalRandom;

public class BookingConcurrencyTest2 {

    public static void main(String[] args) throws Exception {

        int totalSeats = 300;       // diperbesar agar bertahap
        int totalThreads = 20;
        long testDurationMillis = 60_000;
        long monitorInterval = 5_000;

        Train train = new Train(totalSeats);
        BookingService service = new BookingService(train);

        ExecutorService executor = Executors.newFixedThreadPool(totalThreads);
        ScheduledExecutorService monitor = Executors.newSingleThreadScheduledExecutor();

        AtomicInteger success = new AtomicInteger();
        AtomicInteger failed = new AtomicInteger();

        long startTime = System.currentTimeMillis();
        long endTime = startTime + testDurationMillis;

        System.out.println("=== CHAOS CONCURRENCY TEST STARTED ===");

        // =========================
        // Worker Threads (Dynamic Load)
        // =========================
        for (int i = 0; i < totalThreads; i++) {

            executor.submit(() -> {

                while (System.currentTimeMillis() < endTime) {

                    try {

                        if (service.bookSeat()) {
                            success.incrementAndGet();
                        } else {
                            failed.incrementAndGet();
                        }

                        // Think-time dinamis (semakin lama semakin agresif)
                        long elapsedSec =
                                (System.currentTimeMillis() - startTime) / 1000;

                        int dynamicSleep = Math.max(5,
                                80 - (int) elapsedSec);

                        Thread.sleep(
                                ThreadLocalRandom.current()
                                        .nextInt(dynamicSleep));

                    } catch (Exception ignored) {
                    }
                }
            });
        }

        // =========================
        // Monitoring
        // =========================
        monitor.scheduleAtFixedRate(() -> {

            int s = success.get();
            int f = failed.get();
            int remaining = train.getAvailableSeats();

            long elapsed = System.currentTimeMillis() - startTime;
            double seconds = elapsed / 1000.0;

            double throughput = s / seconds;
            double errorRate = (s + f) == 0 ? 0 :
                    (double) f / (s + f);

            String status;

            if (remaining > 200) {
                status = "NORMAL";
            }
            else if (remaining > 100) {
                status = "WARNING";
            }
            else if (remaining > 20) {
                status = "CRITICAL";
            }
            else if (remaining >= -20) {
                status = "DATA_CORRUPTION";
            }
            else {
                status = "CRASH";
            }

            System.out.println("\n------ PROGRESS REPORT ------");
            System.out.printf("Elapsed Time      : %.2f sec%n", seconds);
            System.out.println("Success Booking   : " + s);
            System.out.println("Failed Booking    : " + f);
            System.out.println("Remaining Seats   : " + remaining);
            System.out.printf("Throughput        : %.2f booking/sec%n", throughput);
            System.out.printf("Error Rate        : %.2f%%%n", errorRate * 100);
            System.out.println("SYSTEM STATUS     : " + status);
            System.out.println("------------------------------");

        }, 5, monitorInterval / 1000, TimeUnit.SECONDS);

        executor.shutdown();
        executor.awaitTermination(2, TimeUnit.MINUTES);
        monitor.shutdownNow();

        System.out.println("\n===== FINAL RESULT =====");
        System.out.println("Success Booking   : " + success.get());
        System.out.println("Remaining Seats   : " + train.getAvailableSeats());

        if (success.get() > totalSeats) {
            System.out.println("OVERBOOKING DETECTED!");
        }
    }
}
