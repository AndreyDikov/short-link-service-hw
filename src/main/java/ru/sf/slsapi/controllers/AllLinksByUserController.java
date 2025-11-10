package ru.sf.slsapi.controllers;

import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.sf.slsapi.constants.Prefixes;
import ru.sf.slsapi.constants.ValidationMessages;
import ru.sf.slsapi.domains.UserShortLinkInfo;
import ru.sf.slsapi.dto.UserShortLinkResponseDto;
import ru.sf.slsapi.mappers.UserShortLinkInfoMapper;
import ru.sf.slsapi.services.AllLinksByUserService;
import ru.sf.slsapi.services.ShortLinkBuildService;

import java.util.List;
import java.util.UUID;


@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(Prefixes.ALL_LINKS_BY_USER)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AllLinksByUserController {

    AllLinksByUserService allLinksByUserService;
    ShortLinkBuildService shortLinkBuildService;


    @GetMapping
    public ResponseEntity<List<UserShortLinkResponseDto>> getAllLinksByUser(
            @RequestParam("user-uuid")
            @NotNull(message = ValidationMessages.NOT_NULL_USER_UUID)
            UUID userUuid
    ) {
        List<UserShortLinkInfo> infos = allLinksByUserService.getAllShortLinksByUser(userUuid);

        List<UserShortLinkResponseDto> response = infos.stream()
                .map(info -> new UserShortLinkResponseDto(
                        shortLinkBuildService.buildShortLink(info.getId()),
                        info.getStatus().getValue()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }

}
