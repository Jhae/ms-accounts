package org.arones.exceptions;

public class NotEnoughBalanceForDebiting extends RuntimeException {

    public NotEnoughBalanceForDebiting(String message) {
        super(message);
    }

    public NotEnoughBalanceForDebiting(String message, Throwable cause) {
        super(message, cause);
    }
}
