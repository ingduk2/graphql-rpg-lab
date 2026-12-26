package com.rpg.lab.exception;

import com.netflix.graphql.types.errors.ErrorType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    NOT_FOUND("요청한 대상을 찾을 수 없습니다.", ErrorType.NOT_FOUND),
    BAD_REQUEST("잘못된 요청입니다.", ErrorType.BAD_REQUEST),
    INTERNAL_ERROR("서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요.", ErrorType.INTERNAL),

    // 요청은 맞는데 지금 상태에선 할 수 없음
    PREREQUISITE_NOT_COMPLETED("선행 퀘스트를 먼저 완료해야 합니다.", ErrorType.FAILED_PRECONDITION),
    INSUFFICIENT_GOLD("골드가 부족합니다.", ErrorType.FAILED_PRECONDITION),
    HP_ALREADY_FULL("이미 체력이 가득 찼습니다.", ErrorType.FAILED_PRECONDITION),
    MAX_ENHANCE_LEVEL("이미 최대 강화 단계입니다.", ErrorType.FAILED_PRECONDITION),

    // 요청 자체가 잘못됨
    INVALID_ITEM_OPERATION("이 아이템에는 사용할 수 없는 동작입니다.", ErrorType.BAD_REQUEST),
    DUPLICATE_PLAYER_NAME("이미 사용 중인 이름입니다.", ErrorType.BAD_REQUEST),
    QUERY_TOO_DEEP("요청이 너무 깊게 중첩되어 있습니다.", ErrorType.BAD_REQUEST),
    QUERY_TOO_COMPLEX("요청이 너무 복잡합니다.", ErrorType.BAD_REQUEST),
    INVALID_INPUT("입력값이 올바르지 않습니다.", ErrorType.BAD_REQUEST),

    // 인증/인가
    UNAUTHENTICATED("로그인이 필요합니다.", ErrorType.UNAUTHENTICATED),
    INVALID_CREDENTIALS("이름 또는 비밀번호가 올바르지 않습니다.", ErrorType.UNAUTHENTICATED),
    FORBIDDEN("권한이 없습니다.", ErrorType.PERMISSION_DENIED);

    private final String userMessage;
    private final ErrorType errorType;

    public Map<String, Object> toExtensions() {
        return Map.of(
                "errorCode", this.name(),
                "userMessage", userMessage
        );
    }
}
