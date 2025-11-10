package ru.sf.slsapi.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.sf.slsapi.constants.YamlValues;
import ru.sf.slsapi.domains.ShortLinkToCreate;
import ru.sf.slsapi.entities.ShortLink;
import ru.sf.slsapi.mappers.ShortLinkToCreateMapper;
import ru.sf.slsapi.repositories.ShortLinkRepository;
import ru.sf.slsapi.services.impl.CreateShortLinkServiceImpl;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("CreateShortLinkServiceImpl")
class CreateShortLinkServiceImplTest {

    @Mock
    ShortLinkRepository shortLinkRepository;

    @Mock
    ShortLinkToCreateMapper shortLinkToCreateMapper;

    @Mock
    YamlValues yamlValues;

    @InjectMocks
    CreateShortLinkServiceImpl service;


    @Nested
    @DisplayName("createShortLink(...)")
    class CreateShortLinkTests {

        @Test
        @DisplayName("создаёт новую ссылку, если такой пары (userUuid, originalLink) нет")
        void createNewShortLinkWhenNotExists() {
            UUID userUuid = UUID.randomUUID();
            ShortLinkToCreate domain = ShortLinkToCreate.builder()
                    .originalLink("https://example.com")
                    .userUuid(userUuid)
                    .clicksCounter(null)
                    .dateOfDeath(null)
                    .build();

            when(yamlValues.getDefaultClicksNumber()).thenReturn(5L);
            when(yamlValues.getDefaultDaysNumber()).thenReturn(7L);

            when(shortLinkRepository.findByUserUuidAndOriginalLinkForUpdate(userUuid, "https://example.com"))
                    .thenReturn(Optional.empty());

            ShortLink newEntity = new ShortLink();
            newEntity.setId(123L);
            newEntity.setUserUuid(userUuid);
            newEntity.setOriginalLink("https://example.com");
            newEntity.setClicksCounter(5L);
            newEntity.setDateOfDeath(Instant.now().plusSeconds(10));

            when(shortLinkToCreateMapper.toEntity(any(ShortLinkToCreate.class))).thenReturn(newEntity);
            when(shortLinkRepository.save(newEntity)).thenReturn(newEntity);

            Long id = service.createShortLink(domain);

            assertThat(id).isEqualTo(123L);

            verify(yamlValues).getDefaultClicksNumber();
            verify(yamlValues).getDefaultDaysNumber();
            verify(shortLinkRepository).findByUserUuidAndOriginalLinkForUpdate(userUuid, "https://example.com");
            verify(shortLinkRepository).save(newEntity);
        }

        @Test
        @DisplayName("обновляет существующую ссылку, если она есть для (userUuid, originalLink)")
        void updateExistingShortLinkWhenExists() {
            UUID userUuid = UUID.randomUUID();

            ShortLinkToCreate domain = ShortLinkToCreate.builder()
                    .originalLink("https://example.com")
                    .userUuid(userUuid)
                    .clicksCounter(10L)
                    .dateOfDeath(Instant.parse("2030-01-01T00:00:00Z"))
                    .build();

            ShortLink existing = new ShortLink();
            existing.setId(200L);
            existing.setUserUuid(userUuid);
            existing.setOriginalLink("https://example.com");
            existing.setClicksCounter(3L);
            existing.setDateOfDeath(Instant.parse("2025-01-01T00:00:00Z"));

            when(shortLinkRepository.findByUserUuidAndOriginalLinkForUpdate(userUuid, "https://example.com"))
                    .thenReturn(Optional.of(existing));

            Long id = service.createShortLink(domain);

            assertThat(id).isEqualTo(200L);
            assertThat(existing.getClicksCounter()).isEqualTo(10L);
            assertThat(existing.getDateOfDeath()).isEqualTo(Instant.parse("2030-01-01T00:00:00Z"));

            verify(shortLinkRepository, never()).save(any());
        }

    }

}
