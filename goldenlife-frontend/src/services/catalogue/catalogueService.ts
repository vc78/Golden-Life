import { apiClient } from '@/services/api/client'
import type {
  CategoryNode,
  HomepageConfigResponse,
  PaginatedResponse,
  ProductDetail,
  ProductQueryParams,
  ProductSummary,
  ShoppingDomain,
} from '@/types/catalogue'

/**
 * Live Catalogue API service backed by Spring Boot database endpoints.
 */
export const catalogueService = {
  async getActiveDomains(signal?: AbortSignal): Promise<ShoppingDomain[]> {
    const { data } = await apiClient.get<ShoppingDomain[]>('/api/domains', { signal })
    return data.filter((d) => d.active).sort((a, b) => a.displayOrder - b.displayOrder)
  },

  async getDomainBySlug(slug: string, signal?: AbortSignal): Promise<ShoppingDomain> {
    const { data } = await apiClient.get<ShoppingDomain>(
      `/api/domains/${encodeURIComponent(slug)}`,
      { signal },
    )
    return data
  },

  async getCategoryTree(domainSlug?: string, signal?: AbortSignal): Promise<CategoryNode[]> {
    const { data } = await apiClient.get<CategoryNode[]>('/api/categories/tree', {
      params: domainSlug ? { domain: domainSlug } : undefined,
      signal,
    })
    return data
  },

  async getHomepageConfig(signal?: AbortSignal): Promise<HomepageConfigResponse> {
    const { data } = await apiClient.get<HomepageConfigResponse>('/api/homepage', { signal })
    return data
  },

  async searchProducts(
    params: ProductQueryParams,
    signal?: AbortSignal,
  ): Promise<PaginatedResponse<ProductSummary>> {
    const { data } = await apiClient.get<PaginatedResponse<ProductSummary>>('/api/products', {
      params,
      signal,
    })
    return data
  },

  async getProductDetail(idOrSlug: string, signal?: AbortSignal): Promise<ProductDetail> {
    const { data } = await apiClient.get<ProductDetail>(
      `/api/products/${encodeURIComponent(idOrSlug)}`,
      { signal },
    )
    return data
  },

  async getRelatedProducts(idOrSlug: string, signal?: AbortSignal): Promise<ProductSummary[]> {
    const { data } = await apiClient.get<ProductSummary[]>(
      `/api/products/${encodeURIComponent(idOrSlug)}/related`,
      { signal },
    )
    return data
  },

  async getSearchSuggestions(query: string, signal?: AbortSignal): Promise<string[]> {
    const trimmed = query.trim()
    if (!trimmed) return []
    const { data } = await apiClient.get<string[]>('/api/products/suggestions', {
      params: { q: trimmed },
      signal,
    })
    return data
  },
}
