package com.goldenlife.backend.modules.membership.exception;

import com.goldenlife.backend.common.exception.DuplicateResourceException;

public class MembershipAlreadyExistsException extends DuplicateResourceException {
    public MembershipAlreadyExistsException(String message) {
        super(message);
    }
}
