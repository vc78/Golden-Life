import { apiClient } from '@/services/api/client'
import type {
  AttributeDefinition,
  BannerUpsertPayload,
  BannerVersion,
  CategoryNode,
  FilterDefinition,
  HomepageConfigResponse,
  HomepageSectionConfig,
  MediaAsset,
  PaginatedResponse,
  ProductDetail,
  ProductSummary,
  PromoBanner,
  PublishingHistoryEntry,
  SectionUpsertPayload,
  ShoppingDomain,
} from '@/types/catalogue'

export interface UpsertDomainPayload {
  name: string
  slug: string
  description: string
  imageUrl?: string
  bannerUrl?: string
  active: boolean
  displayOrder: number
  seoTitle?: string
  seoDescription?: string
  attributeDefinitions?: AttributeDefinition[]
  filterDefinitions?: FilterDefinition[]
}

export interface UpsertCategoryPayload {
  domainId: string
  parentId?: string
  name: string
  slug: string
  description?: string
  imageUrl?: string
  active: boolean
  displayOrder: number
}

export interface UpsertProductPayload {
  name: string
  slug: string
  brand?: string
  domainSlug: string
  categorySlug: string
  description: string
  active: boolean
  membershipKitEligible?: boolean
  attributes: Record<string, string | number | boolean>
}

export interface UpsertVariantPayload {
  sku: string
  label: string
  sellingPrice: number
  mrp?: number
  currency: string
  inStock: boolean
  stockQuantity?: number
  imageUrls: string[]
}

/**
 * Authorized Admin Catalogue & Content Publishing API service.
 * All endpoints require ADMIN authorization enforced by Spring Security.
 */
export const adminCatalogueService = {
  async listAllDomains(signal?: AbortSignal): Promise<ShoppingDomain[]> {
    const { data } = await apiClient.get<ShoppingDomain[]>('/api/admin/domains', { signal })
    return data
  },

  async createDomain(payload: UpsertDomainPayload): Promise<ShoppingDomain> {
    const { data } = await apiClient.post<ShoppingDomain>('/api/admin/domains', payload)
    return data
  },

  async updateDomain(id: string, payload: Partial<UpsertDomainPayload>): Promise<ShoppingDomain> {
    const { data } = await apiClient.put<ShoppingDomain>(
      `/api/admin/domains/${encodeURIComponent(id)}`,
      payload,
    )
    return data
  },

  async createCategory(payload: UpsertCategoryPayload): Promise<CategoryNode> {
    const { data } = await apiClient.post<CategoryNode>('/api/admin/categories', payload)
    return data
  },

  async listAdminProducts(
    page = 1,
    q?: string,
    signal?: AbortSignal,
  ): Promise<PaginatedResponse<ProductSummary>> {
    const { data } = await apiClient.get<PaginatedResponse<ProductSummary>>('/api/admin/products', {
      params: { page, pageSize: 20, q: q || undefined },
      signal,
    })
    return data
  },

  async createProduct(payload: UpsertProductPayload): Promise<ProductDetail> {
    const { data } = await apiClient.post<ProductDetail>('/api/admin/products', payload)
    return data
  },

  async toggleProductPublish(productId: string, active: boolean): Promise<ProductSummary> {
    const { data } = await apiClient.patch<ProductSummary>(
      `/api/admin/products/${encodeURIComponent(productId)}/publish`,
      { active },
    )
    return data
  },

  async addProductVariant(
    productId: string,
    payload: UpsertVariantPayload,
  ): Promise<ProductDetail> {
    const { data } = await apiClient.post<ProductDetail>(
      `/api/admin/products/${encodeURIComponent(productId)}/variants`,
      payload,
    )
    return data
  },

  async listBanners(includeDeleted = false, signal?: AbortSignal): Promise<PromoBanner[]> {
    const { data } = await apiClient.get<PromoBanner[]>('/api/admin/homepage/banners', {
      params: { includeDeleted },
      signal,
    })
    return data
  },

  async createBanner(payload: BannerUpsertPayload): Promise<PromoBanner> {
    const { data } = await apiClient.post<PromoBanner>('/api/admin/homepage/banners', payload)
    return data
  },

  async updateBanner(id: string, payload: BannerUpsertPayload): Promise<PromoBanner> {
    const { data } = await apiClient.put<PromoBanner>(`/api/admin/homepage/banners/${id}`, payload)
    return data
  },

  async publishBanner(id: string): Promise<PromoBanner> {
    const { data } = await apiClient.post<PromoBanner>(`/api/admin/homepage/banners/${id}/publish`)
    return data
  },

  async unpublishBanner(id: string): Promise<PromoBanner> {
    const { data } = await apiClient.post<PromoBanner>(`/api/admin/homepage/banners/${id}/unpublish`)
    return data
  },

  async duplicateBanner(id: string): Promise<PromoBanner> {
    const { data } = await apiClient.post<PromoBanner>(`/api/admin/homepage/banners/${id}/duplicate`)
    return data
  },

  async undoBanner(id: string, expectedVersion?: number): Promise<PromoBanner> {
    const { data } = await apiClient.post<PromoBanner>(
      `/api/admin/homepage/banners/${id}/undo`,
      null,
      { params: expectedVersion !== undefined ? { expectedVersion } : undefined },
    )
    return data
  },

  async listBannerVersions(id: string, signal?: AbortSignal): Promise<BannerVersion[]> {
    const { data } = await apiClient.get<BannerVersion[]>(
      `/api/admin/homepage/banners/${id}/versions`,
      { signal },
    )
    return data
  },

  async restoreBannerVersion(
    id: string,
    versionId: string,
    expectedVersion?: number,
  ): Promise<PromoBanner> {
    const { data } = await apiClient.post<PromoBanner>(
      `/api/admin/homepage/banners/${id}/versions/${versionId}/restore`,
      null,
      { params: expectedVersion !== undefined ? { expectedVersion } : undefined },
    )
    return data
  },

  async softDeleteBanner(id: string): Promise<void> {
    await apiClient.delete(`/api/admin/homepage/banners/${id}`)
  },

  async restoreDeletedBanner(id: string): Promise<PromoBanner> {
    const { data } = await apiClient.post<PromoBanner>(`/api/admin/homepage/banners/${id}/restore`)
    return data
  },

  async permanentDeleteBanner(id: string): Promise<void> {
    await apiClient.delete(`/api/admin/homepage/banners/${id}/permanent`)
  },

  async listHomepageSections(
    includeDeleted = false,
    signal?: AbortSignal,
  ): Promise<HomepageSectionConfig[]> {
    const { data } = await apiClient.get<HomepageSectionConfig[]>(
      '/api/admin/homepage/sections',
      { params: { includeDeleted }, signal },
    )
    return data
  },

  async saveHomepageSection(payload: SectionUpsertPayload): Promise<HomepageSectionConfig> {
    const { data } = await apiClient.post<HomepageSectionConfig>(
      '/api/admin/homepage/sections',
      payload,
    )
    return data
  },

  async updateHomepageSection(
    id: string,
    payload: SectionUpsertPayload,
  ): Promise<HomepageSectionConfig> {
    const { data } = await apiClient.put<HomepageSectionConfig>(
      `/api/admin/homepage/sections/${id}`,
      payload,
    )
    return data
  },

  async duplicateHomepageSection(id: string): Promise<HomepageSectionConfig> {
    const { data } = await apiClient.post<HomepageSectionConfig>(
      `/api/admin/homepage/sections/${id}/duplicate`,
    )
    return data
  },

  async reorderHomepageSections(orderedIds: number[]): Promise<HomepageSectionConfig[]> {
    const { data } = await apiClient.put<HomepageSectionConfig[]>(
      '/api/admin/homepage/sections/reorder',
      orderedIds,
    )
    return data
  },

  async softDeleteHomepageSection(id: string): Promise<void> {
    await apiClient.delete(`/api/admin/homepage/sections/${id}`)
  },

  async restoreHomepageSection(id: string): Promise<HomepageSectionConfig> {
    const { data } = await apiClient.post<HomepageSectionConfig>(
      `/api/admin/homepage/sections/${id}/restore`,
    )
    return data
  },

  async permanentDeleteHomepageSection(id: string): Promise<void> {
    await apiClient.delete(`/api/admin/homepage/sections/${id}/permanent`)
  },

  async getHomepagePreview(signal?: AbortSignal): Promise<HomepageConfigResponse> {
    const { data } = await apiClient.get<HomepageConfigResponse>(
      '/api/admin/homepage/preview',
      { signal },
    )
    return data
  },

  async listPublishingHistory(
    params?: { q?: string; contentType?: string; action?: string },
    signal?: AbortSignal,
  ): Promise<PublishingHistoryEntry[]> {
    const { data } = await apiClient.get<PublishingHistoryEntry[]>('/api/admin/cms/history', {
      params,
      signal,
    })
    return data
  },

  async listMedia(
    params?: { q?: string; fromDate?: string },
    signal?: AbortSignal,
  ): Promise<MediaAsset[]> {
    const { data } = await apiClient.get<MediaAsset[]>('/api/admin/media', {
      params,
      signal,
    })
    return data
  },

  async uploadMedia(file: File, onProgress?: (pct: number) => void): Promise<MediaAsset> {
    const formData = new FormData()
    formData.append('file', file)
    const { data } = await apiClient.post<MediaAsset>('/api/admin/media/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      onUploadProgress: (evt) => {
        if (onProgress && evt.total) {
          onProgress(Math.round((evt.loaded * 100) / evt.total))
        }
      },
    })
    return data
  },

  async deleteMedia(id: string): Promise<void> {
    await apiClient.delete(`/api/admin/media/${id}`)
  },
}
