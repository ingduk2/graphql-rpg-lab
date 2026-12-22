package com.rpg.lab.exception;

public class InsufficientGoldException extends BusinessException {
    public InsufficientGoldException(String message) {
        super(ErrorCode.INSUFFICIENT_GOLD, message);
    }
}
