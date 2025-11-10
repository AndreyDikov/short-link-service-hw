package ru.sf.slsapi.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.sf.slsapi.domains.ShortLinkToDelete;
import ru.sf.slsapi.entities.ShortLink;
import ru.sf.slsapi.exceptions.ShortLinkAccessDeniedException;
import ru.sf.slsapi.exceptions.ShortLinkNotFoundException;
import ru.sf.slsapi.mappers.ShortLinkToDeleteMapper;
import ru.sf.slsapi.repositories.ShortLinkRepository;
import ru.sf.slsapi.services.impl.DeleteShortLinkServiceImpl;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("DeleteShortLinkServiceImpl")
class DeleteShortLinkServiceImplTest {

    @Mock
    ShortLinkRepository shortLinkRepository;

    @Mock
    ShortLinkToDeleteMapper shortLinkToDeleteMapper;

    @InjectMocks
    DeleteShortLinkServiceImpl service;


    @Nested
    @DisplayName("deleteShortLink(...)")
    class DeleteShortLinkTests {

        @Test
        @DisplayName("кидает ShortLinkNotFoundException, если ссылка не найдена")
        void throwWhenNotFound() {
            Long linkId = 10L;
            ShortLinkToDelete requestDomain = ShortLinkToDelete.builder()
                    .id(linkId)
                    .userUuid(UUID.randomUUID())
                    .build();

            when(shortLinkRepository.findByIdForUpdate(linkId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.deleteShortLink(requestDomain))
                    .isInstanceOf(ShortLinkNotFoundException.class)
                    .hasMessageContaining("id=" + linkId);

            verify(shortLinkRepository).findByIdForUpdate(linkId);
            verify(shortLinkRepository, never()).deleteById(anyLong());
        }

        @Test
        @DisplayName("кидает ShortLinkAccessDeniedException, если ссылка принадлежит другому пользователю")
        void throwWhenUserMismatch() {
            Long linkId = 11L;
            UUID ownerUuid = UUID.randomUUID();
            UUID otherUuid = UUID.randomUUID();

            ShortLinkToDelete requestDomain = ShortLinkToDelete.builder()
                    .id(linkId)
                    .userUuid(otherUuid)
                    .build();

            ShortLink entity = new ShortLink();
            entity.setId(linkId);
            entity.setUserUuid(ownerUuid);

            ShortLinkToDelete mappedDomain = ShortLinkToDelete.builder()
                    .id(linkId)
                    .userUuid(ownerUuid)
                    .build();

            when(shortLinkRepository.findByIdForUpdate(linkId)).thenReturn(Optional.of(entity));
            when(shortLinkToDeleteMapper.toDomain(entity)).thenReturn(mappedDomain);

            assertThatThrownBy(() -> service.deleteShortLink(requestDomain))
                    .isInstanceOf(ShortLinkAccessDeniedException.class)
                    .hasMessageContaining("id=" + linkId);

            verify(shortLinkRepository).findByIdForUpdate(linkId);
            verify(shortLinkRepository, never()).deleteById(anyLong());
        }

        @Test
        @DisplayName("успешно удаляет ссылку, если пользователь совпадает")
        void deleteWhenUserMatches() {
            Long linkId = 12L;
            UUID userUuid = UUID.randomUUID();

            ShortLinkToDelete requestDomain = ShortLinkToDelete.builder()
                    .id(linkId)
                    .userUuid(userUuid)
                    .build();

            ShortLink entity = new ShortLink();
            entity.setId(linkId);
            entity.setUserUuid(userUuid);

            ShortLinkToDelete mappedDomain = ShortLinkToDelete.builder()
                    .id(linkId)
                    .userUuid(userUuid)
                    .build();

            when(shortLinkRepository.findByIdForUpdate(linkId)).thenReturn(Optional.of(entity));
            when(shortLinkToDeleteMapper.toDomain(entity)).thenReturn(mappedDomain);

            service.deleteShortLink(requestDomain);

            verify(shortLinkRepository).findByIdForUpdate(linkId);
            verify(shortLinkRepository).deleteById(linkId);
        }

    }

}
