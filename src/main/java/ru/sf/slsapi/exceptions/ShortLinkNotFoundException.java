package ru.sf.slsapi.exceptions;

public class ShortLinkNotFoundException extends RuntimeException {

    public ShortLinkNotFoundException(Long linkId) {
        super("Короткая ссылка с id=%d не найдена".formatted(linkId));
    }

}
