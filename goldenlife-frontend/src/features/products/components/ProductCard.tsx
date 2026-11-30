import { Link } from 'react-router-dom'
import { Eye, Heart, ShoppingBag, Star } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { ProductImage } from '@/components/common/ProductImage'
import { formatCurrency } from '@/utils/format'
import type { ProductSummary } from '@/types/catalogue'

interface ProductCardProps {
  product: ProductSummary
  wishlisted?: boolean
  onAddToCart?: (product: ProductSummary) => void
  onToggleWishlist?: (product: ProductSummary) => void
  onQuickView?: (product: ProductSummary) => void
}

export function ProductCard({
  product,
  wishlisted = false,
  onAddToCart,
  onToggleWishlist,
  onQuickView,
}: ProductCardProps) {
  const { defaultVariant } = product
  const imageSrc = product.primaryImageUrl || defaultVariant.imageUrls[0]

  return (
    <article className="gl-card-luxury group flex flex-col overflow-hidden rounded-2xl">
      {/* Product Image */}
      <div className="relative aspect-square w-full overflow-hidden bg-surface">
        <Link to={`/products/${product.slug}`} className="block h-full w-full">
          <ProductImage
            src={imageSrc}
            alt={product.name}
            fit="cover"
            className="h-full w-full transition-transform duration-500 group-hover:scale-105"
          />
        </Link>

        {typeof defaultVariant.discountPercent === 'number' &&
          defaultVariant.discountPercent > 0 && (
            <span className="absolute left-3 top-3 rounded-md bg-primary px-2 py-0.5 text-[11px] font-semibold text-primary-foreground">
              {defaultVariant.discountPercent}% OFF
            </span>
          )}

        {/* Quick Actions */}
        <div className="absolute right-2.5 top-2.5 flex flex-col gap-1.5">
          {onToggleWishlist && (
            <button
              type="button"
              onClick={() => onToggleWishlist(product)}
              aria-label={`Save ${product.name} to wishlist`}
              className={`flex h-8 w-8 items-center justify-center rounded-full border border-border bg-card/90 shadow-xs transition-colors hover:bg-accent hover:text-primary ${
                wishlisted ? 'text-destructive' : 'text-foreground'
              }`}
            >
              <Heart className={`h-4 w-4 ${wishlisted ? 'fill-current' : ''}`} />
            </button>
          )}
          {onQuickView && (
            <button
              type="button"
              onClick={() => onQuickView(product)}
              aria-label={`Quick view ${product.name}`}
              className="flex h-8 w-8 items-center justify-center rounded-full border border-border bg-card/90 text-foreground shadow-xs transition-colors hover:bg-accent hover:text-primary"
            >
              <Eye className="h-4 w-4" />
            </button>
          )}
        </div>
      </div>

      {/* Product Info */}
      <div className="flex flex-1 flex-col justify-between p-4">
        <div>
          <div className="flex items-center justify-between gap-2 text-[11px] font-medium text-muted-foreground">
            <span>{product.brand || product.categoryName}</span>
            {typeof product.rating === 'number' && (
              <span className="inline-flex items-center gap-0.5 text-foreground">
                <Star className="h-3 w-3 fill-amber-500 text-amber-500" />
                <span>{product.rating.toFixed(1)}</span>
              </span>
            )}
          </div>

          <Link to={`/products/${product.slug}`} className="mt-1 block">
            <h3 className="line-clamp-2 font-display text-sm font-semibold text-foreground group-hover:text-primary">
              {product.name}
            </h3>
          </Link>

          {defaultVariant.label && (
            <p className="mt-1 text-xs text-muted-foreground">{defaultVariant.label}</p>
          )}
        </div>

        <div className="mt-4 space-y-3">
          <div className="flex flex-wrap items-baseline gap-2">
            <span className="font-display text-base font-bold text-foreground">
              {formatCurrency(defaultVariant.sellingPrice, defaultVariant.currency)}
            </span>
            {typeof defaultVariant.mrp === 'number' &&
              defaultVariant.mrp > defaultVariant.sellingPrice && (
                <span className="text-xs text-muted-foreground line-through">
                  {formatCurrency(defaultVariant.mrp, defaultVariant.currency)}
                </span>
              )}
          </div>

          <div className="flex items-center justify-between gap-2">
            <span
              className={`text-[11px] font-medium ${
                defaultVariant.inStock ? 'text-success' : 'text-destructive'
              }`}
            >
              {defaultVariant.inStock ? 'In Stock' : 'Out of Stock'}
            </span>
          </div>

          <Button
            size="sm"
            className="w-full gap-1.5"
            disabled={!defaultVariant.inStock || !product.active}
            onClick={() => onAddToCart?.(product)}
          >
            <ShoppingBag className="h-3.5 w-3.5" />
            <span>{defaultVariant.inStock ? 'Add to Cart' : 'Unavailable'}</span>
          </Button>
        </div>
      </div>
    </article>
  )
}
