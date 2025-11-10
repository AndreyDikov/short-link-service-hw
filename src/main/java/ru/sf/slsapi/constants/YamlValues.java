package ru.sf.slsapi.constants;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Getter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class YamlValues {

    @Value("${default-values.local-host-url}")
    String localHostUrl;

    @Value("${server.port}")
    String port;

    @Value("${default-values.short-link.limit-number-of-link-clicks}")
    Long defaultClicksNumber;

    @Value("${default-values.short-link.link-lifespan-in-days}")
    Long defaultDaysNumber;

}
