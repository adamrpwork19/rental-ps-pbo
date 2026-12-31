package com.rentalps.api.domain;

public class DurasiTidakValidException extends Exception {
    public DurasiTidakValidException(int durasi) {
        super("Durasi harus lebih dari 0 (diberikan: " + durasi + ")");
    }
}
