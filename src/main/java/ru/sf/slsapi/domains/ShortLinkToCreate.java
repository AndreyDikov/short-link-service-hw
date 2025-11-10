package ru.sf.slsapi.domains;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.sf.slsapi.constants.YamlValues;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;


@Getter
@Setter
@ToString
@SuperBuilder
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ShortLinkToCreate {

    String originalLink;
    UUID userUuid;
    Long clicksCounter;
    Instant dateOfDeath;


    public void setDefaultYamlValues(YamlValues yamlValues) {
        if (clicksCounter == null) {
            clicksCounter = yamlValues.getDefaultClicksNumber();
        }

        if (dateOfDeath == null) {
            dateOfDeath = Instant.now().plus(
                    yamlValues.getDefaultDaysNumber(),
                    ChronoUnit.DAYS
            );
        }
    }

}
