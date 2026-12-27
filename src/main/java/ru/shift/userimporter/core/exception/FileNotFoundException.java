package ru.shift.userimporter.core.exception;

public class FileNotFoundException extends RuntimeException {
    public FileNotFoundException(long id) {
        super("File " + id + " not found");
    }
}
