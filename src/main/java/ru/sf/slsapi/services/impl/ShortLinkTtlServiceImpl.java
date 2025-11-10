package ru.sf.slsapi.services.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.sf.slsapi.repositories.ShortLinkRepository;
import ru.sf.slsapi.services.ShortLinkTtlService;


@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShortLinkTtlServiceImpl implements ShortLinkTtlService {

    ShortLinkRepository shortLinkRepository;


    @Transactional
    public int removeExpiredAndOverusedShortLinks() {
        log.info("Запуск TTL-очистки коротких ссылок");
        int removed = shortLinkRepository.deleteExpiredOrOverused();
        log.info("TTL-очистка завершена, удалено {} протухших/непригодных коротких ссылок", removed);
        return removed;
    }

}
