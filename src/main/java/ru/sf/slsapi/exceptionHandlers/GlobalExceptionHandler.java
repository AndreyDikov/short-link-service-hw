package ru.sf.slsapi.exceptionHandlers;

import jakarta.validation.ConstraintViolationException;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import ru.sf.slsapi.dto.ErrorResponseDto;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.sf.slsapi.constants.ValidationMessages;
import ru.sf.slsapi.dto.ValidationErrorResponseDto;
import ru.sf.slsapi.exceptions.ShortLinkAccessDeniedException;
import ru.sf.slsapi.exceptions.ShortLinkClicksLimitExceededException;
import ru.sf.slsapi.exceptions.ShortLinkExpiredException;
import ru.sf.slsapi.exceptions.ShortLinkNotFoundException;

import java.util.List;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ValidationErrorResponseDto handleMethodArgumentNotValid(
            @NotNull MethodArgumentNotValidException exception
    ) {
        List<ValidationErrorResponseDto.ValidationError> errors = exception
                .getBindingResult()
                .getFieldErrors()
                .stream()
                .map(GlobalExceptionHandler::mapFieldError)
                .toList();

        return new ValidationErrorResponseDto(
                ValidationMessages.INPUT_VALIDATION_ERROR,
                errors
        );
    }


    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ConstraintViolationException.class)
    public ValidationErrorResponseDto handleConstraintViolation(
            @NotNull ConstraintViolationException exception
    ) {
        List<ValidationErrorResponseDto.ValidationError> errors = exception
                .getConstraintViolations()
                .stream()
                .map(violation -> new ValidationErrorResponseDto
                                .ValidationError(
                                violation.getPropertyPath().toString(),
                                violation.getMessage()
                        )
                )
                .toList();

        return new ValidationErrorResponseDto(
                ValidationMessages.INPUT_VALIDATION_ERROR,
                errors
        );
    }


    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler({
            ShortLinkNotFoundException.class,
            ShortLinkExpiredException.class,
            ShortLinkClicksLimitExceededException.class,
            ShortLinkAccessDeniedException.class
    })
    public ErrorResponseDto handleShortLinkExceptions(
            @NotNull RuntimeException exception
    ) {
        return new ErrorResponseDto(exception.getMessage());
    }


    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ErrorResponseDto handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception
    ) {
        return new ErrorResponseDto(ValidationMessages.INVALID_BODY_REQUEST_FORMAT);
    }


    private static @NotNull ValidationErrorResponseDto.ValidationError mapFieldError(
            @NotNull FieldError fieldError
    ) {
        return new ValidationErrorResponseDto.ValidationError(
                fieldError.getField(),
                fieldError.getDefaultMessage()
        );
    }

}
