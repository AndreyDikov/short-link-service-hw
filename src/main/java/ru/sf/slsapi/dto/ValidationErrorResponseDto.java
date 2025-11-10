package ru.sf.slsapi.dto;

import java.util.List;


public record ValidationErrorResponseDto(
        String message,
        List<ValidationError> errors
) {

    public record ValidationError(
            String field,
            String message
    ) { }

}
