package com.bedmaster.module.common.exceptions;


import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

// Import your custom exceptions here
// import com.bedmaster.module.module_2.exception.*;

@Hidden
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ✅ 404 – Resource Not Found (Unified)
    @ExceptionHandler({
            FacilityNotFoundException.class,
            UnitNotFoundException.class,
            RoomNotFoundException.class,
            BedNotFoundException.class,
            NotFoundException.class
    })
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(RuntimeException ex) {
        return new ErrorResponse(
                "NOT_FOUND",
                ex.getMessage()
        );
    }

    // ✅ 400 – Bad Request / Invalid State / Invalid Status
    @ExceptionHandler({
            InvalidStatusTransitionException.class,
            IllegalStateException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleBadRequest(RuntimeException ex) {
        String code = (ex instanceof InvalidStatusTransitionException) ? "INVALID_STATUS" : "BAD_REQUEST";
        return new ErrorResponse(
                code,
                ex.getMessage()
        );
    }

    // ✅ 400 – Validation Errors (@Valid failures)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidationErrors(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + " : " + error.getDefaultMessage())
                .collect(Collectors.toList());

        return new ErrorResponse(
                "VALIDATION_FAILED",
                errors
        );
    }

    // ✅ 500 – Fallback (unexpected errors)
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleGenericException(Exception ex) {
        return new ErrorResponse(
                "INTERNAL_SERVER_ERROR",
                "An unexpected error occurred: " + ex.getMessage()
        );
    }
}