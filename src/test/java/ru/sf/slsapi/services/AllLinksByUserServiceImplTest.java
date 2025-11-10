package ru.sf.slsapi.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.sf.slsapi.constants.ShortLinkStatus;
import ru.sf.slsapi.domains.UserShortLinkInfo;
import ru.sf.slsapi.entities.ShortLink;
import ru.sf.slsapi.mappers.UserShortLinkInfoMapper;
import ru.sf.slsapi.repositories.ShortLinkRepository;
import ru.sf.slsapi.services.impl.AllLinksByUserServiceImpl;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("AllLinksByUserServiceImpl")
class AllLinksByUserServiceImplTest {

    @Mock
    ShortLinkRepository shortLinkRepository;

    @Mock
    UserShortLinkInfoMapper userShortLinkInfoMapper;

    @InjectMocks
    AllLinksByUserServiceImpl service;


    @Nested
    @DisplayName("getAllShortLinksByUser(...)")
    class GetAllShortLinksByUserTests {

        @Test
        @DisplayName("возвращает пустой список, если у пользователя нет ссылок")
        void returnEmptyListWhenNoLinks() {
            UUID userUuid = UUID.randomUUID();
            when(shortLinkRepository.findAllByUserUuid(userUuid)).thenReturn(List.of());

            List<UserShortLinkInfo> result = service.getAllShortLinksByUser(userUuid);

            assertThat(result).isEmpty();
            verify(shortLinkRepository).findAllByUserUuid(userUuid);
            verify(shortLinkRepository, never()).deleteAllById(anySet());
        }

        @Test
        @DisplayName("помечает и удаляет протухшие и исчерпанные ссылки, остальные оставляет доступными")
        void markStatusesAndDeleteInvalidLinks() {
            UUID userUuid = UUID.randomUUID();

            ShortLink alive = new ShortLink();
            alive.setId(1L);

            ShortLink expired = new ShortLink();
            expired.setId(2L);

            ShortLink overused = new ShortLink();
            overused.setId(3L);

            when(shortLinkRepository.findAllByUserUuid(userUuid))
                    .thenReturn(List.of(alive, expired, overused));

            Instant now = Instant.now();

            UserShortLinkInfo aliveInfo = UserShortLinkInfo.builder()
                    .id(1L)
                    .dateOfDeath(now.plusSeconds(3600))
                    .clicksCounter(5L)
                    .build();

            UserShortLinkInfo expiredInfo = UserShortLinkInfo.builder()
                    .id(2L)
                    .dateOfDeath(now.minusSeconds(10))
                    .clicksCounter(5L)
                    .build();

            UserShortLinkInfo overusedInfo = UserShortLinkInfo.builder()
                    .id(3L)
                    .dateOfDeath(now.plusSeconds(3600))
                    .clicksCounter(0L)
                    .build();

            when(userShortLinkInfoMapper.toDomain(alive)).thenReturn(aliveInfo);
            when(userShortLinkInfoMapper.toDomain(expired)).thenReturn(expiredInfo);
            when(userShortLinkInfoMapper.toDomain(overused)).thenReturn(overusedInfo);

            List<UserShortLinkInfo> result = service.getAllShortLinksByUser(userUuid);

            assertThat(result).hasSize(3);

            UserShortLinkInfo aliveResult = result.stream()
                    .filter(i -> i.getId().equals(1L))
                    .findFirst()
                    .orElseThrow();
            UserShortLinkInfo expiredResult = result.stream()
                    .filter(i -> i.getId().equals(2L))
                    .findFirst()
                    .orElseThrow();
            UserShortLinkInfo overusedResult = result.stream()
                    .filter(i -> i.getId().equals(3L))
                    .findFirst()
                    .orElseThrow();

            assertThat(aliveResult.getStatus()).isEqualTo(ShortLinkStatus.AVAILABLE);
            assertThat(expiredResult.getStatus()).isEqualTo(ShortLinkStatus.EXPIRED);
            assertThat(overusedResult.getStatus()).isEqualTo(ShortLinkStatus.CLICKS_LIMIT_EXCEEDED);

            ArgumentCaptor<Set<Long>> captor = ArgumentCaptor.forClass(Set.class);
            verify(shortLinkRepository).deleteAllById(captor.capture());

            assertThat(captor.getValue()).containsExactlyInAnyOrder(2L, 3L);
        }

    }

}
