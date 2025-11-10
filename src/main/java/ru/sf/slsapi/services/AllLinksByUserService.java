package ru.sf.slsapi.services;

import ru.sf.slsapi.domains.UserShortLinkInfo;

import java.util.List;
import java.util.UUID;


public interface AllLinksByUserService {

    List<UserShortLinkInfo> getAllShortLinksByUser(UUID userUuid);

}
