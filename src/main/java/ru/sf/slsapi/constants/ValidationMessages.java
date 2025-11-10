package ru.sf.slsapi.constants;

import lombok.NoArgsConstructor;


@NoArgsConstructor
public final class ValidationMessages {

    public static final String INPUT_VALIDATION_ERROR = "Ошибка валидации входных данных";
    public static final String NOT_BLANK_ORIGINAL_LINK = "Оригинальная ссылка не может быть пустой";
    public static final String URL_ORIGINAL_LINK = "Оригинальная ссылка должна быть валидным URL (начинаться с http:// или https://)";
    public static final String NOT_NULL_USER_UUID = "Идентификатор пользователя не может быть пустым";
    public static final String POSITIVE_CLICKS_COUNTER = "Число доступных переходов должно быть положительным";
    public static final String FUTURE_DATE_OF_DEATH = "Дата истечения ссылки должна быть в будущем моменте времени";
    public static final String MIN_LINK_ID = "Идентификатор ссылки должен быть положительным";
    public static final String NOT_BLANK_SHORT_LINK = "Короткая ссылка не может быть пустой";
    public static final String URL_SHORT_LINK = "Короткая ссылка должна быть валидным URL (начинаться с http:// или https://)";
    public static final String INVALID_BODY_REQUEST_FORMAT = "Тело запроса имеет неверный формат";

}
