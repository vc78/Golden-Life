import { Link } from 'react-router-dom'
import { ArrowRight, Heart } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useWishlist } from '@/hooks/useWishlist'
import { useAddToCart } from '@/hooks/useCart'
import { ProductCard } from '@/features/products/components/ProductCard'

export function WishlistPage() {
  const { items, toggleWishlist } = useWishlist()
  const addToCart = useAddToCart()

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8 lg:py-12">
      <div className="border-b border-border pb-6">
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          My Wishlist
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Saved products for quick reordering and comparison.
        </p>
      </div>

      <div className="mt-8">
        {items.length === 0 ? (
          <div className="rounded-2xl border border-border bg-card p-10 text-center">
            <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-full bg-gold-soft text-gold">
              <Heart className="h-6 w-6" />
            </div>
            <h2 className="mt-4 font-display text-lg font-semibold text-foreground">
              Your wishlist is empty
            </h2>
            <p className="mx-auto mt-2 max-w-md text-sm text-muted-foreground">
              Save products while browsing the GoldenLife catalogue to keep track of your favorites.
            </p>
            <Link to="/shop" className="mt-6 inline-block">
              <Button className="gap-2 rounded-xl">
                <span>Explore Products</span>
                <ArrowRight className="h-4 w-4" />
              </Button>
            </Link>
          </div>
        ) : (
          <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-4">
            {items.map((product) => (
              <ProductCard
                key={product.id}
                product={product}
                wishlisted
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
        )}
      </div>
    </div>
  )
}
