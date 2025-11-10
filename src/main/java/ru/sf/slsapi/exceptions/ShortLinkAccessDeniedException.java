package ru.sf.slsapi.exceptions;

import java.util.UUID;

public class ShortLinkAccessDeniedException extends RuntimeException {

    public ShortLinkAccessDeniedException(Long linkId, UUID userUuid) {
        super("Пользователь с id=%s не найден или не имеет прав на удаление короткой ссылки с id=%d"
                .formatted(userUuid, linkId));
    }

}
