package com.rpg.lab.exception;

public class DuplicatePlayerNameException extends BusinessException {
    public DuplicatePlayerNameException(String message) {
        super(ErrorCode.DUPLICATE_PLAYER_NAME, message);
    }
}
