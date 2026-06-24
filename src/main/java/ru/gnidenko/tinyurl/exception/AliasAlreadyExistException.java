package ru.gnidenko.tinyurl.exception;

public class AliasAlreadyExistException extends RuntimeException {
    public AliasAlreadyExistException(String message) {
        super(message);
    }
}
