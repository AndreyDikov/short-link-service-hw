package ru.sf.slsapi.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Check;

import java.time.Instant;
import java.util.UUID;


@Entity
@Getter
@Setter
@ToString
@SuperBuilder
@NoArgsConstructor
@Check(constraints = "clicks_counter >= 0")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(
        name = "short_links",
        schema = "public",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_short_links_user_original",
                        columnNames = {"user_uuid", "original_link"}
                )
        }
)
public class ShortLink {

    @Id
    @Column(nullable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "user_uuid", nullable = false)
    UUID userUuid;

    @Column(name = "original_link", nullable = false, columnDefinition = "text")
    String originalLink;

    @Column(name = "clicks_counter", nullable = false)
    Long clicksCounter;

    @Column(name = "date_of_death", nullable = false)
    Instant dateOfDeath;

}
