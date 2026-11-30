import { Link } from 'react-router-dom'
import { ArrowRight, Package, ShoppingBag, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import type { ProductSummary } from '@/types/catalogue'

interface ProductQuickViewModalProps {
  product: ProductSummary | null
  onClose: () => void
  onAddToCart?: (product: ProductSummary) => void
}

function formatPrice(amount: number, currency: string) {
  try {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: currency || 'INR',
      maximumFractionDigits: 2,
    }).format(amount)
  } catch {
    return `${currency} ${amount}`
  }
}

export function ProductQuickViewModal({
  product,
  onClose,
  onAddToCart,
}: ProductQuickViewModalProps) {
  if (!product) return null

  const { defaultVariant } = product
  const imageSrc = product.primaryImageUrl || defaultVariant.imageUrls[0]

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4"
      role="dialog"
      aria-modal="true"
      aria-label={`Quick view: ${product.name}`}
    >
      <div
        className="fixed inset-0 bg-foreground/40 backdrop-blur-xs"
        onClick={onClose}
      />
      <div className="relative z-10 grid w-full max-w-2xl overflow-hidden rounded-2xl border border-border bg-card shadow-xl sm:grid-cols-2">
        <button
          type="button"
          onClick={onClose}
          aria-label="Close quick view"
          className="absolute right-3 top-3 z-10 flex h-8 w-8 items-center justify-center rounded-full border border-border bg-card text-foreground hover:bg-surface"
        >
          <X className="h-4 w-4" />
        </button>

        <div className="aspect-square bg-surface">
          {imageSrc ? (
            <img
              src={imageSrc}
              alt={product.name}
              className="h-full w-full object-cover"
            />
          ) : (
            <div className="flex h-full w-full items-center justify-center text-muted-foreground">
              <Package className="h-12 w-12 stroke-[1.5]" />
            </div>
          )}
        </div>

        <div className="flex flex-col justify-between p-6">
          <div>
            <span className="text-xs font-medium text-muted-foreground">
              {product.brand ? `${product.brand} · ` : ''}
              {product.categoryName}
            </span>
            <h2 className="mt-1.5 font-display text-xl font-bold text-foreground">
              {product.name}
            </h2>
            {defaultVariant.label && (
              <p className="mt-1 text-sm text-muted-foreground">{defaultVariant.label}</p>
            )}
            <div className="mt-4 flex items-baseline gap-2.5">
              <span className="font-display text-2xl font-bold text-foreground">
                {formatPrice(defaultVariant.sellingPrice, defaultVariant.currency)}
              </span>
              {typeof defaultVariant.mrp === 'number' &&
                defaultVariant.mrp > defaultVariant.sellingPrice && (
                  <span className="text-sm text-muted-foreground line-through">
                    {formatPrice(defaultVariant.mrp, defaultVariant.currency)}
                  </span>
                )}
            </div>
            <p
              className={`mt-2 text-xs font-semibold ${
                defaultVariant.inStock ? 'text-success' : 'text-destructive'
              }`}
            >
              {defaultVariant.inStock ? 'In Stock' : 'Out of Stock'}
            </p>
          </div>

          <div className="mt-6 space-y-2.5">
            <Button
              className="w-full gap-2"
              disabled={!defaultVariant.inStock || !product.active}
              onClick={() => {
                onAddToCart?.(product)
                onClose()
              }}
            >
              <ShoppingBag className="h-4 w-4" />
              <span>{defaultVariant.inStock ? 'Add to Cart' : 'Unavailable'}</span>
            </Button>

            <Link to={`/products/${product.slug}`} onClick={onClose} className="block">
              <Button variant="outline" className="w-full gap-1.5">
                <span>View Full Details</span>
                <ArrowRight className="h-4 w-4" />
              </Button>
            </Link>
          </div>
        </div>
      </div>
    </div>
  )
}
