import { Link } from 'react-router-dom'
import { ArrowRight } from 'lucide-react'
import { useDomains } from '@/hooks/useCatalogue'
import { LoadingGridSkeleton, UnavailableState } from '@/components/common/StateFeedback'

export function CategoriesPage() {
  const { data: domains, isLoading, isError, refetch } = useDomains()

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8 lg:py-12">
      <div className="border-b border-border pb-6">
        <span className="text-xs font-semibold uppercase tracking-widest text-gold-hover">
          8 Departments · 96 Product Types
        </span>
        <h1 className="mt-1.5 font-display text-3xl font-bold tracking-tight text-foreground sm:text-4xl">
          Product Categories
        </h1>
        <p className="mt-2 max-w-2xl text-sm text-muted-foreground">
          Select a category to explore all product types and individual items.
        </p>
      </div>

      <div className="mt-8">
        {isLoading ? (
          <LoadingGridSkeleton count={8} />
        ) : isError || !domains || domains.length === 0 ? (
          <UnavailableState
            title="Categories Unavailable"
            description="Unable to load marketplace categories."
            onRetry={() => refetch()}
          />
        ) : (
          <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {domains.map((domain) => (
              <div
                key={domain.id}
                className="gl-card-luxury flex flex-col overflow-hidden rounded-2xl"
              >
                <Link
                  to={`/categories/${domain.slug}`}
                  className="aspect-[4/3] w-full overflow-hidden bg-surface"
                >
                  {domain.imageUrl && (
                    <img
                      src={domain.imageUrl}
                      alt={domain.name}
                      loading="lazy"
                      className="h-full w-full object-cover transition-transform duration-500 hover:scale-105"
                    />
                  )}
                </Link>
                <div className="flex flex-1 flex-col justify-between p-5">
                  <div>
                    <Link
                      to={`/categories/${domain.slug}`}
                      className="font-display text-lg font-bold text-foreground hover:text-primary"
                    >
                      {domain.name}
                    </Link>
                    <p className="mt-1 text-xs leading-relaxed text-muted-foreground">
                      {domain.description}
                    </p>
                    {domain.categories && domain.categories.length > 0 && (
                      <div className="mt-3 flex flex-wrap gap-1.5">
                        {domain.categories.slice(0, 4).map((pt) => (
                          <Link
                            key={pt.id}
                            to={`/shop/${domain.slug}/${pt.slug}`}
                            className="rounded-full border border-border bg-surface px-2.5 py-0.5 text-[11px] font-medium text-foreground hover:border-gold hover:bg-gold-soft"
                          >
                            {pt.name}
                          </Link>
                        ))}
                      </div>
                    )}
                  </div>

                  <Link
                    to={`/categories/${domain.slug}`}
                    className="mt-4 inline-flex items-center gap-1 text-xs font-semibold text-primary hover:underline"
                  >
                    <span>Explore all {domain.categories?.length ?? 0} types</span>
                    <ArrowRight className="h-3.5 w-3.5" />
                  </Link>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
