package ru.sf.slsapi.constants;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;


@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum ShortLinkStatus {

    AVAILABLE("Ссылка доступна"),
    EXPIRED("Ссылка недоступна, причина: истёк срок действия"),
    CLICKS_LIMIT_EXCEEDED("Ссылка недоступна, причина: исчерпан лимит переходов");

    String value;

}
