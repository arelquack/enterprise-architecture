package com.train.book;

import java.util.concurrent.ThreadLocalRandom;

public class BookingService {

    private Train train;

    public BookingService(Train train) {
        this.train = train;
    }

    public boolean bookSeat() {

        if (train.getAvailableSeats() > 0) {

            // Perbesar peluang race condition
            try {
                Thread.sleep(ThreadLocalRandom.current().nextInt(1, 5));
            } catch (InterruptedException ignored) {}

            train.decrementSeat();
            return true;
        }

        return false;
    }
}
