package com.supreme.library_api.exception;

import com.supreme.library_api.models.ErrorResponse;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter
        .HttpMessageNotReadableException;
import org.springframework.web.method.annotation
        .MethodArgumentTypeMismatchException;

import java.util.Map;

@ControllerAdvice
//@RestControllerAdvise = @ControllerAdvise + @ResponseBody
public class GlobalExceptionHandler {

    // TODO: Handle BookNotFoundException

    // TODO: Handle BookUnavailableException

    // TODO: Handle InvalidReturnException

    // TODO: Handle IllegalArgumentException

    // TODO: Handle HttpMessageNotReadableException

    // TODO: Handle MethodArgumentTypeMismatchException

    @ExceptionHandler(BookNotFoundException.class)
    ResponseEntity<ErrorResponse> handleBookNotFoundException(BookNotFoundException e) {
        ErrorResponse er = new ErrorResponse(e.getMessage());
        return new ResponseEntity<>(er, HttpStatusCode.valueOf(404));
    }
    @ExceptionHandler(BookUnavailableException.class)
    ResponseEntity<ErrorResponse> handleBookUnavilableException(BookUnavailableException e) {
        return new ResponseEntity<>(
                new ErrorResponse(e.getMessage())
                , HttpStatusCode.valueOf(409));
    }
    @ExceptionHandler(InvalidReturnException.class)
    ResponseEntity<ErrorResponse> handleInvalidReturnException(InvalidReturnException e) {
        return new ResponseEntity<>(
                new ErrorResponse(e.getMessage())
                , HttpStatusCode.valueOf(409)
        );
    }
    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException e) {
        return new ResponseEntity<>(
                new ErrorResponse(e.getMessage())
                , HttpStatusCode.valueOf(400)
        );
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        return new ResponseEntity<>(
                new ErrorResponse(e.getMessage())
                , HttpStatusCode.valueOf(400)
        );
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        return new ResponseEntity<>(
                new ErrorResponse(e.getMessage())
                , HttpStatusCode.valueOf(400)
        );
    }
}