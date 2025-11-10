package ru.sf.slsapi.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.URL;
import ru.sf.slsapi.constants.ValidationMessages;

import java.time.Instant;
import java.util.UUID;


public record CreateShortLinkRequestDto(

        @URL(message = ValidationMessages.URL_ORIGINAL_LINK)
        @NotBlank(message = ValidationMessages.NOT_BLANK_ORIGINAL_LINK)
        String originalLink,

        @NotNull(message = ValidationMessages.NOT_NULL_USER_UUID)
        UUID userUuid,

        @Positive(message = ValidationMessages.POSITIVE_CLICKS_COUNTER)
        Long clicksCounter,

        @Future(message = ValidationMessages.FUTURE_DATE_OF_DEATH)
        Instant dateOfDeath

) { }
