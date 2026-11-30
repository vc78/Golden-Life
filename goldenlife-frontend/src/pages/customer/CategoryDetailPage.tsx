import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ChevronRight, Search } from 'lucide-react'
import { getSampleCategoryBySlug } from '@/data/sampleCatalogue'
import { useDomainDetail } from '@/hooks/useCatalogue'
import { ProductTypeCard } from '@/features/products/components/ProductTypeCard'
import { EmptyState, UnavailableState } from '@/components/common/StateFeedback'

export function CategoryDetailPage() {
  const { categorySlug = '' } = useParams()
  const [filterQuery, setFilterQuery] = useState('')

  const { data: domain } = useDomainDetail(categorySlug)
  const sampleCategory = getSampleCategoryBySlug(categorySlug)

  const categoryName = domain?.name ?? sampleCategory?.name
  const categoryDescription = domain?.description ?? sampleCategory?.description
  const categoryBanner = domain?.bannerUrl ?? domain?.imageUrl ?? sampleCategory?.imageUrl

  const productTypes =
    domain?.categories && domain.categories.length > 0
      ? domain.categories.map((c) => ({
          id: c.id,
          slug: c.slug,
          name: c.name,
          imageUrl:
            c.imageUrl ||
            sampleCategory?.productTypes.find((pt) => pt.slug === c.slug)?.imageUrl ||
            '',
        }))
      : sampleCategory?.productTypes ?? []

  if (!categoryName) {
    return (
      <div className="mx-auto max-w-4xl px-4 py-12 sm:px-6 lg:px-8">
        <UnavailableState
          title="Category Not Found"
          description="The requested category could not be located in the GoldenLife catalogue."
        />
      </div>
    )
  }

  const filteredTypes = productTypes.filter((pt) =>
    pt.name.toLowerCase().includes(filterQuery.trim().toLowerCase()),
  )

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8 lg:py-12">
      {/* Breadcrumb */}
      <nav aria-label="Breadcrumb" className="flex items-center gap-1.5 text-xs text-muted-foreground">
        <Link to="/" className="hover:text-primary">
          Home
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <Link to="/categories" className="hover:text-primary">
          Categories
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <span className="font-semibold text-foreground">{categoryName}</span>
      </nav>

      {/* Category Banner */}
      <section className="mt-5 overflow-hidden rounded-3xl border border-gold-border/70 bg-card shadow-xs">
        <div className="grid items-center gap-6 p-6 sm:p-8 lg:grid-cols-12">
          <div className="lg:col-span-8">
            <span className="inline-block rounded-full border border-gold-border bg-gold-soft px-3 py-1 text-[11px] font-semibold text-gold-foreground">
              {productTypes.length} Product Types
            </span>
            <h1 className="mt-3 font-display text-3xl font-bold tracking-tight text-foreground sm:text-4xl">
              {categoryName}
            </h1>
            {categoryDescription && (
              <p className="mt-2 max-w-2xl text-sm leading-relaxed text-muted-foreground sm:text-base">
                {categoryDescription}
              </p>
            )}
          </div>

          {categoryBanner && (
            <div className="lg:col-span-4">
              <div className="aspect-[16/10] overflow-hidden rounded-2xl border border-border bg-surface">
                <img
                  src={categoryBanner}
                  alt={categoryName}
                  className="h-full w-full object-cover"
                />
              </div>
            </div>
          )}
        </div>
      </section>

      {/* Search within category */}
      <div className="mt-8 flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <h2 className="font-display text-xl font-bold text-foreground">
          Browse {categoryName} Varieties
        </h2>

        <div className="relative w-full sm:w-72">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <input
            type="search"
            value={filterQuery}
            onChange={(e) => setFilterQuery(e.target.value)}
            placeholder={`Search in ${categoryName}...`}
            className="h-10 w-full rounded-xl border border-input bg-card pl-9 pr-3 text-sm text-foreground focus:border-primary focus:outline-none"
          />
        </div>
      </div>

      {/* Product Types Grid */}
      <div className="mt-6">
        {filteredTypes.length === 0 ? (
          <EmptyState
            title="No Matching Varieties"
            description={`No product types matched "${filterQuery}" in ${categoryName}.`}
          />
        ) : (
          <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6">
            {filteredTypes.map((pt) => (
              <ProductTypeCard
                key={pt.id}
                categorySlug={categorySlug}
                typeSlug={pt.slug}
                name={pt.name}
                imageUrl={pt.imageUrl}
              />
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
