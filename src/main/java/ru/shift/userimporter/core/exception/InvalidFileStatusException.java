package ru.shift.userimporter.core.exception;

public class InvalidFileStatusException extends RuntimeException {
    public InvalidFileStatusException(long id, String status) {
        super("File with id: " + id + " cant be processed. Current status: " + status);
    }
}
