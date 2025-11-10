package ru.sf.slsapi.services.impl;

import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import ru.sf.slsapi.domains.ShortLinkToDelete;
import ru.sf.slsapi.entities.ShortLink;
import ru.sf.slsapi.exceptions.ShortLinkAccessDeniedException;
import ru.sf.slsapi.exceptions.ShortLinkNotFoundException;
import ru.sf.slsapi.mappers.ShortLinkToDeleteMapper;
import ru.sf.slsapi.repositories.ShortLinkRepository;
import ru.sf.slsapi.services.DeleteShortLinkService;


@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DeleteShortLinkServiceImpl implements DeleteShortLinkService {

    ShortLinkRepository shortLinkRepository;

    ShortLinkToDeleteMapper shortLinkToDeleteMapper;


    @Override
    @Transactional
    public void deleteShortLink(@NotNull ShortLinkToDelete shortLinkToDelete) {
        Long linkId = shortLinkToDelete.getId();
        log.info("Запрос на удаление короткой ссылки id={} для пользователя userUuid={}",
                linkId, shortLinkToDelete.getUserUuid());

        ShortLink entity = shortLinkRepository.findByIdForUpdate(shortLinkToDelete.getId())
                .orElseThrow(() -> {
                    log.warn("Короткая ссылка id={} не найдена при попытке удаления", linkId);
                    return new ShortLinkNotFoundException(linkId);
                });

        ShortLinkToDelete domain = shortLinkToDeleteMapper.toDomain(entity);

        if (!domain.getUserUuid().equals(shortLinkToDelete.getUserUuid())) {
            log.warn(
                    "Попытка удаления ссылки id={} пользователем userUuid={}, которому она не принадлежит (ожидался userUuid={})",
                    linkId, shortLinkToDelete.getUserUuid(), domain.getUserUuid()
            );
            throw new ShortLinkAccessDeniedException(
                    linkId,
                    shortLinkToDelete.getUserUuid()
            );
        }

        shortLinkRepository.deleteById(shortLinkToDelete.getId());
        log.info("Короткая ссылка id={} успешно удалена пользователем userUuid={}",
                linkId, shortLinkToDelete.getUserUuid());
    }

}
