package ru.sf.slsapi.services;

public interface ShortLinkBuildService {

    String buildShortLink(Long linkId);
    Long extractLinkId(String shortLink);

}
