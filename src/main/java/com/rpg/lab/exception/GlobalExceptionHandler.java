package com.rpg.lab.exception;

import com.netflix.graphql.dgs.exceptions.DefaultDataFetcherExceptionHandler;
import com.netflix.graphql.types.errors.TypedGraphQLError;
import graphql.execution.DataFetcherExceptionHandlerParameters;
import graphql.execution.DataFetcherExceptionHandlerResult;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
public class GlobalExceptionHandler extends DefaultDataFetcherExceptionHandler {

    @Override
    public @NonNull CompletableFuture<DataFetcherExceptionHandlerResult> handleException(@NonNull DataFetcherExceptionHandlerParameters handlerParameters) {
        Throwable exception = handlerParameters.getException();

        if (exception instanceof EntityNotFoundException e) {
            return CompletableFuture.completedFuture(buildResult(e, ErrorCode.NOT_FOUND, handlerParameters));
        }

        if (exception instanceof PrerequisiteQuestNotCompletedException e) {
            return CompletableFuture.completedFuture(buildResult(e, ErrorCode.PREREQUISITE_NOT_COMPLETED, handlerParameters));
        }

        if (exception instanceof InsufficientGoldException e) {
            return CompletableFuture.completedFuture(buildResult(e, ErrorCode.INSUFFICIENT_GOLD, handlerParameters));
        }

        if (exception instanceof HpAlreadyFullException e) {
            return CompletableFuture.completedFuture(buildResult(e, ErrorCode.HP_ALREADY_FULL, handlerParameters));
        }

        if (exception instanceof InvalidItemOperationException e) {
            return CompletableFuture.completedFuture(buildResult(e, ErrorCode.INVALID_ITEM_OPERATION, handlerParameters));
        }
        if (exception instanceof MaxEnhanceLevelException e) {
            return CompletableFuture.completedFuture(buildResult(e, ErrorCode.MAX_ENHANCE_LEVEL, handlerParameters));
        }

        if (exception instanceof DuplicatePlayerNameException e) {
            return CompletableFuture.completedFuture(buildResult(e, ErrorCode.DUPLICATE_PLAYER_NAME, handlerParameters));
        }

        if (exception instanceof InvalidCredentialsException e) {
            return CompletableFuture.completedFuture(buildResult(e, ErrorCode.INVALID_CREDENTIALS, handlerParameters));
        }

        if (exception instanceof UnauthenticatedException e) {
            return CompletableFuture.completedFuture(buildResult(e, ErrorCode.UNAUTHENTICATED, handlerParameters));
        }

        if (exception instanceof ForbiddenException e) {
            return CompletableFuture.completedFuture(buildResult(e, ErrorCode.FORBIDDEN, handlerParameters));
        }

        if (exception instanceof AuthorizationDeniedException e) {
            return CompletableFuture.completedFuture(buildResult(e, ErrorCode.FORBIDDEN, handlerParameters));
        }

        if (exception instanceof AuthenticationCredentialsNotFoundException e) {
            return CompletableFuture.completedFuture(buildResult(e, ErrorCode.UNAUTHENTICATED, handlerParameters));
        }

        return CompletableFuture.completedFuture(buildResult(exception, ErrorCode.INTERNAL_ERROR, handlerParameters));
    }

    private DataFetcherExceptionHandlerResult buildResult(
            Throwable e,
            ErrorCode errorCode,
            DataFetcherExceptionHandlerParameters handlerParameters
    ) {
        if (errorCode == ErrorCode.INTERNAL_ERROR) {
            log.error("Unhandled exception in data fetcher: {}", handlerParameters.getPath(), e);
        } else {
            log.debug("Handled {} at {}: {}", errorCode, handlerParameters.getPath(), e.getMessage());
        }

        String message = errorCode == ErrorCode.INTERNAL_ERROR ? errorCode.getUserMessage() : e.getMessage();

        return DataFetcherExceptionHandlerResult.newResult()
                .error(TypedGraphQLError.newBuilder()
                        .message(message)
                        .errorType(errorCode.getErrorType())
                        .extensions(errorCode.toExtensions())
                        .path(handlerParameters.getPath())
                        .build()
                )
                .build();
    }
}
