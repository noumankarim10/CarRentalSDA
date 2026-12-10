package com.driveeasy.crfms.exception;

/** A business-rule or input violation -> HTTP 400. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
