package com.rpg.lab.exception;

public class InvalidItemOperationException extends BusinessException {
    public InvalidItemOperationException(String message) {
        super(ErrorCode.INVALID_ITEM_OPERATION, message);
    }
}
