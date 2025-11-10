package ru.sf.slsapi.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.sf.slsapi.repositories.ShortLinkRepository;
import ru.sf.slsapi.services.impl.ShortLinkTtlServiceImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("ShortLinkTtlServiceImpl")
class ShortLinkTtlServiceImplTest {

    @Mock
    ShortLinkRepository shortLinkRepository;

    @InjectMocks
    ShortLinkTtlServiceImpl service;

    @Nested
    @DisplayName("removeExpiredAndOverusedShortLinks()")
    class RemoveExpiredAndOverusedShortLinksTests {

        @Test
        @DisplayName("возвращает 0, если нечего удалять")
        void returnZeroWhenNothingToDelete() {
            when(shortLinkRepository.deleteExpiredOrOverused()).thenReturn(0);

            int removed = service.removeExpiredAndOverusedShortLinks();

            assertThat(removed).isEqualTo(0);
            verify(shortLinkRepository).deleteExpiredOrOverused();
        }

        @Test
        @DisplayName("возвращает количество удалённых записей")
        void returnCountWhenDeleted() {
            when(shortLinkRepository.deleteExpiredOrOverused()).thenReturn(5);

            int removed = service.removeExpiredAndOverusedShortLinks();

            assertThat(removed).isEqualTo(5);
            verify(shortLinkRepository).deleteExpiredOrOverused();
        }

    }

}
