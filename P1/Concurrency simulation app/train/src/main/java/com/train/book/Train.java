package com.train.book;

public class Train {

    private int availableSeats;

    public Train(int seats) {
        this.availableSeats = seats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void decrementSeat() {
        availableSeats--;   // sengaja tidak thread-safe
    }
}
