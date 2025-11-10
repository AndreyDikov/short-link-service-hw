package ru.sf.slsapi.mappers;

import org.mapstruct.Mapper;
import ru.sf.slsapi.domains.ShortLinkToFollow;
import ru.sf.slsapi.entities.ShortLink;


@Mapper(componentModel = "spring")
public interface ShortLinkToFollowMapper {

    ShortLinkToFollow toDomain(ShortLink entity);

}
