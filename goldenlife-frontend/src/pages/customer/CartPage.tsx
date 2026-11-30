import { useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import {
  ArrowRight,
  Minus,
  Package,
  Plus,
  ShoppingBag,
  Tag,
  Trash2,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  useApplyCoupon,
  useCart,
  useRemoveCartItem,
  useRemoveCoupon,
  useUpdateCartQuantity,
} from '@/hooks/useCart'
import {
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'
import { formatCurrency } from '@/utils/format'

export function CartPage() {
  const { data: cart, isLoading, isError, refetch } = useCart()
  const updateQuantity = useUpdateCartQuantity()
  const removeItem = useRemoveCartItem()
  const applyCoupon = useApplyCoupon()
  const removeCoupon = useRemoveCoupon()

  const [couponInput, setCouponInput] = useState('')
  const [couponError, setCouponError] = useState<string | null>(null)

  async function handleApplyCoupon(e: FormEvent) {
    e.preventDefault()
    const code = couponInput.trim()
    if (!code) return
    setCouponError(null)
    try {
      await applyCoupon.mutateAsync(code)
      setCouponInput('')
    } catch {
      setCouponError('Unable to apply coupon. Verify the code or try again.')
    }
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8 lg:py-12">
      <div className="border-b border-border pb-6">
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          Shopping Cart
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Review your selected items, quantities, and backend-verified totals before checkout.
        </p>
      </div>

      <div className="mt-8">
        {isLoading ? (
          <LoadingGridSkeleton count={3} columnsClass="grid-cols-1" />
        ) : isError ? (
          <UnavailableState
            title="Shopping Cart Unavailable"
            description="Unable to reach the Golden Life cart service. Once connected to the Spring Boot backend, your cart items, taxes, and delivery charges will load here."
            onRetry={() => refetch()}
          />
        ) : !cart || cart.items.length === 0 ? (
          <div className="rounded-xl border border-border bg-card p-10 text-center">
            <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-full bg-accent text-primary">
              <ShoppingBag className="h-6 w-6" />
            </div>
            <h2 className="mt-4 font-display text-lg font-semibold text-foreground">
              Your cart is empty
            </h2>
            <p className="mx-auto mt-2 max-w-md text-sm text-muted-foreground">
              Explore our multi-category marketplace to add products to your cart.
            </p>
            <Link to="/shop" className="mt-6 inline-block">
              <Button className="gap-2">
                <span>Browse Marketplace</span>
                <ArrowRight className="h-4 w-4" />
              </Button>
            </Link>
          </div>
        ) : (
          <div className="grid gap-8 lg:grid-cols-12">
            {/* Cart Line Items */}
            <div className="space-y-4 lg:col-span-8">
              {cart.items.map((item) => (
                <div
                  key={item.id}
                  className="flex flex-col gap-4 rounded-xl border border-border bg-card p-4 sm:flex-row sm:items-center sm:justify-between"
                >
                  <div className="flex items-start gap-4">
                    <Link
                      to={`/products/${item.productSlug}`}
                      className="h-20 w-20 shrink-0 overflow-hidden rounded-lg border border-border bg-surface"
                    >
                      {item.imageUrl ? (
                        <img
                          src={item.imageUrl}
                          alt={item.productName}
                          className="h-full w-full object-cover"
                        />
                      ) : (
                        <div className="flex h-full w-full items-center justify-center text-muted-foreground">
                          <Package className="h-6 w-6" />
                        </div>
                      )}
                    </Link>

                    <div>
                      <span className="inline-block rounded bg-accent px-2 py-0.5 text-[10px] font-semibold uppercase tracking-wider text-primary">
                        {item.domainName}
                      </span>
                      <Link
                        to={`/products/${item.productSlug}`}
                        className="mt-1 block font-display text-base font-semibold text-foreground hover:text-primary"
                      >
                        {item.productName}
                      </Link>
                      <p className="mt-0.5 text-xs text-muted-foreground">
                        {item.variantLabel} · SKU: {item.sku}
                      </p>
                      <p className="mt-1 text-sm font-semibold text-foreground">
                        {formatCurrency(item.unitPrice, item.currency)}
                      </p>
                    </div>
                  </div>

                  <div className="flex items-center justify-between gap-4 sm:justify-end">
                    <div className="flex items-center rounded-md border border-border bg-background">
                      <button
                        type="button"
                        aria-label={`Decrease quantity of ${item.productName}`}
                        disabled={item.quantity <= 1 || updateQuantity.isPending}
                        onClick={() =>
                          updateQuantity.mutate({
                            itemId: item.id,
                            quantity: item.quantity - 1,
                          })
                        }
                        className="flex h-9 w-9 items-center justify-center text-foreground hover:bg-surface disabled:opacity-40"
                      >
                        <Minus className="h-3.5 w-3.5" />
                      </button>
                      <span className="w-9 text-center text-sm font-semibold">
                        {item.quantity}
                      </span>
                      <button
                        type="button"
                        aria-label={`Increase quantity of ${item.productName}`}
                        disabled={updateQuantity.isPending}
                        onClick={() =>
                          updateQuantity.mutate({
                            itemId: item.id,
                            quantity: item.quantity + 1,
                          })
                        }
                        className="flex h-9 w-9 items-center justify-center text-foreground hover:bg-surface disabled:opacity-40"
                      >
                        <Plus className="h-3.5 w-3.5" />
                      </button>
                    </div>

                    <div className="text-right">
                      <p className="font-display text-base font-bold text-foreground">
                        {formatCurrency(item.lineTotal, item.currency)}
                      </p>
                    </div>

                    <Button
                      variant="ghost"
                      size="icon"
                      aria-label={`Remove ${item.productName}`}
                      disabled={removeItem.isPending}
                      onClick={() => removeItem.mutate(item.id)}
                    >
                      <Trash2 className="h-4 w-4 text-destructive" />
                    </Button>
                  </div>
                </div>
              ))}
            </div>

            {/* Authoritative Order Summary */}
            <aside className="lg:col-span-4">
              <div className="sticky top-24 rounded-xl border border-border bg-card p-6">
                <h2 className="font-display text-lg font-bold text-foreground">
                  Order Summary
                </h2>

                {/* Coupon Form */}
                <form onSubmit={handleApplyCoupon} className="mt-4 flex gap-2">
                  <div className="relative flex-1">
                    <Tag className="pointer-events-none absolute left-3 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-muted-foreground" />
                    <input
                      type="text"
                      value={couponInput}
                      onChange={(e) => setCouponInput(e.target.value)}
                      placeholder="Coupon code"
                      className="h-9 w-full rounded-md border border-input bg-background pl-8 pr-3 text-xs text-foreground focus:border-primary focus:outline-none"
                    />
                  </div>
                  <Button
                    type="submit"
                    variant="outline"
                    size="sm"
                    disabled={applyCoupon.isPending}
                  >
                    Apply
                  </Button>
                </form>
                {couponError && (
                  <p className="mt-1.5 text-xs text-destructive">{couponError}</p>
                )}
                {cart.appliedCouponCode && (
                  <div className="mt-2 flex items-center justify-between rounded-md bg-accent px-3 py-1.5 text-xs font-medium text-primary">
                    <span>Applied: {cart.appliedCouponCode}</span>
                    <button
                      type="button"
                      onClick={() => removeCoupon.mutate()}
                      className="underline hover:no-underline"
                    >
                      Remove
                    </button>
                  </div>
                )}

                <dl className="mt-6 space-y-3 border-t border-border pt-4 text-sm">
                  <div className="flex justify-between">
                    <dt className="text-muted-foreground">Subtotal</dt>
                    <dd className="font-medium text-foreground">
                      {formatCurrency(cart.subtotal, cart.currency)}
                    </dd>
                  </div>
                  {cart.discountTotal > 0 && (
                    <div className="flex justify-between text-success">
                      <dt>Discount</dt>
                      <dd>-{formatCurrency(cart.discountTotal, cart.currency)}</dd>
                    </div>
                  )}
                  <div className="flex justify-between">
                    <dt className="text-muted-foreground">Taxes (GST)</dt>
                    <dd className="font-medium text-foreground">
                      {formatCurrency(cart.taxTotal, cart.currency)}
                    </dd>
                  </div>
                  <div className="flex justify-between">
                    <dt className="text-muted-foreground">Delivery</dt>
                    <dd className="font-medium text-foreground">
                      {formatCurrency(cart.deliveryCharge, cart.currency)}
                    </dd>
                  </div>
                  <div className="flex justify-between border-t border-border pt-3 text-base font-bold text-foreground">
                    <dt>Total Payable</dt>
                    <dd>{formatCurrency(cart.payableTotal, cart.currency)}</dd>
                  </div>
                </dl>

                <Link to="/checkout" className="mt-6 block">
                  <Button size="lg" className="w-full gap-2">
                    <span>Proceed to Checkout</span>
                    <ArrowRight className="h-4 w-4" />
                  </Button>
                </Link>
              </div>
            </aside>
          </div>
        )}
      </div>
    </div>
  )
}
