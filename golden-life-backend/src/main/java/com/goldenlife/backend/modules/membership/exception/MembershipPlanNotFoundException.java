package com.goldenlife.backend.modules.membership.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class MembershipPlanNotFoundException extends ResourceNotFoundException {
    public MembershipPlanNotFoundException(String message) {
        super(message);
    }
}
