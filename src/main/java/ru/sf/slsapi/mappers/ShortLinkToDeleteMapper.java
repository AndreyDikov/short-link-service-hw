package ru.sf.slsapi.mappers;

import org.mapstruct.Mapper;
import ru.sf.slsapi.domains.ShortLinkToDelete;
import ru.sf.slsapi.dto.DeleteShortLinkRequestDto;
import ru.sf.slsapi.entities.ShortLink;

@Mapper(componentModel = "spring")
public interface ShortLinkToDeleteMapper {

    ShortLinkToDelete toDomain(ShortLink entity);

}
