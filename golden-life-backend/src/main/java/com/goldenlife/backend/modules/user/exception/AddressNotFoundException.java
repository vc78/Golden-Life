package com.goldenlife.backend.modules.user.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class AddressNotFoundException extends ResourceNotFoundException {
    public AddressNotFoundException(String message) {
        super(message);
    }
}
