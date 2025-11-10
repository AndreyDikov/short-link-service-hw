package ru.sf.slsapi.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.sf.slsapi.entities.ShortLink;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface ShortLinkRepository extends JpaRepository<ShortLink, Long> {

    @Query(value = """
            select id
                 , user_uuid
                 , original_link
                 , clicks_counter
                 , date_of_death
            from short_links
            where id = :id
            for update
            """,
            nativeQuery = true
    )
    Optional<ShortLink> findByIdForUpdate(@Param("id") Long id);


    @Query(value = """
            select id
                 , user_uuid
                 , original_link
                 , clicks_counter
                 , date_of_death
            from short_links
            where user_uuid = :user_uuid
              and original_link = :original_link
            for update
            """,
            nativeQuery = true
    )
    Optional<ShortLink> findByUserUuidAndOriginalLinkForUpdate(
            @Param("user_uuid") UUID userUuid,
            @Param("original_link") String originalLink
    );


    @Query(value = """
            select id
                 , user_uuid
                 , original_link
                 , clicks_counter
                 , date_of_death
            from short_links
            where user_uuid = :user_uuid
            """,
            nativeQuery = true
    )
    List<ShortLink> findAllByUserUuid(@Param("user_uuid") UUID userUuid);


    @Modifying(
            clearAutomatically = true,
            flushAutomatically = true
    )
    @Query(value = """
            delete
            from short_links
            where date_of_death <= now()
               or clicks_counter <= 0
            """,
            nativeQuery = true
    )
    int deleteExpiredOrOverused();

}
