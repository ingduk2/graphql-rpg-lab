package com.rpg.lab.exception;

public class PrerequisiteQuestNotCompletedException extends BusinessException {
    public PrerequisiteQuestNotCompletedException(String message) {
        super(ErrorCode.PREREQUISITE_NOT_COMPLETED, message);
    }
}
