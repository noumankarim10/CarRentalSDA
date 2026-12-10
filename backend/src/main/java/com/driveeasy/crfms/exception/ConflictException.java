package com.driveeasy.crfms.exception;

/** State conflict such as a double booking or a duplicate -> HTTP 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
