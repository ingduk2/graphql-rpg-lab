package com.rpg.lab.exception;

public class HpAlreadyFullException extends BusinessException {
    public HpAlreadyFullException(String message) {
        super(ErrorCode.HP_ALREADY_FULL, message);
    }
}
