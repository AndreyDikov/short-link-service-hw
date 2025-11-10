package ru.sf.slsapi.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.sf.slsapi.constants.Prefixes;
import ru.sf.slsapi.constants.YamlValues;
import ru.sf.slsapi.services.impl.ShortLinkBuildServiceImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
@DisplayName("ShortLinkBuildServiceImpl")
class ShortLinkBuildServiceImplTest {

    @Mock
    YamlValues yamlValues;

    @InjectMocks
    ShortLinkBuildServiceImpl service;


    @Nested
    @DisplayName("buildShortLink(...)")
    class BuildShortLinkTests {

        @Test
        @DisplayName("строит короткую ссылку по id с использованием настроек из YamlValues")
        void buildShortLink() {
            when(yamlValues.getLocalHostUrl()).thenReturn("http://localhost");
            when(yamlValues.getPort()).thenReturn("8080");

            String result = service.buildShortLink(123L);

            assertThat(result)
                    .isEqualTo("http://localhost:8080" + Prefixes.BASE + "/123");
        }

    }

    @Nested
    @DisplayName("extractLinkId(...)")
    class ExtractLinkIdTests {

        @Test
        @DisplayName("успешно извлекает id из корректного короткого URL")
        void extractIdFromValidShortLink() {
            String shortLink = "http://localhost:8080" + Prefixes.BASE + "/456";

            Long id = service.extractLinkId(shortLink);

            assertThat(id).isEqualTo(456L);
        }

        @Test
        @DisplayName("кидает IllegalArgumentException при некорректном URL/пути")
        void throwWhenInvalidUrl() {
            String shortLink = "not-a-url";

            assertThatThrownBy(() -> service.extractLinkId(shortLink))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Некорректный путь короткой ссылки");
        }

        @Test
        @DisplayName("кидает IllegalArgumentException при неверном path")
        void throwWhenInvalidPath() {
            String shortLink = "http://localhost:8080/other-api/123";

            assertThatThrownBy(() -> service.extractLinkId(shortLink))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Некорректный путь короткой ссылки");
        }

        @Test
        @DisplayName("кидает IllegalArgumentException при отсутствии id")
        void throwWhenNoIdPart() {
            String shortLink = "http://localhost:8080" + Prefixes.BASE + "/";

            assertThatThrownBy(() -> service.extractLinkId(shortLink))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("отсутствует идентификатор");
        }

        @Test
        @DisplayName("кидает IllegalArgumentException при некорректном id")
        void throwWhenIdNotNumber() {
            String shortLink = "http://localhost:8080" + Prefixes.BASE + "/abc";

            assertThatThrownBy(() -> service.extractLinkId(shortLink))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Некорректный идентификатор ссылки");
        }

    }

}
