import { Link } from 'react-router-dom'
import { ArrowRight, FolderTree } from 'lucide-react'
import { ProductCard } from '@/features/products/components/ProductCard'
import { EmptyState } from '@/components/common/StateFeedback'
import { resolveMediaUrl } from '@/features/marketplace/components/HeroBannerCarousel'
import { useAddToCart } from '@/hooks/useCart'
import { useWishlist } from '@/hooks/useWishlist'
import type { HomepageSectionConfig } from '@/types/catalogue'

interface DynamicSectionRendererProps {
  section: HomepageSectionConfig
}

export function DynamicSectionRenderer({ section }: DynamicSectionRendererProps) {
  const addToCart = useAddToCart()
  const { isWishlisted, toggleWishlist } = useWishlist()

  if (!section.active) return null

  const isProductSection =
    section.type === 'PRODUCT_GRID' ||
    section.type === 'FEATURED_PRODUCTS' ||
    section.type === 'PROMOTIONAL_COLLECTION'

  const isCategorySection =
    section.type === 'FEATURED_CATEGORIES' || section.type === 'CATEGORY_GRID'

  const isBannerSection = section.type === 'BANNER' || section.type === 'MEMBERSHIP_PROMO'

  return (
    <section
      className="relative border-t border-border bg-card py-14 sm:py-16"
      style={
        section.backgroundImageUrl && !isBannerSection
          ? {
              backgroundImage: `linear-gradient(to bottom, rgba(255,253,247,0.92), rgba(248,245,236,0.96)), url(${resolveMediaUrl(section.backgroundImageUrl)})`,
              backgroundSize: 'cover',
              backgroundPosition: 'center',
            }
          : undefined
      }
    >
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
        {isBannerSection ? (
          <div className="relative overflow-hidden rounded-2xl border border-border bg-forest-deep text-white shadow-sm">
            {section.backgroundImageUrl && (
              <img
                src={resolveMediaUrl(section.backgroundImageUrl)}
                alt={section.title}
                className="absolute inset-0 h-full w-full object-cover opacity-35"
              />
            )}
            <div className="relative z-10 flex flex-col justify-between gap-6 p-8 sm:p-12 lg:flex-row lg:items-center">
              <div className="max-w-2xl">
                <span className="text-xs font-semibold uppercase tracking-widest text-gold-bright">
                  GoldenLife Spotlight
                </span>
                <h2 className="mt-2 font-display text-2xl font-bold tracking-tight sm:text-3xl">
                  {section.title}
                </h2>
                {section.subtitle && (
                  <p className="mt-2 text-base text-white/90">{section.subtitle}</p>
                )}
                {section.description && (
                  <p className="mt-2 text-sm text-white/80">{section.description}</p>
                )}
              </div>
              {section.viewAllHref && (
                <Link
                  to={section.viewAllHref}
                  className="inline-flex shrink-0 items-center gap-2 rounded-full bg-gold-hover px-6 py-3 text-sm font-semibold text-forest-deep transition-colors hover:bg-gold-bright"
                >
                  <span>Explore Now</span>
                  <ArrowRight className="h-4 w-4" />
                </Link>
              )}
            </div>
          </div>
        ) : (
          <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
            <div>
              <span className="text-xs font-semibold uppercase tracking-widest text-gold-hover">
                GoldenLife Selection
              </span>
              <h2 className="mt-1 font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
                {section.title}
              </h2>
              {section.subtitle && (
                <p className="mt-1.5 text-sm text-muted-foreground sm:text-base">
                  {section.subtitle}
                </p>
              )}
              {section.description && (
                <p className="mt-1 max-w-2xl text-sm text-muted-foreground">
                  {section.description}
                </p>
              )}
            </div>

            {section.viewAllHref && (
              <Link
                to={section.viewAllHref}
                className="inline-flex items-center gap-1.5 text-sm font-semibold text-primary hover:underline"
              >
                <span>View All</span>
                <ArrowRight className="h-4 w-4" />
              </Link>
            )}
          </div>
        )}

        {isProductSection && (
          <div className="mt-8">
            {section.products && section.products.length > 0 ? (
              <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-4">
                {section.products.map((product) => (
                  <ProductCard
                    key={product.id}
                    product={product}
                    wishlisted={isWishlisted(product.id)}
                    onToggleWishlist={toggleWishlist}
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
            ) : (
              <EmptyState
                title={`No products in ${section.title}`}
                description="Products assigned to this section in the catalogue will appear here."
              />
            )}
          </div>
        )}

        {isCategorySection && (
          <div className="mt-8">
            {section.categories && section.categories.length > 0 ? (
              <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
                {section.categories.map((cat) => (
                  <Link
                    key={cat.id}
                    to={
                      section.domainSlug
                        ? `/shop/${section.domainSlug}/${cat.slug}`
                        : `/shop?category=${cat.slug}`
                    }
                    className="gl-card-luxury group flex flex-col overflow-hidden rounded-xl"
                  >
                    <div className="aspect-square w-full overflow-hidden bg-surface">
                      {cat.imageUrl ? (
                        <img
                          src={cat.imageUrl}
                          alt={cat.name}
                          loading="lazy"
                          className="h-full w-full object-cover transition-transform duration-300 group-hover:scale-103"
                        />
                      ) : (
                        <div className="flex h-full w-full items-center justify-center text-primary">
                          <FolderTree className="h-8 w-8 stroke-[1.5]" />
                        </div>
                      )}
                    </div>
                    <div className="p-3">
                      <h3 className="font-display text-sm font-semibold text-foreground group-hover:text-primary">
                        {cat.name}
                      </h3>
                    </div>
                  </Link>
                ))}
              </div>
            ) : (
              <EmptyState
                title={`No categories in ${section.title}`}
                description="Featured categories will appear here once configured."
              />
            )}
          </div>
        )}
      </div>
    </section>
  )
}
