package ru.sf.slsapi.services;


public interface ShortLinkTtlService {

    int removeExpiredAndOverusedShortLinks();

}
