package by.javaguru.education.api.exception;

import by.javaguru.education.api.exception.accounting.AccountingBadRequestException;
import by.javaguru.education.api.exception.accounting.AccountingNotFoundException;
import by.javaguru.education.api.exception.accounting.AccountingServerException;
import by.javaguru.education.api.exception.profiler.ProfilerBadRequestException;
import by.javaguru.education.api.exception.profiler.ProfilerNotFoundException;
import by.javaguru.education.api.exception.profiler.ProfilerServerException;
import by.javaguru.education.api.exception.resources.ResourcesBadRequestException;
import by.javaguru.education.api.exception.resources.ResourcesNotFoundException;
import by.javaguru.education.api.exception.resources.ResourcesServerException;
import jakarta.validation.ConstraintViolationException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static final String EUROPE_MINSK = "Europe/Minsk";

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        String message = "Malformed JSON request";
        log.error("JSON parsing failed: {}", ex.getMostSpecificCause().getMessage());

        Throwable cause = ex.getMostSpecificCause();

        // Special case: handle wrong enum-status input
        if (cause.getMessage() != null
                && cause.getMessage().contains("not one of the values accepted for Enum class")) {
            String fullMessage = cause.getMessage();
            if (fullMessage.contains(": [")) {
                String allowedValues = fullMessage.substring(fullMessage.lastIndexOf(": [") + 2);
                allowedValues = allowedValues.split("\n")[0];
                message = "Invalid status. Allowed values are: " + allowedValues;
            }
        }

        return new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                message,
                ZonedDateTime.now().withZoneSameInstant(ZoneId.of(EUROPE_MINSK)));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public ErrorResponse handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException exception) {
        return new ErrorResponse(
                HttpStatus.METHOD_NOT_ALLOWED.value(),
                exception.getMessage(),
                ZonedDateTime.now().withZoneSameInstant(ZoneId.of(EUROPE_MINSK)));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleConstraintViolationException(ConstraintViolationException exception) {
        Map<String, String> errors = new HashMap<>();
        exception.getConstraintViolations().forEach(constraintViolation -> constraintViolation
                .getPropertyPath()
                .forEach(error -> errors.put(constraintViolation.getMessage(), error.getName())));
        return new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                errors.toString(),
                ZonedDateTime.now().withZoneSameInstant(ZoneId.of(EUROPE_MINSK)));
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ErrorResponse handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        var message = Optional.of(ex.getBindingResult().getAllErrors().stream()
                        .map(DefaultMessageSourceResolvable::getDefaultMessage)
                        .collect(Collectors.joining(", ")))
                .orElse("Validation failed");

        return new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                message,
                ZonedDateTime.now().withZoneSameInstant(ZoneId.of(EUROPE_MINSK)));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ErrorResponse handleDataIntegrityViolationException(DataIntegrityViolationException exception) {
        log.error("Database integrity violation: {}", exception.getMessage());
        return new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                exception.getMessage(),
                ZonedDateTime.now().withZoneSameInstant(ZoneId.of(EUROPE_MINSK)));
    }

    // --- EDUCATION SERVICE GROUP ---

    @ExceptionHandler(EducationRequestNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleEducationRequestNotFoundException(EducationRequestNotFoundException exception) {
        log.error("Education Request not found: {}", exception.getMessage());
        return new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                exception.getMessage(),
                ZonedDateTime.now().withZoneSameInstant(ZoneId.of(EUROPE_MINSK)));
    }

    // --- ACCOUNTING SERVICE GROUP ---

    @ExceptionHandler(AccountingBadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleAccountingBadRequestException(AccountingBadRequestException ex) {
        log.warn("Invalid accounting request: {}", ex.getMessage());
        return createResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(AccountingNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleAccountingNotFoundException(AccountingNotFoundException ex) {
        log.warn("Accounting resource missing: {}", ex.getMessage());
        return createResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(AccountingServerException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorResponse handleAccountingServerException(AccountingServerException ex) {
        log.error("Accounting Server Error: {}", ex.getMessage());
        return createResponse(HttpStatus.SERVICE_UNAVAILABLE, "Accounting service is temporarily down");
    }

    // --- RESOURCES SERVICE GROUP ---

    @ExceptionHandler(ResourcesBadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleResourcesBadRequestException(ResourcesBadRequestException ex) {
        log.warn("Invalid resources request: {}", ex.getMessage());
        return createResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ResourcesNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleResourcesNotFoundException(ResourcesNotFoundException ex) {
        log.warn("Resources resource missing: {}", ex.getMessage());
        return createResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ResourcesServerException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorResponse handleResourcesServerException(ResourcesServerException ex) {
        log.error("Resources Server Error: {}", ex.getMessage());
        return createResponse(HttpStatus.SERVICE_UNAVAILABLE, "Resources service is temporarily down");
    }

    // --- PROFILER SERVICE GROUP ---

    @ExceptionHandler(ProfilerBadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleProfilerBadRequestException(ProfilerBadRequestException ex) {
        log.warn("Invalid profiler request: {}", ex.getMessage());
        return createResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ProfilerNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleProfilerNotFoundException(ProfilerNotFoundException ex) {
        log.warn("Profiler resource missing: {}", ex.getMessage());
        return createResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ProfilerServerException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorResponse handleProfilerServerException(ProfilerServerException ex) {
        log.error("Profiler Server Error: {}", ex.getMessage());
        return createResponse(HttpStatus.SERVICE_UNAVAILABLE, "Profiler service is temporarily down");
    }

    private ErrorResponse createResponse(HttpStatus status, String message) {
        return new ErrorResponse(status.value(), message, ZonedDateTime.now(ZoneId.of(EUROPE_MINSK)));
    }
}
