package com.goldenlife.backend.modules.security.service;

import com.goldenlife.backend.modules.security.enums.ResourceDomain;

public interface ResourceOwnershipService {

    boolean isResourceOwner(Long userId, ResourceDomain domain, Long resourceId);

    void assertResourceOwnerOrPrivilege(Long userId, ResourceDomain domain, Long resourceId, String overridePermission);
}
