package ru.sf.slsapi.mappers;

import org.jetbrains.annotations.NotNull;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.sf.slsapi.constants.ShortLinkStatus;
import ru.sf.slsapi.domains.UserShortLinkInfo;
import ru.sf.slsapi.dto.UserShortLinkResponseDto;
import ru.sf.slsapi.entities.ShortLink;

import java.util.List;


@Mapper(componentModel = "spring")
public interface UserShortLinkInfoMapper {

    @Mapping(target = "status", ignore = true)
    UserShortLinkInfo toDomain(ShortLink entity);

}
