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
        ErrorCode errorCode = resolveErrorCode(exception);
        return CompletableFuture.completedFuture(buildResult(exception, errorCode, handlerParameters));
    }

    private ErrorCode resolveErrorCode(Throwable exception) {
        if (exception instanceof BusinessException e) {
            return e.getErrorCode();
        }
        if (exception instanceof AuthorizationDeniedException) {
            return ErrorCode.FORBIDDEN;
        }
        if (exception instanceof AuthenticationCredentialsNotFoundException) {
            return ErrorCode.UNAUTHENTICATED;
        }
        return ErrorCode.INTERNAL_ERROR;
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
