
package com.example.demo.exception;

import com.example.demo.dto.response.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.ErrorResponseException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    GlobalExceptionHandler.class
            );

    // ==========================================
    // RESOURCE NOT FOUND
    // ==========================================

    @ExceptionHandler({
            AccountNotFoundException.class,
            CustomerNotFoundException.class
    })
    public ResponseEntity<ErrorResponse> handleNotFound(
            BankingException exception,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request,
                null
        );
    }

    // ==========================================
    // RESOURCE CONFLICT
    // ==========================================

    @ExceptionHandler({
            DuplicateCustomerException.class,
            DuplicateTransactionException.class,
            InactiveAccountException.class
    })
    public ResponseEntity<ErrorResponse> handleConflict(
            BankingException exception,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request,
                null
        );
    }

    // ==========================================
    // INSUFFICIENT BALANCE
    // ==========================================

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientBalance(
            InsufficientBalanceException exception,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.valueOf(422),
                exception.getMessage(),
                request,
                null
        );
    }

    // ==========================================
    // BANKING AND INVALID TRANSACTION ERRORS
    // ==========================================

    @ExceptionHandler(BankingException.class)
    public ResponseEntity<ErrorResponse> handleBankingException(
            BankingException exception,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                request,
                null
        );
    }

    // ==========================================
    // DTO VALIDATION ERRORS
    // ==========================================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {

        Map<String, String> validationErrors =
                new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        validationErrors.putIfAbsent(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        exception.getBindingResult()
                .getGlobalErrors()
                .forEach(error ->
                        validationErrors.putIfAbsent(
                                error.getObjectName(),
                                error.getDefaultMessage()
                        )
                );

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Request validation failed",
                request,
                validationErrors
        );
    }

    // ==========================================
    // CONSTRAINT VALIDATION ERRORS
    // ==========================================

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException exception,
            HttpServletRequest request) {

        Map<String, String> validationErrors =
                new LinkedHashMap<>();

        exception.getConstraintViolations()
                .forEach(violation ->
                        validationErrors.put(
                                violation.getPropertyPath().toString(),
                                violation.getMessage()
                        )
                );

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Constraint validation failed",
                request,
                validationErrors
        );
    }

    // ==========================================
    // INVALID JSON REQUEST
    // ==========================================

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(
            HttpMessageNotReadableException exception,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid or malformed JSON request",
                request,
                null
        );
    }

    // ==========================================
    // INVALID REQUEST PARAMETER TYPE
    // ==========================================

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid value for parameter: "
                        + exception.getName(),
                request,
                null
        );
    }

    // ==========================================
    // MISSING REQUEST PARAMETER
    // ==========================================

    @ExceptionHandler(
            MissingServletRequestParameterException.class
    )
    public ResponseEntity<ErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException exception,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Missing required parameter: "
                        + exception.getParameterName(),
                request,
                null
        );
    }

    // ==========================================
    // METHOD VALIDATION ERRORS
    // ==========================================

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleMethodValidation(
            HandlerMethodValidationException exception,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.valueOf(
                exception.getStatusCode().value()
        );

        return buildErrorResponse(
                status,
                status.is5xxServerError()
                        ? "An unexpected server error occurred"
                        : "Request validation failed",
                request,
                null
        );
    }

    // ==========================================
    // INVALID ARGUMENTS (INCLUDING BATCH REQUESTS)
    // ==========================================

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException exception,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                request,
                null
        );
    }

    // ==========================================
    // TRANSACTION EXECUTOR OVERLOAD
    // ==========================================

    @ExceptionHandler(RejectedExecutionException.class)
    public ResponseEntity<ErrorResponse> handleExecutorRejection(
            RejectedExecutionException exception,
            HttpServletRequest request) {

        logger.warn("Transaction executor is busy");

        return buildErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Transaction executor is busy. Please try again later.",
                request,
                null
        );
    }

    // ==========================================
    // ASYNCHRONOUS TRANSACTION EXCEPTIONS
    // ==========================================

    @ExceptionHandler({
            CompletionException.class,
            ExecutionException.class
    })
    public ResponseEntity<ErrorResponse> handleAsyncException(
            Exception exception,
            HttpServletRequest request) {

        Throwable cause = exception;

        while ((cause instanceof CompletionException
                || cause instanceof ExecutionException)
                && cause.getCause() != null) {

            cause = cause.getCause();
        }

        if (cause instanceof AccountNotFoundException
                || cause instanceof CustomerNotFoundException) {

            return handleNotFound(
                    (BankingException) cause,
                    request
            );
        }

        if (cause instanceof DuplicateCustomerException
                || cause instanceof DuplicateTransactionException
                || cause instanceof InactiveAccountException) {

            return handleConflict(
                    (BankingException) cause,
                    request
            );
        }

        if (cause instanceof InsufficientBalanceException ex) {
            return handleInsufficientBalance(ex, request);
        }

        if (cause instanceof BankingException ex) {
            return handleBankingException(ex, request);
        }

        if (cause instanceof ConstraintViolationException ex) {
            return handleConstraintViolation(ex, request);
        }

        if (cause instanceof IllegalArgumentException ex) {
            return handleIllegalArgument(ex, request);
        }

        if (cause instanceof RejectedExecutionException ex) {
            return handleExecutorRejection(ex, request);
        }

        if (cause instanceof Exception ex) {
            return handleUnexpectedException(ex, request);
        }

        return handleUnexpectedException(exception, request);
    }

    // ==========================================
    // SPRING HTTP EXCEPTIONS
    // ==========================================

    @ExceptionHandler(ErrorResponseException.class)
    public ResponseEntity<ErrorResponse> handleSpringHttpException(
            ErrorResponseException exception,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.resolve(
                exception.getStatusCode().value()
        );

        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return buildErrorResponse(
                status,
                status.getReasonPhrase(),
                request,
                null
        );
    }

    // ==========================================
    // UNEXPECTED SERVER ERRORS
    // ==========================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
            Exception exception,
            HttpServletRequest request) {

        if (exception instanceof
                org.springframework.web.ErrorResponse springError) {

            HttpStatus status = HttpStatus.resolve(
                    springError.getStatusCode().value()
            );

            if (status != null && status.is4xxClientError()) {
                return buildErrorResponse(
                        status,
                        status.getReasonPhrase(),
                        request,
                        null
                );
            }
        }

        logger.error(
                "Unexpected error while processing request: {}",
                request.getRequestURI(),
                exception
        );

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected server error occurred",
                request,
                null
        );
    }

    // ==========================================
    // COMMON ERROR RESPONSE BUILDER
    // ==========================================

    private ResponseEntity<ErrorResponse> buildErrorResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, String> validationErrors) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                validationErrors
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }
}
