package ru.sf.slsapi.dto;

public record UserShortLinkResponseDto(
        String shortLink,
        String status
) { }
