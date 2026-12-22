package com.rpg.lab.exception;

public class MaxEnhanceLevelException extends BusinessException {
    public MaxEnhanceLevelException(String message) {
        super(ErrorCode.MAX_ENHANCE_LEVEL, message);
    }
}
