package ru.sf.slsapi.controllers;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.sf.slsapi.constants.Prefixes;
import ru.sf.slsapi.domains.ShortLinkToCreate;
import ru.sf.slsapi.dto.CreateShortLinkRequestDto;
import ru.sf.slsapi.mappers.ShortLinkToCreateMapper;
import ru.sf.slsapi.services.CreateShortLinkService;
import ru.sf.slsapi.services.ShortLinkBuildService;


@RestController
@RequiredArgsConstructor
@RequestMapping(Prefixes.CREATE_SHORT_LINK)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CreateShortLinkController {

    CreateShortLinkService createShortLinkService;
    ShortLinkBuildService shortLinkBuildService;

    ShortLinkToCreateMapper shortLinkToCreateMapper;


    @PostMapping
    public ResponseEntity<String> createShortLink(
            @Valid @RequestBody CreateShortLinkRequestDto requestDto
    ) {
        ShortLinkToCreate domain = shortLinkToCreateMapper.toDomain(requestDto);
        Long linkId = createShortLinkService.createShortLink(domain);
        String shortLink = shortLinkBuildService.buildShortLink(linkId);

        return ResponseEntity.status(HttpStatus.CREATED).body(shortLink);
    }

}
