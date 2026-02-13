package com.train.book;

import java.util.concurrent.locks.ReentrantLock;

public class SafeBookingService {

    private final Train train;
    private final ReentrantLock lock = new ReentrantLock();

    public SafeBookingService(Train train) {
        this.train = train;
    }

    public boolean bookSeat() {
        lock.lock();
        try {
            if (train.getAvailableSeats() > 0) {
                train.decrementSeat();
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }
}
