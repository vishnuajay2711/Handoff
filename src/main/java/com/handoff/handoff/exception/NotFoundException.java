package com.handoff.handoff.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }   // pass the message up
}