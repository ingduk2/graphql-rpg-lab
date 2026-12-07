package com.rpg.lab.exception;

public class DuplicatePlayerNameException extends RuntimeException {
    public DuplicatePlayerNameException(String message) {
        super(message);
    }
}
