package ru.sf.slsapi.controllers;

import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.sf.slsapi.constants.Prefixes;
import ru.sf.slsapi.constants.ValidationMessages;
import ru.sf.slsapi.services.LinkFollowService;


@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(Prefixes.BASE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LinkFollowController {

    LinkFollowService linkFollowService;


    @GetMapping("/{linkId}")
    public ResponseEntity<String> followLink(
            @PathVariable
            @Min(value = 1, message = ValidationMessages.MIN_LINK_ID)
            Long linkId
    ) {
        String originalLink = linkFollowService.getOriginalLink(linkId);

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, originalLink)
                .body(originalLink);
    }

}
