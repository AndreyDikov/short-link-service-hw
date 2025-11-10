package ru.sf.slsapi.controllers;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.sf.slsapi.constants.Prefixes;
import ru.sf.slsapi.domains.ShortLinkToDelete;
import ru.sf.slsapi.dto.DeleteShortLinkRequestDto;
import ru.sf.slsapi.services.DeleteShortLinkService;
import ru.sf.slsapi.services.ShortLinkBuildService;


@RestController
@RequiredArgsConstructor
@RequestMapping(Prefixes.DELETE_SHORT_LINK)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DeleteShortLinkController {

    DeleteShortLinkService deleteShortLinkService;
    ShortLinkBuildService shortLinkBuildService;


    @DeleteMapping
    public ResponseEntity<Void> deleteShortLink(
            @Valid @RequestBody DeleteShortLinkRequestDto deleteShortLinkRequestDto
    ) {
        ShortLinkToDelete domain = ShortLinkToDelete.builder()
                .id(shortLinkBuildService.extractLinkId(deleteShortLinkRequestDto.shortLink()))
                .userUuid(deleteShortLinkRequestDto.userUuid())
                .build();

        deleteShortLinkService.deleteShortLink(domain);

        return ResponseEntity.noContent().build();
    }

}
