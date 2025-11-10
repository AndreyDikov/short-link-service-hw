package ru.sf.slsapi.exceptions;

public class ShortLinkClicksLimitExceededException extends RuntimeException {

    public ShortLinkClicksLimitExceededException(Long linkId) {
        super("Лимит переходов по короткой ссылке с id=%d исчерпан".formatted(linkId));
    }

}
