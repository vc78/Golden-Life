package com.goldenlife.backend.modules.membership.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class MembershipApplicationNotFoundException extends ResourceNotFoundException {
    public MembershipApplicationNotFoundException(String message) {
        super(message);
    }
}
