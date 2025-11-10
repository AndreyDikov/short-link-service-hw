package ru.sf.slsapi.services.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.sf.slsapi.domains.ShortLinkToFollow;
import ru.sf.slsapi.entities.ShortLink;
import ru.sf.slsapi.exceptions.ShortLinkClicksLimitExceededException;
import ru.sf.slsapi.exceptions.ShortLinkExpiredException;
import ru.sf.slsapi.exceptions.ShortLinkNotFoundException;
import ru.sf.slsapi.mappers.ShortLinkToFollowMapper;
import ru.sf.slsapi.repositories.ShortLinkRepository;
import ru.sf.slsapi.services.LinkFollowService;

import java.time.Instant;
import java.util.Optional;


@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LinkFollowServiceImpl implements LinkFollowService {

    ShortLinkRepository shortLinkRepository;

    ShortLinkToFollowMapper shortLinkToFollowMapper;


    @Override
    @Transactional(noRollbackFor = {
            ShortLinkExpiredException.class,
            ShortLinkClicksLimitExceededException.class
    })
    public String getOriginalLink(Long linkId) {
        log.info("Переход по короткой ссылке id={}", linkId);

        ShortLink entity = shortLinkRepository.findByIdForUpdate(linkId)
                .orElseThrow(() -> {
                    log.warn("Короткая ссылка id={} не найдена при попытке перехода", linkId);
                    return new ShortLinkNotFoundException(linkId);
                });

        Long clicksCounter = entity.getClicksCounter();
        if (clicksCounter <= 0L) {
            log.info("Лимит переходов по короткой ссылке id={} исчерпан (clicksCounter={}), запись будет удалена",
                    linkId, clicksCounter);
            shortLinkRepository.deleteById(linkId);
            throw new ShortLinkClicksLimitExceededException(linkId);
        }
        entity.setClicksCounter(clicksCounter - 1);
        log.debug("Для ссылки id={} уменьшен счётчик кликов: {} -> {}",
                linkId, clicksCounter, entity.getClicksCounter());

        ShortLinkToFollow domain = shortLinkToFollowMapper.toDomain(entity);

        if (!domain.getDateOfDeath().isAfter(Instant.now())) {
            log.info("Срок действия короткой ссылки id={} истёк (dateOfDeath={}), запись будет удалена",
                    linkId, entity.getDateOfDeath());
            shortLinkRepository.deleteById(linkId);
            throw new ShortLinkExpiredException(linkId);
        }

        log.info("Переход по короткой ссылке id={} будет осуществлён на URL={}",
                linkId, domain.getOriginalLink());
        return domain.getOriginalLink();
    }

}
