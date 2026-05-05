package by.javaguru.education.usecases.dto;

import by.javaguru.education.usecases.util.Periodic;
import by.javaguru.education.usecases.util.Sequencable;
import by.javaguru.education.usecases.util.ValidationConstants;
import by.javaguru.education.validation.DateBottomLimitValidation;
import by.javaguru.education.validation.DateUpperLimitFromNowValidation;
import by.javaguru.education.validation.PeriodToAfterOrEqualToPeriodFromValidation;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import lombok.Builder;
import org.hibernate.validator.constraints.Length;

@PeriodToAfterOrEqualToPeriodFromValidation
@Builder
public record CourseRequestDto(
        @NotNull(message = "Sequence number must not be null") @Min(value = 1, message = "Sequence number must not be less than 1") @Max(value = 5, message = "Sequence number must not be more than 5") @Schema(defaultValue = "1", description = "Sequence number")
        Integer sequenceNumber,

        @PastOrPresent(message = "Date is in the future") @DateBottomLimitValidation(value = "1970-01-01")
        @NotNull(message = "Course period start must not be null") @Schema(defaultValue = "2020-01-01", description = "Course period from")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate periodFrom,

        @DateUpperLimitFromNowValidation(value = 2L)
        @Schema(defaultValue = "2020-05-01", description = "Course period to")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate periodTo,

        @NotNull(message = "Must be specified") @Schema(defaultValue = "false", description = "Is course up to now")
        Boolean presentTime,

        @NotNull(message = "School name must not be null") @Pattern(regexp = ValidationConstants.REGEXP_VALIDATE_SIXTH_PAGE_TEXT_FIELDS, message = "Invalid school name") @Length(max = 40, message = "School name is too long, the max number of symbols is 40") @Schema(defaultValue = "School Name", description = "School Name")
        String school,

        @NotNull(message = "Course name must not be null") @Pattern(regexp = ValidationConstants.REGEXP_VALIDATE_SIXTH_PAGE_TEXT_FIELDS, message = "Invalid course name") @Length(max = 40, message = "Course name is too long, the max number of symbols is 40") @Schema(defaultValue = "Course Name", description = "Course Name")
        String courseName,

        @Pattern(regexp = ValidationConstants.REGEXP_VALIDATE_SIXTH_PAGE_TEXT_FIELDS, message = "Invalid description") @Length(max = 130, message = "Description is too long, the max number of symbols is 130") @Schema(defaultValue = "Description", description = "Course description")
        String description,

        @Length(max = 255, message = "Certificate URL is too long, the max number of symbols is 255") @Schema(defaultValue = "http://example.com/link", description = "Certificate URL")
        String certificateUrl)
        implements Sequencable, Periodic<LocalDate> {}
