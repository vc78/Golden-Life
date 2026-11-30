package com.goldenlife.backend.modules.cart.service;

import com.goldenlife.backend.modules.cart.dto.CartValidationRequest;
import com.goldenlife.backend.modules.cart.dto.CartValidationResponse;

public interface CartService {
    CartValidationResponse validateAndPriceCart(Long userId, CartValidationRequest request);
}
