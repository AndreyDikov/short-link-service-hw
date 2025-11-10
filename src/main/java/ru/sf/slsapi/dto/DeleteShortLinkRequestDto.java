package ru.sf.slsapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.URL;
import ru.sf.slsapi.constants.ValidationMessages;

import java.util.UUID;


public record DeleteShortLinkRequestDto(

        @URL(message = ValidationMessages.URL_SHORT_LINK)
        @NotBlank(message = ValidationMessages.NOT_BLANK_SHORT_LINK)
        String shortLink,

        @NotNull(message = ValidationMessages.NOT_NULL_USER_UUID)
        UUID userUuid

) { }
