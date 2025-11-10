package ru.sf.slsapi.services;

import ru.sf.slsapi.domains.ShortLinkToCreate;


public interface CreateShortLinkService {

    Long createShortLink(ShortLinkToCreate shortLinkToCreate);

}
