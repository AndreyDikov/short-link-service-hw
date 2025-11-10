package ru.sf.slsapi.services;

import ru.sf.slsapi.domains.ShortLinkToDelete;


public interface DeleteShortLinkService {

    void deleteShortLink(ShortLinkToDelete shortLinkToDelete);

}
