package com.goldenlife.backend.modules.cart.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.cart.dto.CartValidationRequest;
import com.goldenlife.backend.modules.cart.dto.CartValidationResponse;
import com.goldenlife.backend.modules.cart.service.CartService;
import com.goldenlife.backend.modules.user.service.AuthenticatedUserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
@PreAuthorize("isAuthenticated()")
public class CartController {

    private final CartService cartService;
    private final AuthenticatedUserService authenticatedUserService;

    public CartController(
            CartService cartService,
            AuthenticatedUserService authenticatedUserService
    ) {
        this.cartService = cartService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<CartValidationResponse>> validateCart(
            @Valid @RequestBody CartValidationRequest request,
            Authentication authentication
    ) {
        Long userId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.ok(ApiResponse.success(
                "Cart validated",
                cartService.validateAndPriceCart(userId, request)
        ));
    }

    @PostMapping("/checkout-preview")
    public ResponseEntity<ApiResponse<CartValidationResponse>> checkoutPreview(
            @Valid @RequestBody CartValidationRequest request,
            Authentication authentication
    ) {
        Long userId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.ok(ApiResponse.success(
                "Checkout preview calculated",
                cartService.validateAndPriceCart(userId, request)
        ));
    }
}
