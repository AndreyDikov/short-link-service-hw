package ru.sf.slsapi.services.impl;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import ru.sf.slsapi.constants.Prefixes;
import ru.sf.slsapi.constants.YamlValues;
import ru.sf.slsapi.services.ShortLinkBuildService;

import java.net.URI;


@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShortLinkBuildServiceImpl implements ShortLinkBuildService {

    YamlValues yamlValues;


    @Override
    public String buildShortLink(Long linkId) {
        String shortLink = yamlValues.getLocalHostUrl() + ':' + yamlValues.getPort()
                + Prefixes.BASE + '/' + linkId;
        log.debug("Собрана короткая ссылка '{}' для id={}", shortLink, linkId);
        return shortLink;
    }


    @Override
    public Long extractLinkId(String shortLink) {
        log.debug("Извлечение id из короткой ссылки '{}'", shortLink);

        URI uri;
        try {
            uri = URI.create(shortLink);
        } catch (IllegalArgumentException ex) {
            log.warn("Некорректный формат короткой ссылки: '{}'", shortLink);
            throw new IllegalArgumentException(
                    "Некорректный формат короткой ссылки: " + shortLink
            );
        }

        String idPart = getIdPart(shortLink, uri);

        try {
            log.debug("Из короткой ссылки '{}' извлечён id={}", shortLink, idPart);
            return Long.parseLong(idPart);
        } catch (NumberFormatException ex) {
            log.warn("Некорректный идентификатор '{}' в короткой ссылке '{}'", idPart, shortLink);
            throw new IllegalArgumentException(
                    "Некорректный идентификатор ссылки в короткой ссылке: " + idPart
            );
        }
    }


    private static @NotNull String getIdPart(
            String shortLink,
            @NotNull URI uri
    ) {
        String path = uri.getPath();
        String expectedPrefix = Prefixes.BASE + "/";

        if (!path.startsWith(expectedPrefix)) {
            log.warn("Некорректный путь короткой ссылки: '{}', ожидается префикс '{}'", path, expectedPrefix);
            throw new IllegalArgumentException(
                    "Некорректный путь короткой ссылки: " + path
            );
        }

        String idPart = path.substring(expectedPrefix.length());

        if (idPart.isEmpty()) {
            log.warn("В короткой ссылке '{}' отсутствует идентификатор", shortLink);
            throw new IllegalArgumentException(
                    "В короткой ссылке отсутствует идентификатор: " + shortLink
            );
        }
        return idPart;
    }

}
