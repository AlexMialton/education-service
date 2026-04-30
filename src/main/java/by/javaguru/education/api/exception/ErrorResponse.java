package by.javaguru.education.api.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.ZonedDateTime;

public record ErrorResponse(
        int status,
        String message,
        @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT) ZonedDateTime timestamp) {}
