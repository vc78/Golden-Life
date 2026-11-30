package com.goldenlife.backend.modules.membership.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class MembershipNotFoundException extends ResourceNotFoundException {
    public MembershipNotFoundException(String message) {
        super(message);
    }
}
