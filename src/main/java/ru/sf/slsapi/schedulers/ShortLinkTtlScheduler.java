package ru.sf.slsapi.schedulers;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.sf.slsapi.constants.YamlValues;
import ru.sf.slsapi.services.ShortLinkTtlService;


@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShortLinkTtlScheduler {

    ShortLinkTtlService shortLinkTtlService;


    @Scheduled(
            initialDelayString = "${default-values.short-link.ttl.initial-delay}",
            fixedDelayString = "${default-values.short-link.ttl.fixed-delay}"
    )
    public void cleanupExpiredShortLinks() {
        int removed = shortLinkTtlService.removeExpiredAndOverusedShortLinks();
        log.info("TTL: удалено {} протухших/непригодных коротких ссылок", removed);
    }

}
