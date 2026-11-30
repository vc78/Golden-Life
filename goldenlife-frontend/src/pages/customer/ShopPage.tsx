import { useState } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { ChevronRight } from 'lucide-react'
import {
  useCategoryTree,
  useDomainDetail,
  useProducts,
} from '@/hooks/useCatalogue'
import { useAddToCart } from '@/hooks/useCart'
import { useWishlist } from '@/hooks/useWishlist'
import { parseProductQueryParams } from '@/features/products/utils/queryParams'
import { DynamicFilterSidebar } from '@/features/products/components/DynamicFilterSidebar'
import { CatalogueSearchBar } from '@/features/products/components/CatalogueSearchBar'
import { ProductCard } from '@/features/products/components/ProductCard'
import { ProductQuickViewModal } from '@/features/products/components/ProductQuickViewModal'
import { PaginationControls } from '@/features/products/components/PaginationControls'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'
import type { ProductSummary } from '@/types/catalogue'

const sortOptions = [
  { label: 'Relevance', value: '' },
  { label: 'Price: Low to High', value: 'price_asc' },
  { label: 'Price: High to Low', value: 'price_desc' },
  { label: 'Name: A to Z', value: 'name_asc' },
  { label: 'Name: Z to A', value: 'name_desc' },
]

export function ShopPage() {
  const { domainSlug, categorySlug } = useParams()
  const [searchParams, setSearchParams] = useSearchParams()
  const navigate = useNavigate()
  const [quickViewProduct, setQuickViewProduct] = useState<ProductSummary | null>(null)

  const queryParams = parseProductQueryParams(searchParams, domainSlug, categorySlug)

  const { data: domain } = useDomainDetail(domainSlug)
  const { data: categoryTree } = useCategoryTree(domainSlug)
  const { data, isLoading, isError, refetch } = useProducts(queryParams)
  const addToCart = useAddToCart()
  const { isWishlisted, toggleWishlist } = useWishlist()

  const heading =
    domain?.name ||
    (domainSlug ? domainSlug.replace(/-/g, ' ') : 'Marketplace Catalogue')

  const categories = domain?.categories ?? categoryTree

  function updateParams(updater: (next: URLSearchParams) => void) {
    setSearchParams((prev) => {
      const next = new URLSearchParams(prev)
      updater(next)
      return next
    })
  }

  function handleResetAll() {
    if (domainSlug) {
      navigate(`/shop/${domainSlug}`)
    } else {
      navigate('/shop')
    }
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8 lg:py-10">
      {/* Breadcrumb */}
      <nav aria-label="Breadcrumb" className="flex items-center gap-1.5 text-xs text-muted-foreground">
        <Link to="/" className="hover:text-primary">
          Home
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <Link to="/shop" className="hover:text-primary">
          Shop
        </Link>
        {domainSlug && (
          <>
            <ChevronRight className="h-3.5 w-3.5" />
            <Link
              to={`/shop/${domainSlug}`}
              className="capitalize hover:text-primary"
            >
              {domain?.name || domainSlug.replace(/-/g, ' ')}
            </Link>
          </>
        )}
        {categorySlug && (
          <>
            <ChevronRight className="h-3.5 w-3.5" />
            <span className="font-medium capitalize text-foreground">
              {categorySlug.replace(/-/g, ' ')}
            </span>
          </>
        )}
      </nav>

      {/* Domain / Catalogue Header */}
      <div className="mt-4 border-b border-border pb-6">
        <h1 className="font-display text-2xl font-bold capitalize tracking-tight text-foreground sm:text-3xl">
          {heading}
        </h1>
        {domain?.description && (
          <p className="mt-2 max-w-2xl text-sm text-muted-foreground">{domain.description}</p>
        )}
      </div>

      {/* Search & Sort Toolbar */}
      <div className="mt-6 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <CatalogueSearchBar
          initialValue={queryParams.q ?? ''}
          onSearch={(q) =>
            updateParams((next) => {
              if (q) next.set('q', q)
              else next.delete('q')
              next.set('page', '1')
            })
          }
        />

        <div className="flex items-center justify-between gap-3 sm:justify-end">
          <div className="lg:hidden">
            <DynamicFilterSidebar
              domainSlug={domainSlug}
              categories={categories}
              activeCategorySlug={queryParams.category}
              filterDefinitions={domain?.filterDefinitions}
              searchParams={searchParams}
              onUpdateParams={updateParams}
              onResetAll={handleResetAll}
            />
          </div>

          <div className="flex items-center gap-2">
            <label htmlFor="sort-select" className="text-xs font-medium text-muted-foreground">
              Sort:
            </label>
            <select
              id="sort-select"
              value={queryParams.sort ?? ''}
              onChange={(e) =>
                updateParams((next) => {
                  if (e.target.value) next.set('sort', e.target.value)
                  else next.delete('sort')
                  next.set('page', '1')
                })
              }
              className="h-10 rounded-md border border-input bg-card px-3 text-sm text-foreground focus:border-primary focus:outline-none"
            >
              {sortOptions.map((option) => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Main Discovery Layout: Sidebar + Results */}
      <div className="mt-8 flex gap-8">
        <div className="hidden lg:block">
          <DynamicFilterSidebar
            domainSlug={domainSlug}
            categories={categories}
            activeCategorySlug={queryParams.category}
            filterDefinitions={domain?.filterDefinitions}
            searchParams={searchParams}
            onUpdateParams={updateParams}
            onResetAll={handleResetAll}
          />
        </div>

        <div className="min-w-0 flex-1">
          {isLoading ? (
            <LoadingGridSkeleton count={8} />
          ) : isError ? (
            <UnavailableState
              title="Product Catalogue Unavailable"
              description="Unable to reach the Golden Life catalogue service. Once connected to the Spring Boot backend, products, domain-specific filters, and variants will load dynamically here."
              onRetry={() => refetch()}
            />
          ) : !data || data.items.length === 0 ? (
            <EmptyState
              title="No Products Found"
              description="Try adjusting your search query or clearing active filters."
            />
          ) : (
            <>
              <div className="mb-4 text-xs text-muted-foreground">
                Showing <span className="font-semibold text-foreground">{data.items.length}</span> of{' '}
                <span className="font-semibold text-foreground">{data.totalItems}</span> products
              </div>

              <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 xl:grid-cols-4">
                {data.items.map((product) => (
                  <ProductCard
                    key={product.id}
                    product={product}
                    wishlisted={isWishlisted(product.id)}
                    onToggleWishlist={toggleWishlist}
                    onQuickView={(p) => setQuickViewProduct(p)}
                    onAddToCart={(p) =>
                      addToCart.mutate({
                        productId: p.id,
                        variantId: p.defaultVariant.id,
                        quantity: 1,
                      })
                    }
                  />
                ))}
              </div>

              <PaginationControls
                page={data.page}
                totalPages={data.totalPages}
                totalItems={data.totalItems}
                onPageChange={(nextPage) =>
                  updateParams((next) => {
                    next.set('page', String(nextPage))
                  })
                }
              />
            </>
          )}
        </div>
      </div>

      <ProductQuickViewModal
        product={quickViewProduct}
        onClose={() => setQuickViewProduct(null)}
        onAddToCart={(p) =>
          addToCart.mutate({
            productId: p.id,
            variantId: p.defaultVariant.id,
            quantity: 1,
          })
        }
      />
    </div>
  )
}
