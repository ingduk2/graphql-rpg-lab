package com.rpg.lab.exception;

public class UnauthenticatedException extends BusinessException {
    public UnauthenticatedException(String message) {
        super(ErrorCode.UNAUTHENTICATED, message);
    }
}
