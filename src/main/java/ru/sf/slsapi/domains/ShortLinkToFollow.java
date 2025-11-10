package ru.sf.slsapi.domains;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.Instant;


@Getter
@Setter
@ToString
@SuperBuilder
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ShortLinkToFollow {

    String originalLink;
    Long clicksCounter;
    Instant dateOfDeath;

}
