package com.rpg.lab.exception;

public class EntityNotFoundException extends BusinessException {
    public EntityNotFoundException(String message) {
        super(ErrorCode.NOT_FOUND, message);
    }
}
