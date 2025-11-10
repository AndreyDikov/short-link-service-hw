package ru.sf.slsapi.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.sf.slsapi.domains.ShortLinkToFollow;
import ru.sf.slsapi.entities.ShortLink;
import ru.sf.slsapi.exceptions.ShortLinkClicksLimitExceededException;
import ru.sf.slsapi.exceptions.ShortLinkExpiredException;
import ru.sf.slsapi.exceptions.ShortLinkNotFoundException;
import ru.sf.slsapi.mappers.ShortLinkToFollowMapper;
import ru.sf.slsapi.repositories.ShortLinkRepository;
import ru.sf.slsapi.services.impl.LinkFollowServiceImpl;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("LinkFollowServiceImpl")
class LinkFollowServiceImplTest {

    @Mock
    ShortLinkRepository shortLinkRepository;

    @Mock
    ShortLinkToFollowMapper shortLinkToFollowMapper;

    @InjectMocks
    LinkFollowServiceImpl service;


    @Nested
    @DisplayName("getOriginalLink(...)")
    class GetOriginalLinkTests {

        @Test
        @DisplayName("кидает ShortLinkNotFoundException, если ссылка не найдена")
        void throwWhenNotFound() {
            Long linkId = 1L;
            when(shortLinkRepository.findByIdForUpdate(linkId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getOriginalLink(linkId))
                    .isInstanceOf(ShortLinkNotFoundException.class)
                    .hasMessageContaining("id=" + linkId);

            verify(shortLinkRepository).findByIdForUpdate(linkId);
            verifyNoMoreInteractions(shortLinkRepository);
        }

        @Test
        @DisplayName("удаляет ссылку и кидает ShortLinkExpiredException, если истёк срок")
        void throwExpiredWhenDateOfDeathInPast() {
            Long linkId = 2L;
            ShortLink entity = new ShortLink();
            entity.setId(linkId);
            entity.setDateOfDeath(Instant.now().minusSeconds(60));
            entity.setClicksCounter(5L);

            when(shortLinkRepository.findByIdForUpdate(linkId)).thenReturn(Optional.of(entity));

            ShortLinkToFollow domain = ShortLinkToFollow.builder()
                    .originalLink("https://example.com")
                    .clicksCounter(entity.getClicksCounter())
                    .dateOfDeath(entity.getDateOfDeath())
                    .build();

            when(shortLinkToFollowMapper.toDomain(entity)).thenReturn(domain);

            assertThatThrownBy(() -> service.getOriginalLink(linkId))
                    .isInstanceOf(ShortLinkExpiredException.class)
                    .hasMessageContaining("id=" + linkId);

            verify(shortLinkRepository).findByIdForUpdate(linkId);
            verify(shortLinkRepository).deleteById(linkId);
        }

        @Test
        @DisplayName("удаляет ссылку и кидает ShortLinkClicksLimitExceededException, если лимит кликов исчерпан")
        void throwClicksLimitExceededWhenCounterIsZeroOrNegative() {
            Long linkId = 3L;
            ShortLink entity = new ShortLink();
            entity.setId(linkId);
            entity.setDateOfDeath(Instant.now().plusSeconds(3600));
            entity.setClicksCounter(0L);

            when(shortLinkRepository.findByIdForUpdate(linkId)).thenReturn(Optional.of(entity));

            assertThatThrownBy(() -> service.getOriginalLink(linkId))
                    .isInstanceOf(ShortLinkClicksLimitExceededException.class)
                    .hasMessageContaining("id=" + linkId);

            verify(shortLinkRepository).findByIdForUpdate(linkId);
            verify(shortLinkRepository).deleteById(linkId);
        }

        @Test
        @DisplayName("возвращает оригинальную ссылку и уменьшает счётчик при успешном переходе")
        void returnOriginalLinkAndDecrementCounterOnSuccess() {
            Long linkId = 4L;
            ShortLink entity = new ShortLink();
            entity.setId(linkId);
            entity.setDateOfDeath(Instant.now().plusSeconds(3600));
            entity.setClicksCounter(3L);

            ShortLinkToFollow domain = ShortLinkToFollow.builder()
                    .originalLink("https://example.com")
                    .clicksCounter(3L)
                    .dateOfDeath(entity.getDateOfDeath())
                    .build();

            when(shortLinkRepository.findByIdForUpdate(linkId)).thenReturn(Optional.of(entity));
            when(shortLinkToFollowMapper.toDomain(entity)).thenReturn(domain);

            String originalLink = service.getOriginalLink(linkId);

            assertThat(originalLink).isEqualTo("https://example.com");
            assertThat(entity.getClicksCounter()).isEqualTo(2L);

            verify(shortLinkRepository).findByIdForUpdate(linkId);
            verify(shortLinkToFollowMapper).toDomain(entity);
            verifyNoMoreInteractions(shortLinkRepository);
        }

    }

}
