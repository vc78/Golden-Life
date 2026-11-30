import { useQuery } from '@tanstack/react-query'
import { catalogueService } from '@/services/catalogue/catalogueService'
import type { ProductQueryParams } from '@/types/catalogue'

export const catalogueKeys = {
  all: ['catalogue'] as const,
  domains: () => [...catalogueKeys.all, 'domains'] as const,
  domain: (slug: string) => [...catalogueKeys.all, 'domain', slug] as const,
  categoryTree: (domainSlug?: string) =>
    [...catalogueKeys.all, 'categoryTree', domainSlug ?? 'all'] as const,
  homepage: () => [...catalogueKeys.all, 'homepage'] as const,
  products: (params: ProductQueryParams) => [...catalogueKeys.all, 'products', params] as const,
  productDetail: (idOrSlug: string) => [...catalogueKeys.all, 'product', idOrSlug] as const,
  suggestions: (query: string) => [...catalogueKeys.all, 'suggestions', query] as const,
}

export function useDomains() {
  return useQuery({
    queryKey: catalogueKeys.domains(),
    queryFn: ({ signal }) => catalogueService.getActiveDomains(signal),
    staleTime: 5 * 60 * 1000,
    retry: false,
  })
}

export function useDomainDetail(slug: string | undefined) {
  return useQuery({
    queryKey: catalogueKeys.domain(slug ?? ''),
    queryFn: ({ signal }) => catalogueService.getDomainBySlug(slug!, signal),
    enabled: Boolean(slug),
    staleTime: 5 * 60 * 1000,
    retry: false,
  })
}

export function useCategoryTree(domainSlug?: string) {
  return useQuery({
    queryKey: catalogueKeys.categoryTree(domainSlug),
    queryFn: ({ signal }) => catalogueService.getCategoryTree(domainSlug, signal),
    staleTime: 5 * 60 * 1000,
    retry: false,
  })
}

export function useHomepageConfig() {
  return useQuery({
    queryKey: catalogueKeys.homepage(),
    queryFn: ({ signal }) => catalogueService.getHomepageConfig(signal),
    staleTime: 2 * 60 * 1000,
    retry: false,
  })
}

export function useProducts(params: ProductQueryParams) {
  return useQuery({
    queryKey: catalogueKeys.products(params),
    queryFn: ({ signal }) => catalogueService.searchProducts(params, signal),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function useSearchSuggestions(query: string) {
  return useQuery({
    queryKey: catalogueKeys.suggestions(query),
    queryFn: ({ signal }) => catalogueService.getSearchSuggestions(query, signal),
    enabled: query.trim().length >= 2,
    staleTime: 30 * 1000,
    retry: false,
  })
}

export function useProductDetail(idOrSlug: string | undefined) {
  return useQuery({
    queryKey: catalogueKeys.productDetail(idOrSlug ?? ''),
    queryFn: ({ signal }) => catalogueService.getProductDetail(idOrSlug!, signal),
    enabled: Boolean(idOrSlug),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function useRelatedProducts(idOrSlug: string | undefined) {
  return useQuery({
    queryKey: [...catalogueKeys.productDetail(idOrSlug ?? ''), 'related'] as const,
    queryFn: ({ signal }) => catalogueService.getRelatedProducts(idOrSlug!, signal),
    enabled: Boolean(idOrSlug),
    staleTime: 2 * 60 * 1000,
    retry: false,
  })
}
