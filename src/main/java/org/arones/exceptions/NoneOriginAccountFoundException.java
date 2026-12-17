package org.arones.exceptions;

public class NoneOriginAccountFoundException extends RuntimeException {
    public NoneOriginAccountFoundException(String message) {
        super(message);
    }

    public NoneOriginAccountFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
