package ru.sf.slsapi.mappers;

import org.mapstruct.Mapper;
import ru.sf.slsapi.domains.ShortLinkToCreate;
import ru.sf.slsapi.dto.CreateShortLinkRequestDto;
import ru.sf.slsapi.entities.ShortLink;


@Mapper(componentModel = "spring")
public interface ShortLinkToCreateMapper {

    ShortLinkToCreate toDomain(CreateShortLinkRequestDto requestDto);
    ShortLink toEntity(ShortLinkToCreate domain);

}
