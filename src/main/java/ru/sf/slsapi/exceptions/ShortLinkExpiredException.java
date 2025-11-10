package ru.sf.slsapi.exceptions;

public class ShortLinkExpiredException extends RuntimeException {

    public ShortLinkExpiredException(Long linkId) {
        super("Срок действия короткой ссылки с id=%d истёк".formatted(linkId));
    }

}
