import { useCallback, useEffect, useState } from 'react'
import { useToast } from '@/components/common/ToastProvider'
import { AUTH_CHANGED_EVENT, apiClient } from '@/services/api/client'
import { isAuthenticated } from '@/services/auth/authService'
import type { ProductSummary } from '@/types/catalogue'

const WISHLIST_KEY = 'goldenlife_wishlist'
const WISHLIST_EVENT = 'goldenlife:wishlist-updated'

function readLocalWishlist(): ProductSummary[] {
  try {
    const raw = window.localStorage.getItem(WISHLIST_KEY)
    if (!raw) return []
    const parsed = JSON.parse(raw)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

function writeLocalWishlist(items: ProductSummary[]) {
  try {
    window.localStorage.setItem(WISHLIST_KEY, JSON.stringify(items))
    window.dispatchEvent(new Event(WISHLIST_EVENT))
  } catch {
    // Ignore storage errors
  }
}

export function useWishlist() {
  const { showToast } = useToast()
  const [items, setItems] = useState<ProductSummary[]>(() => readLocalWishlist())

  const refreshFromBackend = useCallback(async () => {
    if (!isAuthenticated()) {
      setItems(readLocalWishlist())
      return
    }
    try {
      const localItems = readLocalWishlist()
      if (localItems.length > 0) {
        const { data } = await apiClient.post<ProductSummary[]>('/api/wishlist/sync', {
          productIds: localItems.map((p) => p.id),
        })
        writeLocalWishlist([])
        setItems(data)
        return
      }
      const { data } = await apiClient.get<ProductSummary[]>('/api/wishlist')
      setItems(data)
    } catch {
      // Keep current state on transient errors
    }
  }, [])

  useEffect(() => {
    void refreshFromBackend()
    const sync = () => {
      if (isAuthenticated()) {
        void refreshFromBackend()
      } else {
        setItems(readLocalWishlist())
      }
    }
    window.addEventListener(WISHLIST_EVENT, sync)
    window.addEventListener(AUTH_CHANGED_EVENT, sync)
    return () => {
      window.removeEventListener(WISHLIST_EVENT, sync)
      window.removeEventListener(AUTH_CHANGED_EVENT, sync)
    }
  }, [refreshFromBackend])

  const isWishlisted = useCallback(
    (productId: string) => items.some((p) => p.id === productId),
    [items],
  )

  const toggleWishlist = useCallback(
    async (product: ProductSummary) => {
      const exists = items.some((p) => p.id === product.id)
      if (isAuthenticated()) {
        const { data } = exists
          ? await apiClient.delete<ProductSummary[]>(
              `/api/wishlist/${encodeURIComponent(product.id)}`,
            )
          : await apiClient.post<ProductSummary[]>('/api/wishlist', { productId: product.id })
        setItems(data)
        showToast({
          title: exists ? 'Removed from wishlist' : `${product.name} added to wishlist`,
          variant: exists ? 'info' : 'success',
        })
        return
      }
      const current = readLocalWishlist()
      const localExists = current.some((p) => p.id === product.id)
      const next = localExists
        ? current.filter((p) => p.id !== product.id)
        : [product, ...current]
      writeLocalWishlist(next)
      setItems(next)
      showToast({
        title: localExists ? 'Removed from wishlist' : `${product.name} added to wishlist`,
        variant: localExists ? 'info' : 'success',
      })
    },
    [items, showToast],
  )

  const removeFromWishlist = useCallback(async (productId: string) => {
    if (isAuthenticated()) {
      const { data } = await apiClient.delete<ProductSummary[]>(
        `/api/wishlist/${encodeURIComponent(productId)}`,
      )
      setItems(data)
      return
    }
    const next = readLocalWishlist().filter((p) => p.id !== productId)
    writeLocalWishlist(next)
    setItems(next)
  }, [])

  return {
    items,
    count: items.length,
    isWishlisted,
    toggleWishlist,
    removeFromWishlist,
  }
}
