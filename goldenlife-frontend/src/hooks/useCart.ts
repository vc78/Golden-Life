import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useToast } from '@/components/common/ToastProvider'
import { cartService } from '@/services/cart/cartService'
import type { AddToCartRequest, CheckoutRequest } from '@/types/cart'

export const cartKeys = {
  all: ['cart'] as const,
  summary: () => [...cartKeys.all, 'summary'] as const,
}

export function useCart() {
  return useQuery({
    queryKey: cartKeys.summary(),
    queryFn: ({ signal }) => cartService.getCart(signal),
    staleTime: 30 * 1000,
    retry: false,
  })
}

export function useAddToCart() {
  const queryClient = useQueryClient()
  const { showToast } = useToast()
  return useMutation({
    mutationFn: (payload: AddToCartRequest & { productName?: string }) =>
      cartService.addItem({
        productId: payload.productId,
        variantId: payload.variantId,
        quantity: payload.quantity,
      }),
    onSuccess: (updated, vars) => {
      queryClient.setQueryData(cartKeys.summary(), updated)
      showToast({
        title: vars.productName
          ? `${vars.productName} has been added to your cart!`
          : 'Added to your cart!',
        description: `Cart now has ${updated.itemCount} item${updated.itemCount === 1 ? '' : 's'}.`,
        variant: 'success',
      })
    },
    onError: (err: unknown) => {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'Unable to add item to cart (check stock availability).'
      showToast({ title: 'Could Not Add to Cart', description: msg, variant: 'error' })
    },
  })
}

export function useUpdateCartQuantity() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ itemId, quantity }: { itemId: string; quantity: number }) =>
      cartService.updateItemQuantity(itemId, { quantity }),
    onSuccess: (updated) => {
      queryClient.setQueryData(cartKeys.summary(), updated)
    },
  })
}

export function useRemoveCartItem() {
  const queryClient = useQueryClient()
  const { showToast } = useToast()
  return useMutation({
    mutationFn: (itemId: string) => cartService.removeItem(itemId),
    onSuccess: (updated) => {
      queryClient.setQueryData(cartKeys.summary(), updated)
      showToast({
        title: 'Product removed from cart',
        variant: 'info',
      })
    },
  })
}

export function useApplyCoupon() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (code: string) => cartService.applyCoupon(code),
    onSuccess: (updated) => {
      queryClient.setQueryData(cartKeys.summary(), updated)
    },
  })
}

export function useRemoveCoupon() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: () => cartService.removeCoupon(),
    onSuccess: (updated) => {
      queryClient.setQueryData(cartKeys.summary(), updated)
    },
  })
}

export function useSubmitCheckout() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: CheckoutRequest) => cartService.submitCheckout(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: cartKeys.summary() })
    },
  })
}
