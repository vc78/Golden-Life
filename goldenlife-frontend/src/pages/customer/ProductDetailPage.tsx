import { useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router-dom'
import {
  CheckCircle2,
  ChevronRight,
  Heart,
  MapPin,
  Minus,
  Package,
  Plus,
  ShoppingBag,
  Star,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useProductDetail, useRelatedProducts } from '@/hooks/useCatalogue'
import { useAddToCart } from '@/hooks/useCart'
import { cartService } from '@/services/cart/cartService'
import { DynamicAttributePanel } from '@/features/products/components/DynamicAttributePanel'
import { ProductCard } from '@/features/products/components/ProductCard'
import {
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'
import { formatCurrency } from '@/utils/format'
import type { ServiceabilityResponse } from '@/types/cart'

export function ProductDetailPage() {
  const { id } = useParams()
  const { data: product, isLoading, isError, refetch } = useProductDetail(id)
  const { data: relatedProducts } = useRelatedProducts(id)
  const addToCart = useAddToCart()

  const [selectedVariantId, setSelectedVariantId] = useState<string | null>(null)
  const [selectedImageIndex, setSelectedImageIndex] = useState(0)
  const [quantity, setQuantity] = useState(1)
  const [cartFeedback, setCartFeedback] = useState<string | null>(null)
  const [pincode, setPincode] = useState('')
  const [serviceability, setServiceability] = useState<ServiceabilityResponse | null>(null)
  const [serviceabilityError, setServiceabilityError] = useState<string | null>(null)
  const [checkingPincode, setCheckingPincode] = useState(false)

  if (isLoading) {
    return (
      <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
        <LoadingGridSkeleton count={2} columnsClass="grid-cols-1 md:grid-cols-2" />
      </div>
    )
  }

  if (isError || !product) {
    return (
      <div className="mx-auto max-w-4xl px-4 py-12 sm:px-6 lg:px-8">
        <UnavailableState
          title="Product Details Unavailable"
          description="Unable to load this product from the Golden Life catalogue service. Please verify backend connectivity and try again."
          onRetry={() => refetch()}
        />
      </div>
    )
  }

  const activeVariant =
    product.variants.find((v) => v.id === selectedVariantId) ?? product.defaultVariant

  const galleryImages = Array.from(
    new Set([
      ...(activeVariant.imageUrls ?? []),
      ...(product.imageUrls ?? []),
      ...(product.primaryImageUrl ? [product.primaryImageUrl] : []),
    ]),
  )

  const currentImage = galleryImages[selectedImageIndex] ?? galleryImages[0]
  const mergedAttributes = {
    ...product.attributes,
    ...(activeVariant.attributes ?? {}),
  }

  const maxStock =
    typeof activeVariant.stockQuantity === 'number' && activeVariant.stockQuantity > 0
      ? activeVariant.stockQuantity
      : 99

  async function handleAddToCart() {
    if (!product) return
    setCartFeedback(null)
    try {
      await addToCart.mutateAsync({
        productId: product.id,
        variantId: activeVariant.id,
        quantity,
      })
      setCartFeedback('Added to your shopping cart.')
    } catch {
      setCartFeedback('Unable to add item — cart service is currently unavailable.')
    }
  }

  async function handleCheckPincode(e: FormEvent) {
    e.preventDefault()
    if (!product || !pincode.trim()) return
    setCheckingPincode(true)
    setServiceabilityError(null)
    setServiceability(null)
    try {
      const result = await cartService.checkServiceability(pincode.trim(), product.id)
      setServiceability(result)
    } catch {
      setServiceabilityError('Delivery serviceability check is currently unavailable.')
    } finally {
      setCheckingPincode(false)
    }
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8 lg:py-10">
      {/* Breadcrumb */}
      <nav aria-label="Breadcrumb" className="flex flex-wrap items-center gap-1.5 text-xs text-muted-foreground">
        <Link to="/" className="hover:text-primary">
          Home
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <Link to={`/shop/${product.domainSlug}`} className="hover:text-primary">
          {product.domainName}
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <Link
          to={`/shop/${product.domainSlug}/${product.categorySlug}`}
          className="hover:text-primary"
        >
          {product.categoryName}
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <span className="font-medium text-foreground">{product.name}</span>
      </nav>

      {/* Primary Product Section */}
      <div className="mt-6 grid gap-10 lg:grid-cols-12">
        {/* Image Gallery */}
        <div className="lg:col-span-6">
          <div className="aspect-square overflow-hidden rounded-2xl border border-border bg-card">
            {currentImage ? (
              <img
                src={currentImage}
                alt={product.name}
                className="h-full w-full object-cover"
              />
            ) : (
              <div className="flex h-full w-full items-center justify-center bg-surface text-muted-foreground">
                <Package className="h-16 w-16 stroke-[1.5]" />
              </div>
            )}
          </div>

          {galleryImages.length > 1 && (
            <div className="mt-3 flex gap-2.5 overflow-x-auto pb-1">
              {galleryImages.map((imgUrl, idx) => (
                <button
                  key={`${imgUrl}-${idx}`}
                  type="button"
                  onClick={() => setSelectedImageIndex(idx)}
                  className={`h-16 w-16 shrink-0 overflow-hidden rounded-lg border transition-colors ${
                    selectedImageIndex === idx
                      ? 'border-primary ring-2 ring-primary/20'
                      : 'border-border hover:border-secondary'
                  }`}
                >
                  <img
                    src={imgUrl}
                    alt={`${product.name} view ${idx + 1}`}
                    loading="lazy"
                    className="h-full w-full object-cover"
                  />
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Product Purchase Info */}
        <div className="lg:col-span-6">
          <div className="flex flex-wrap items-center gap-2 text-xs font-medium text-muted-foreground">
            {product.brand && <span className="text-primary">{product.brand}</span>}
            {product.brand && <span>·</span>}
            <span>SKU: {activeVariant.sku}</span>
            {typeof product.rating === 'number' && (
              <>
                <span>·</span>
                <span className="inline-flex items-center gap-1 text-foreground">
                  <Star className="h-3.5 w-3.5 fill-amber-500 text-amber-500" />
                  <span>{product.rating.toFixed(1)}</span>
                  {typeof product.reviewCount === 'number' && (
                    <span className="text-muted-foreground">({product.reviewCount})</span>
                  )}
                </span>
              </>
            )}
          </div>

          <h1 className="mt-2 font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
            {product.name}
          </h1>

          {/* Pricing */}
          <div className="mt-4 flex flex-wrap items-baseline gap-3">
            <span className="font-display text-3xl font-bold text-foreground">
              {formatCurrency(activeVariant.sellingPrice, activeVariant.currency)}
            </span>
            {typeof activeVariant.mrp === 'number' &&
              activeVariant.mrp > activeVariant.sellingPrice && (
                <span className="text-base text-muted-foreground line-through">
                  {formatCurrency(activeVariant.mrp, activeVariant.currency)}
                </span>
              )}
            {typeof activeVariant.discountPercent === 'number' &&
              activeVariant.discountPercent > 0 && (
                <span className="rounded-md bg-accent px-2 py-0.5 text-xs font-semibold text-primary">
                  {activeVariant.discountPercent}% OFF
                </span>
              )}
          </div>

          <p
            className={`mt-2 text-sm font-semibold ${
              activeVariant.inStock ? 'text-success' : 'text-destructive'
            }`}
          >
            {activeVariant.inStock ? 'In Stock' : 'Currently Out of Stock'}
          </p>

          {/* Variant Selector */}
          {product.variants.length > 1 && (
            <div className="mt-6">
              <h2 className="text-xs font-semibold uppercase tracking-wider text-muted-foreground">
                Select Variant
              </h2>
              <div className="mt-2.5 flex flex-wrap gap-2">
                {product.variants.map((variant) => {
                  const isSelected = variant.id === activeVariant.id
                  return (
                    <button
                      key={variant.id}
                      type="button"
                      onClick={() => {
                        setSelectedVariantId(variant.id)
                        setSelectedImageIndex(0)
                        setQuantity(1)
                      }}
                      className={`rounded-lg border px-3.5 py-2 text-sm font-medium transition-colors ${
                        isSelected
                          ? 'border-primary bg-accent text-primary'
                          : 'border-border bg-card text-foreground hover:border-secondary'
                      }`}
                    >
                      {variant.label}
                    </button>
                  )
                })}
              </div>
            </div>
          )}

          {/* Quantity & Actions */}
          <div className="mt-6 flex flex-wrap items-center gap-3">
            <div className="flex items-center rounded-md border border-border bg-card">
              <button
                type="button"
                aria-label="Decrease quantity"
                onClick={() => setQuantity((q) => Math.max(1, q - 1))}
                className="flex h-10 w-10 items-center justify-center text-foreground hover:bg-surface"
              >
                <Minus className="h-4 w-4" />
              </button>
              <span className="w-10 text-center text-sm font-semibold text-foreground">
                {quantity}
              </span>
              <button
                type="button"
                aria-label="Increase quantity"
                onClick={() => setQuantity((q) => Math.min(maxStock, q + 1))}
                className="flex h-10 w-10 items-center justify-center text-foreground hover:bg-surface"
              >
                <Plus className="h-4 w-4" />
              </button>
            </div>

            <Button
              size="lg"
              className="flex-1 gap-2 sm:flex-none sm:px-8"
              disabled={!activeVariant.inStock || !product.active || addToCart.isPending}
              onClick={handleAddToCart}
            >
              <ShoppingBag className="h-4 w-4" />
              <span>
                {addToCart.isPending
                  ? 'Adding...'
                  : activeVariant.inStock
                    ? 'Add to Cart'
                    : 'Unavailable'}
              </span>
            </Button>

            <Button variant="outline" size="icon" aria-label="Save to wishlist">
              <Heart className="h-4 w-4" />
            </Button>
          </div>

          {cartFeedback && (
            <p className="mt-3 flex items-center gap-1.5 text-sm font-medium text-primary">
              <CheckCircle2 className="h-4 w-4" />
              <span>{cartFeedback}</span>
            </p>
          )}

          {/* Delivery Serviceability */}
          <div className="mt-8 rounded-xl border border-border bg-card p-4">
            <h2 className="flex items-center gap-1.5 text-sm font-semibold text-foreground">
              <MapPin className="h-4 w-4 text-primary" />
              <span>Check Delivery Serviceability</span>
            </h2>
            <form onSubmit={handleCheckPincode} className="mt-3 flex gap-2">
              <input
                type="text"
                value={pincode}
                onChange={(e) => setPincode(e.target.value)}
                placeholder="Enter postal / PIN code"
                className="h-9 flex-1 rounded-md border border-input bg-background px-3 text-sm text-foreground placeholder:text-muted-foreground focus:border-primary focus:outline-none"
              />
              <Button type="submit" variant="outline" size="sm" disabled={checkingPincode}>
                {checkingPincode ? 'Checking...' : 'Check'}
              </Button>
            </form>
            {serviceability && (
              <p
                className={`mt-2 text-xs font-medium ${
                  serviceability.serviceable ? 'text-success' : 'text-destructive'
                }`}
              >
                {serviceability.message}
              </p>
            )}
            {serviceabilityError && (
              <p className="mt-2 text-xs text-muted-foreground">{serviceabilityError}</p>
            )}
          </div>

          {/* Description */}
          {product.description && (
            <div className="mt-8 border-t border-border pt-6">
              <h2 className="font-display text-base font-bold text-foreground">
                Product Description
              </h2>
              <p className="mt-2 text-sm leading-relaxed text-muted-foreground">
                {product.description}
              </p>
            </div>
          )}
        </div>
      </div>

      {/* Domain-Specific Specifications */}
      <section className="mt-12">
        <h2 className="mb-4 font-display text-xl font-bold text-foreground">
          Product Specifications
        </h2>
        <DynamicAttributePanel
          attributeDefinitions={product.attributeDefinitions}
          attributes={mergedAttributes}
        />
      </section>

      {/* Related Products */}
      {relatedProducts && relatedProducts.length > 0 && (
        <section className="mt-14 border-t border-border pt-10">
          <h2 className="font-display text-xl font-bold text-foreground">
            Related Products
          </h2>
          <div className="mt-6 grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-4">
            {relatedProducts.map((rel) => (
              <ProductCard key={rel.id} product={rel} />
            ))}
          </div>
        </section>
      )}
    </div>
  )
}
