package ru.sf.slsapi.domains;

import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.sf.slsapi.constants.ShortLinkStatus;

import java.time.Instant;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserShortLinkInfo {

    Long id;
    Instant dateOfDeath;
    Long clicksCounter;
    ShortLinkStatus status;

}
