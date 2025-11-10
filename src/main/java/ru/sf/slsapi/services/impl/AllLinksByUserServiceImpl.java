package ru.sf.slsapi.services.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.sf.slsapi.constants.ShortLinkStatus;
import ru.sf.slsapi.domains.UserShortLinkInfo;
import ru.sf.slsapi.entities.ShortLink;
import ru.sf.slsapi.mappers.UserShortLinkInfoMapper;
import ru.sf.slsapi.repositories.ShortLinkRepository;
import ru.sf.slsapi.services.AllLinksByUserService;

import java.time.Instant;
import java.util.*;


@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AllLinksByUserServiceImpl implements AllLinksByUserService {

    ShortLinkRepository shortLinkRepository;

    UserShortLinkInfoMapper userShortLinkInfoMapper;


    @Override
    @Transactional
    public List<UserShortLinkInfo> getAllShortLinksByUser(UUID userUuid) {
        log.info("Запрос на получение всех коротких ссылок пользователя userUuid={}", userUuid);
        List<ShortLink> links = shortLinkRepository.findAllByUserUuid(userUuid);

        log.debug("Найдено {} ссылок в БД для пользователя userUuid={}", links.size(), userUuid);
        List<UserShortLinkInfo> result = new LinkedList<>();
        Set<Long> toDelete = new HashSet<>((int) (links.size() / 0.75f) + 1);

        for (ShortLink link : links) {
            UserShortLinkInfo info = userShortLinkInfoMapper.toDomain(link);

            if (!info.getDateOfDeath().isAfter(Instant.now())) {
                info.setStatus(ShortLinkStatus.EXPIRED);
                toDelete.add(link.getId());
                log.debug("Ссылка id={} помечена как истёкшая по TTL (dateOfDeath={})",
                        link.getId(), info.getDateOfDeath());
            } else if (info.getClicksCounter() <= 0L) {
                info.setStatus(ShortLinkStatus.CLICKS_LIMIT_EXCEEDED);
                toDelete.add(link.getId());
                log.debug("Ссылка id={} помечена как исчерпавшая лимит кликов (clicksCounter={})",
                        link.getId(), info.getClicksCounter());
            } else {
                info.setStatus(ShortLinkStatus.AVAILABLE);
                log.trace("Ссылка id={} доступна (clicksCounter={}, dateOfDeath={})",
                        link.getId(), info.getClicksCounter(), info.getDateOfDeath());
            }

            result.add(info);
        }

        if (!toDelete.isEmpty()) {
            shortLinkRepository.deleteAllById(toDelete);
            log.info("Будет удалено {} непригодных ссылок для пользователя userUuid={}",
                    toDelete.size(), userUuid);
        }

        log.info("Для пользователя userUuid={} возвращено {} ссылок", userUuid, result.size());
        return result;
    }

}
