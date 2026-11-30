import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useQueryClient } from '@tanstack/react-query'
import { Check, CheckCircle2, CreditCard, Crown, Minus, Package, Plus, ShieldCheck } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useToast } from '@/components/common/ToastProvider'
import { useAuth } from '@/hooks/useAuth'
import { paymentService } from '@/services/payment/paymentService'
import { ProductImage } from '@/components/common/ProductImage'
import {
  useEligibleKitProducts,
  useMembershipPlans,
  useMyMembership,
  usePurchaseMembership,
  useValidateKit,
} from '@/hooks/useMembership'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'
import { formatCurrency } from '@/utils/format'
import type { KitValidationResponse, MembershipCheckoutResponse } from '@/types/membership'

export function MembershipPage() {
  const queryClient = useQueryClient()
  const { showToast } = useToast()
  const { user, authenticated } = useAuth()
  const [payingRazorpay, setPayingRazorpay] = useState(false)
  const {
    data: plans,
    isLoading: plansLoading,
    isError: plansError,
    refetch: refetchPlans,
  } = useMembershipPlans()

  const { data: myMembership } = useMyMembership()
  const [selectedPlanId, setSelectedPlanId] = useState<string | null>(null)
  const [kitQuantities, setKitQuantities] = useState<Record<string, number>>({})
  const [validationResult, setValidationResult] = useState<KitValidationResponse | null>(null)
  const [purchaseResult, setPurchaseResult] = useState<MembershipCheckoutResponse | null>(null)
  const [kitError, setKitError] = useState<string | null>(null)

  const activePlan =
    plans?.find((p) => p.id === selectedPlanId) ?? plans?.[0] ?? null

  const {
    data: kitProducts,
    isLoading: kitLoading,
    isError: kitProductsError,
  } = useEligibleKitProducts(activePlan?.id)

  const validateKit = useValidateKit()
  const purchaseMembership = usePurchaseMembership()

  function updateKitQuantity(productId: string, variantId: string, delta: number) {
    const key = `${productId}::${variantId}`
    setValidationResult(null)
    setKitQuantities((prev) => {
      const nextQty = Math.max(0, (prev[key] ?? 0) + delta)
      if (nextQty === 0) {
        const copy = { ...prev }
        delete copy[key]
        return copy
      }
      return { ...prev, [key]: nextQty }
    })
  }

  function buildSelectionItems() {
    return Object.entries(kitQuantities).map(([key, quantity]) => {
      const [productId, variantId] = key.split('::')
      return { productId, variantId, quantity }
    })
  }

  async function handleValidateKit() {
    if (!activePlan) return
    setKitError(null)
    try {
      const result = await validateKit.mutateAsync({
        planId: activePlan.id,
        items: buildSelectionItems(),
      })
      setValidationResult(result)
    } catch {
      setKitError('Unable to validate kit selection with the membership service.')
    }
  }

  async function handleRazorpayMembership() {
    if (!activePlan) return
    if (!authenticated) {
      showToast({
        title: 'Sign In Required',
        description: 'Please sign in to activate your GoldenLife membership.',
        variant: 'info',
      })
      return
    }
    setKitError(null)
    setPayingRazorpay(true)
    try {
      const init = await paymentService.initiateMembershipRazorpay(activePlan.id)
      const rzp = await paymentService.openRazorpayCheckout({
        keyId: init.keyId,
        orderId: init.razorpayOrderId,
        amountInRupees: init.amount,
        currency: init.currency,
        orderNumber: `MEM-${activePlan.code}`,
        customerName: user?.fullName || 'GoldenLife Member',
        customerPhone: user?.mobileNumber || '',
      })
      const verified = await paymentService.verifyMembershipRazorpay({
        planId: activePlan.id,
        razorpayOrderId: rzp.razorpay_order_id,
        razorpayPaymentId: rzp.razorpay_payment_id,
        razorpaySignature: rzp.razorpay_signature,
      })
      setPurchaseResult({
        membershipId: verified.membershipId,
        orderId: verified.orderId,
        status: 'ACTIVE',
      })
      void queryClient.invalidateQueries({ queryKey: ['membership'] })
      showToast({
        title: 'Membership Activated!',
        description: `${activePlan.name} is now active until ${new Date(verified.expiresAt).toLocaleDateString()}.`,
        variant: 'success',
      })
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        (err instanceof Error ? err.message : 'Unable to complete Razorpay membership payment.')
      setKitError(msg)
      showToast({ title: 'Membership Payment Failed', description: msg, variant: 'error' })
    } finally {
      setPayingRazorpay(false)
    }
  }

  async function handlePurchase() {
    if (!activePlan) return
    setKitError(null)
    try {
      const result = await purchaseMembership.mutateAsync({
        planId: activePlan.id,
        items: buildSelectionItems(),
      })
      setPurchaseResult(result)
    } catch {
      setKitError('Unable to complete membership checkout. Please verify backend availability.')
    }
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8 lg:py-12">
      {/* Header */}
      <div className="border-b border-border pb-6">
        <div className="inline-flex items-center gap-2 rounded-full bg-accent px-3 py-1 text-xs font-semibold text-primary">
          <Crown className="h-3.5 w-3.5" />
          <span>Golden Life Membership</span>
        </div>
        <h1 className="mt-3 font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          Membership Plans &amp; Kit Builder
        </h1>
        <p className="mt-2 max-w-2xl text-sm text-muted-foreground">
          Review official Golden Life membership plans, select eligible membership kit items, and unlock access to all six member service categories.
        </p>
      </div>

      {/* Current Membership Status */}
      {myMembership && (
        <section className="mt-8 rounded-xl border border-primary/30 bg-accent/40 p-6">
          <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
            <div>
              <span className="text-xs font-semibold uppercase tracking-wider text-primary">
                Your Membership Status
              </span>
              <h2 className="mt-1 font-display text-xl font-bold text-foreground">
                {myMembership.planName} — {myMembership.status}
              </h2>
              {myMembership.expiresAt && (
                <p className="mt-1 text-xs text-muted-foreground">
                  Valid until: {new Date(myMembership.expiresAt).toLocaleDateString()}
                </p>
              )}
            </div>
            <Link to="/services">
              <Button variant="default" size="sm">
                Explore Member Services
              </Button>
            </Link>
          </div>
          {myMembership.benefits.length > 0 && (
            <ul className="mt-4 grid gap-2 sm:grid-cols-2">
              {myMembership.benefits.map((benefit) => (
                <li key={benefit} className="flex items-center gap-2 text-sm text-foreground">
                  <Check className="h-4 w-4 shrink-0 text-primary" />
                  <span>{benefit}</span>
                </li>
              ))}
            </ul>
          )}
        </section>
      )}

      {/* Membership Plans */}
      <section className="mt-10" id="benefits">
        <h2 className="font-display text-xl font-bold text-foreground">
          Available Membership Plans
        </h2>

        <div className="mt-6">
          {plansLoading ? (
            <LoadingGridSkeleton count={3} columnsClass="grid-cols-1 md:grid-cols-3" />
          ) : plansError ? (
            <UnavailableState
              title="Membership Plans Unavailable"
              description="Membership plans, official pricing, validity periods, and approved benefits will load here once connected to the Golden Life membership service."
              onRetry={() => refetchPlans()}
            />
          ) : !plans || plans.length === 0 ? (
            <EmptyState
              title="No Active Membership Plans"
              description="There are currently no active membership plans configured."
            />
          ) : (
            <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
              {plans.map((plan) => {
                const isSelected = activePlan?.id === plan.id
                return (
                  <div
                    key={plan.id}
                    className={`flex flex-col justify-between rounded-xl border p-6 transition-colors ${
                      isSelected
                        ? 'border-primary bg-card ring-2 ring-primary/15'
                        : 'border-border bg-card'
                    }`}
                  >
                    <div>
                      <h3 className="font-display text-lg font-bold text-foreground">
                        {plan.name}
                      </h3>
                      <p className="mt-1.5 text-sm text-muted-foreground">
                        {plan.description}
                      </p>

                      <div className="mt-4 flex items-baseline gap-2">
                        <span className="font-display text-3xl font-bold text-foreground">
                          {formatCurrency(plan.price, plan.currency)}
                        </span>
                        <span className="text-xs text-muted-foreground">
                          / {plan.validityDays} days
                        </span>
                      </div>

                      {plan.benefits.length > 0 && (
                        <ul className="mt-5 space-y-2 border-t border-border pt-4">
                          {plan.benefits.map((b) => (
                            <li
                              key={b}
                              className="flex items-start gap-2 text-sm text-foreground"
                            >
                              <Check className="mt-0.5 h-4 w-4 shrink-0 text-primary" />
                              <span>{b}</span>
                            </li>
                          ))}
                        </ul>
                      )}
                    </div>

                    <Button
                      variant={isSelected ? 'default' : 'outline'}
                      className="mt-6 w-full"
                      onClick={() => {
                        setSelectedPlanId(plan.id)
                        setKitQuantities({})
                        setValidationResult(null)
                      }}
                    >
                      {isSelected ? 'Selected Plan' : 'Select Plan'}
                    </Button>

                    {plan.kitItems && plan.kitItems.length > 0 && (
                      <div className="mt-5 border-t border-border pt-4">
                        <div className="flex items-center justify-between text-xs font-semibold text-foreground">
                          <span>Included Welcome Kit ({plan.kitItems.length} items)</span>
                          {typeof plan.totalKitValue === 'number' && plan.totalKitValue > 0 && (
                            <span className="text-primary">
                              Worth {formatCurrency(plan.totalKitValue, plan.currency)}
                            </span>
                          )}
                        </div>
                        <div className="mt-2.5 space-y-2">
                          {plan.kitItems.map((ki) => (
                            <div
                              key={ki.productId}
                              className="flex items-center gap-2.5 rounded-lg border border-border bg-surface p-2 text-xs"
                            >
                              <ProductImage
                                src={ki.imageUrl}
                                alt={ki.productName}
                                className="h-10 w-10 shrink-0 rounded-md"
                              />
                              <div className="min-w-0 flex-1">
                                <p className="truncate font-semibold text-foreground">
                                  {ki.productName}
                                </p>
                                <p className="text-[11px] text-muted-foreground">
                                  {ki.categoryName} · Qty {ki.quantity}
                                </p>
                              </div>
                              <span className="font-semibold text-foreground">
                                {formatCurrency(ki.lineTotal, plan.currency)}
                              </span>
                            </div>
                          ))}
                        </div>
                      </div>
                    )}
                  </div>
                )
              })}
            </div>
          )}
        </div>
      </section>

      {/* Membership Kit Builder */}
      {activePlan && (
        <section className="mt-12 border-t border-border pt-10" id="kit">
          <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
            <div>
              <h2 className="font-display text-xl font-bold text-foreground">
                Membership Kit Builder — {activePlan.name}
              </h2>
              <p className="mt-1 text-sm text-muted-foreground">
                Select products approved by Golden Life for your membership kit.
              </p>
            </div>
          </div>

          {purchaseResult ? (
            <div className="mt-6 rounded-xl border border-primary/30 bg-card p-6 text-center">
              <CheckCircle2 className="mx-auto h-10 w-10 text-primary" />
              <h3 className="mt-3 font-display text-lg font-bold text-foreground">
                Membership Order Submitted
              </h3>
              <p className="mt-1 text-sm text-muted-foreground">
                Membership ID: {purchaseResult.membershipId} · Status: {purchaseResult.status}
              </p>
            </div>
          ) : kitLoading ? (
            <div className="mt-6">
              <LoadingGridSkeleton count={4} />
            </div>
          ) : kitProductsError || !kitProducts ? (
            <div className="mt-6">
              <UnavailableState
                title="Eligible Kit Catalogue Unavailable"
                description="Approved membership kit products will load here from the backend membership service."
              />
            </div>
          ) : kitProducts.length === 0 ? (
            <div className="mt-6">
              <EmptyState
                title="No Kit Products Required"
                description="This membership plan does not currently have kit items configured."
              />
            </div>
          ) : (
            <div className="mt-6 space-y-6">
              <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-4">
                {kitProducts.map((product) => {
                  const v = product.defaultVariant
                  const key = `${product.id}::${v.id}`
                  const qty = kitQuantities[key] ?? 0
                  const img = product.primaryImageUrl || v.imageUrls[0]

                  return (
                    <div
                      key={product.id}
                      className="flex flex-col justify-between overflow-hidden rounded-xl border border-border bg-card"
                    >
                      <div className="aspect-square bg-surface">
                        {img ? (
                          <img
                            src={img}
                            alt={product.name}
                            className="h-full w-full object-cover"
                          />
                        ) : (
                          <div className="flex h-full w-full items-center justify-center text-muted-foreground">
                            <Package className="h-8 w-8" />
                          </div>
                        )}
                      </div>
                      <div className="flex flex-1 flex-col justify-between p-4">
                        <div>
                          <h3 className="font-display text-sm font-semibold text-foreground">
                            {product.name}
                          </h3>
                          <p className="mt-0.5 text-xs text-muted-foreground">{v.label}</p>
                          <p className="mt-1.5 text-sm font-bold text-foreground">
                            {formatCurrency(v.sellingPrice, v.currency)}
                          </p>
                        </div>

                        <div className="mt-4 flex items-center justify-between rounded-md border border-border bg-background">
                          <button
                            type="button"
                            onClick={() => updateKitQuantity(product.id, v.id, -1)}
                            disabled={qty === 0}
                            className="flex h-9 w-9 items-center justify-center hover:bg-surface disabled:opacity-40"
                            aria-label={`Remove ${product.name}`}
                          >
                            <Minus className="h-3.5 w-3.5" />
                          </button>
                          <span className="text-sm font-semibold">{qty}</span>
                          <button
                            type="button"
                            onClick={() => updateKitQuantity(product.id, v.id, 1)}
                            disabled={!v.inStock}
                            className="flex h-9 w-9 items-center justify-center hover:bg-surface disabled:opacity-40"
                            aria-label={`Add ${product.name}`}
                          >
                            <Plus className="h-3.5 w-3.5" />
                          </button>
                        </div>
                      </div>
                    </div>
                  )
                })}
              </div>

              {validationResult && (
                <div
                  className={`rounded-lg border p-4 text-sm ${
                    validationResult.valid
                      ? 'border-primary/40 bg-accent/50 text-foreground'
                      : 'border-destructive/40 bg-destructive/10 text-destructive'
                  }`}
                >
                  <p className="font-semibold">{validationResult.message}</p>
                  <p className="mt-1 text-xs">
                    Validated Kit Total:{' '}
                    {formatCurrency(validationResult.totalAmount, validationResult.currency)}
                  </p>
                </div>
              )}

              {kitError && <p className="text-sm text-destructive">{kitError}</p>}

              <div className="flex flex-wrap gap-3">
                <Button
                  variant="outline"
                  onClick={handleValidateKit}
                  disabled={validateKit.isPending}
                >
                  {validateKit.isPending ? 'Validating...' : 'Validate Kit Selection'}
                </Button>
                <Button
                  onClick={handleRazorpayMembership}
                  disabled={payingRazorpay}
                  className="gap-2"
                >
                  <CreditCard className="h-4 w-4" />
                  <span>
                    {payingRazorpay
                      ? 'Opening Razorpay...'
                      : `Pay ${formatCurrency(activePlan.price, activePlan.currency)} with Razorpay`}
                  </span>
                </Button>
                <Button
                  variant="outline"
                  onClick={handlePurchase}
                  disabled={purchaseMembership.isPending}
                  className="gap-2"
                >
                  <ShieldCheck className="h-4 w-4" />
                  <span>
                    {purchaseMembership.isPending
                      ? 'Processing...'
                      : 'Activate & Checkout Membership'}
                  </span>
                </Button>
              </div>
            </div>
          )}
        </section>
      )}
    </div>
  )
}
