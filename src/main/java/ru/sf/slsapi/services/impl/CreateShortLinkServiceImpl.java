package ru.sf.slsapi.services.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.sf.slsapi.constants.YamlValues;
import ru.sf.slsapi.domains.ShortLinkToCreate;
import ru.sf.slsapi.entities.ShortLink;
import ru.sf.slsapi.mappers.ShortLinkToCreateMapper;
import ru.sf.slsapi.repositories.ShortLinkRepository;
import ru.sf.slsapi.services.CreateShortLinkService;

import java.util.Optional;


@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CreateShortLinkServiceImpl implements CreateShortLinkService {

    ShortLinkRepository shortLinkRepository;

    ShortLinkToCreateMapper shortLinkToCreateMapper;

    YamlValues yamlValues;


    @Override
    @Transactional
    public Long createShortLink(@NotNull ShortLinkToCreate shortLinkToCreate) {
        log.info("Создание/обновление короткой ссылки для пользователя userUuid={} и originalLink={}",
                shortLinkToCreate.getUserUuid(), shortLinkToCreate.getOriginalLink());

        shortLinkToCreate.setDefaultYamlValues(yamlValues);
        log.debug("После применения значений по умолчанию: clicksCounter={}, dateOfDeath={}",
                shortLinkToCreate.getClicksCounter(), shortLinkToCreate.getDateOfDeath());

        Optional<ShortLink> optional = shortLinkRepository.findByUserUuidAndOriginalLinkForUpdate(
                shortLinkToCreate.getUserUuid(),
                shortLinkToCreate.getOriginalLink()
        );

        ShortLink shortLink = optional.orElseGet(() -> {
            ShortLink newShortLink = shortLinkToCreateMapper.toEntity(shortLinkToCreate);
            ShortLink saved = shortLinkRepository.save(newShortLink);
            log.info("Создана новая запись короткой ссылки id={} для пользователя userUuid={}",
                    saved.getId(), shortLinkToCreate.getUserUuid());
            return saved;
        });

        if (!shortLink.getClicksCounter().equals(shortLinkToCreate.getClicksCounter())) {
            shortLink.setClicksCounter(shortLinkToCreate.getClicksCounter());
            log.debug("Обновление счётчика кликов для ссылки id={} с {} на {}",
                    shortLink.getId(), shortLink.getClicksCounter(), shortLinkToCreate.getClicksCounter());
        }
        if (!shortLink.getDateOfDeath().equals(shortLinkToCreate.getDateOfDeath())) {
            shortLink.setDateOfDeath(shortLinkToCreate.getDateOfDeath());
            log.debug("Обновление срока жизни для ссылки id={} с {} на {}",
                    shortLink.getId(), shortLink.getDateOfDeath(), shortLinkToCreate.getDateOfDeath());
        }

        Long id = shortLink.getId();
        log.info("Результат createShortLink: id={}", id);
        return id;
    }

}
