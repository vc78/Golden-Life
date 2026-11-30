import type { ProductQueryParams } from '@/types/catalogue'

const RESERVED_KEYS = new Set(['q', 'category', 'sort', 'page', 'inStockOnly', 'minPrice', 'maxPrice'])

export function parseProductQueryParams(
  searchParams: URLSearchParams,
  domainSlug?: string,
  categorySlug?: string,
): ProductQueryParams {
  const pageRaw = Number(searchParams.get('page'))
  const minPriceRaw = searchParams.get('minPrice')
  const maxPriceRaw = searchParams.get('maxPrice')

  const filters: Record<string, string | string[]> = {}
  searchParams.forEach((value, key) => {
    if (RESERVED_KEYS.has(key) || !value) return
    const existing = filters[key]
    if (existing === undefined) {
      filters[key] = value
    } else if (Array.isArray(existing)) {
      existing.push(value)
    } else {
      filters[key] = [existing, value]
    }
  })

  return {
    domain: domainSlug,
    category: categorySlug || searchParams.get('category') || undefined,
    q: searchParams.get('q') || undefined,
    sort: searchParams.get('sort') || undefined,
    page: Number.isFinite(pageRaw) && pageRaw > 0 ? pageRaw : 1,
    pageSize: 24,
    inStockOnly: searchParams.get('inStockOnly') === 'true' ? true : undefined,
    minPrice: minPriceRaw && !Number.isNaN(Number(minPriceRaw)) ? Number(minPriceRaw) : undefined,
    maxPrice: maxPriceRaw && !Number.isNaN(Number(maxPriceRaw)) ? Number(maxPriceRaw) : undefined,
    filters: Object.keys(filters).length > 0 ? filters : undefined,
  }
}
