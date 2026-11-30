/**
 * Dynamic multi-category marketplace domain & catalogue contracts.
 * All structures are driven by backend API responses rather than
 * hardcoded frontend category or product definitions.
 */

export type AttributeValueType = 'TEXT' | 'NUMBER' | 'BOOLEAN' | 'LIST' | 'SPEC_TABLE'

export interface AttributeDefinition {
  key: string
  label: string
  type: AttributeValueType
  unit?: string
  displayGroup?: string
  displayOrder: number
  filterable: boolean
}

export interface FilterOption {
  label: string
  value: string
  count?: number
}

export interface FilterDefinition {
  key: string
  label: string
  type: 'SELECT' | 'MULTI_SELECT' | 'RANGE' | 'BOOLEAN'
  options?: FilterOption[]
  min?: number
  max?: number
  unit?: string
}

export interface CategoryNode {
  id: string
  name: string
  slug: string
  description?: string
  imageUrl?: string
  active: boolean
  displayOrder: number
  children?: CategoryNode[]
}

export interface ShoppingDomain {
  id: string
  name: string
  slug: string
  description: string
  imageUrl?: string
  bannerUrl?: string
  active: boolean
  displayOrder: number
  seoTitle?: string
  seoDescription?: string
  categories?: CategoryNode[]
  filterDefinitions?: FilterDefinition[]
  attributeDefinitions?: AttributeDefinition[]
}

export interface ProductVariant {
  id: string
  sku: string
  label: string
  sellingPrice: number
  mrp?: number
  discountPercent?: number
  currency: string
  inStock: boolean
  stockQuantity?: number
  imageUrls: string[]
  attributes?: Record<string, string | number | boolean>
}

export interface ProductSummary {
  id: string
  slug: string
  name: string
  brand?: string
  domainSlug: string
  domainName: string
  categorySlug: string
  categoryName: string
  primaryImageUrl?: string
  defaultVariant: ProductVariant
  rating?: number
  reviewCount?: number
  active: boolean
  membershipKitEligible?: boolean
}

export interface ProductDetail extends ProductSummary {
  description: string
  imageUrls: string[]
  variants: ProductVariant[]
  attributeDefinitions?: AttributeDefinition[]
  attributes: Record<string, string | number | boolean>
}

export interface PromoBanner {
  id: string
  title: string
  subtitle?: string
  imageUrl?: string
  mobileImageUrl?: string
  altText?: string
  campaignName?: string
  primaryCtaLabel: string
  primaryCtaHref: string
  secondaryCtaLabel?: string
  secondaryCtaHref?: string
  displayOrder: number
  active: boolean
  status?: 'DRAFT' | 'PUBLISHED' | 'SCHEDULED' | 'ARCHIVED' | string
  startDate?: string
  endDate?: string
  versionNumber?: number
  deleted?: boolean
  updatedBy?: string
  updatedAt?: string
}

export type HomepageSectionType =
  | 'FEATURED_CATEGORIES'
  | 'CATEGORY_GRID'
  | 'PRODUCT_GRID'
  | 'FEATURED_PRODUCTS'
  | 'PROMOTIONAL_COLLECTION'
  | 'MEMBERSHIP_PROMO'
  | 'BANNER'

export interface HomepageSectionConfig {
  id: string
  key: string
  title: string
  subtitle?: string
  description?: string
  backgroundImageUrl?: string
  type: HomepageSectionType
  domainSlug?: string
  viewAllHref?: string
  displayOrder: number
  active: boolean
  startDate?: string
  endDate?: string
  deleted?: boolean
  products?: ProductSummary[]
  categories?: CategoryNode[]
}

export interface HomepageConfigResponse {
  banners: PromoBanner[]
  sections: HomepageSectionConfig[]
}

export interface BannerUpsertPayload {
  title: string
  subtitle?: string
  imageUrl?: string
  mobileImageUrl?: string
  altText?: string
  campaignName?: string
  primaryCtaLabel: string
  primaryCtaHref: string
  secondaryCtaLabel?: string
  secondaryCtaHref?: string
  displayOrder: number
  active: boolean
  status?: string
  startDate?: string
  endDate?: string
  expectedVersion?: number
}

export interface BannerVersion {
  versionId: string
  bannerId: string
  versionNumber: number
  title: string
  subtitle?: string
  imageUrl?: string
  mobileImageUrl?: string
  altText?: string
  campaignName?: string
  primaryCtaLabel: string
  primaryCtaHref: string
  status: string
  active: boolean
  displayOrder: number
  actionType: string
  modifiedBy: string
  modifiedAt: string
}

export interface SectionUpsertPayload {
  key?: string
  title: string
  subtitle?: string
  description?: string
  backgroundImageUrl?: string
  type: HomepageSectionType
  domainSlug?: string
  viewAllHref?: string
  displayOrder: number
  active: boolean
  startDate?: string
  endDate?: string
}

export interface PublishingHistoryEntry {
  id: string
  contentId: string
  contentName: string
  contentType: string
  action: string
  previousStatus?: string
  newStatus?: string
  performedBy: string
  performedAt: string
  details?: string
}

export interface MediaAsset {
  id: string
  fileName: string
  originalFileName: string
  fileUrl: string
  contentType: string
  fileSizeBytes: number
  width?: number
  height?: number
  uploadedBy: string
  uploadedAt: string
  inUse: boolean
}

export interface PaginatedResponse<T> {
  items: T[]
  page: number
  pageSize: number
  totalItems: number
  totalPages: number
}

export interface ProductQueryParams {
  domain?: string
  category?: string
  q?: string
  page?: number
  pageSize?: number
  sort?: string
  inStockOnly?: boolean
  minPrice?: number
  maxPrice?: number
  filters?: Record<string, string | string[]>
}
