import { apiClient } from '@/services/api/client'
import type {
  AddToCartRequest,
  CartSummary,
  CheckoutRequest,
  OrderConfirmation,
  ServiceabilityResponse,
  UpdateCartItemRequest,
} from '@/types/cart'

/**
 * Backend-authoritative cart and checkout service.
 * Persists carts in Spring Boot database for both authenticated users and guests (via X-Guest-Token).
 */
export const cartService = {
  async getCart(signal?: AbortSignal): Promise<CartSummary> {
    const { data } = await apiClient.get<CartSummary>('/api/cart', { signal })
    return data
  },

  async addItem(payload: AddToCartRequest): Promise<CartSummary> {
    const { data } = await apiClient.post<CartSummary>('/api/cart/items', payload)
    return data
  },

  async updateItemQuantity(itemId: string, payload: UpdateCartItemRequest): Promise<CartSummary> {
    const { data } = await apiClient.patch<CartSummary>(
      `/api/cart/items/${encodeURIComponent(itemId)}`,
      payload,
    )
    return data
  },

  async removeItem(itemId: string): Promise<CartSummary> {
    const { data } = await apiClient.delete<CartSummary>(
      `/api/cart/items/${encodeURIComponent(itemId)}`,
    )
    return data
  },

  async applyCoupon(code: string): Promise<CartSummary> {
    const { data } = await apiClient.post<CartSummary>('/api/cart/coupon', { code })
    return data
  },

  async removeCoupon(): Promise<CartSummary> {
    const { data } = await apiClient.delete<CartSummary>('/api/cart/coupon')
    return data
  },

  async submitCheckout(payload: CheckoutRequest): Promise<OrderConfirmation> {
    const { data } = await apiClient.post<OrderConfirmation>('/api/checkout', payload)
    return data
  },

  async checkServiceability(
    postalCode: string,
    productId?: string,
    signal?: AbortSignal,
  ): Promise<ServiceabilityResponse> {
    const { data } = await apiClient.get<ServiceabilityResponse>('/api/serviceability', {
      params: { postalCode, productId },
      signal,
    })
    return data
  },
}
