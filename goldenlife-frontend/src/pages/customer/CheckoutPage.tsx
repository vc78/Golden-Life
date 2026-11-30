import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { CheckCircle2, CreditCard, Lock, Truck } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useToast } from '@/components/common/ToastProvider'
import { useAuth } from '@/hooks/useAuth'
import { useCart, useSubmitCheckout } from '@/hooks/useCart'
import { checkoutSchema, type CheckoutFormValues } from '@/schemas/checkoutSchema'
import { paymentService } from '@/services/payment/paymentService'
import {
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'
import { formatCurrency } from '@/utils/format'
import type { OrderConfirmation } from '@/types/cart'

type PaymentMethodOption = 'RAZORPAY' | 'COD'

export function CheckoutPage() {
  const { showToast } = useToast()
  const { authenticated } = useAuth()
  const { data: cart, isLoading, isError, refetch } = useCart()
  const submitCheckout = useSubmitCheckout()
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethodOption>('RAZORPAY')
  const [processingPayment, setProcessingPayment] = useState(false)
  const [confirmation, setConfirmation] = useState<
    (OrderConfirmation & { paymentId?: string; paymentStatus?: string }) | null
  >(null)
  const [submitError, setSubmitError] = useState<string | null>(null)
  const [needsRelogin, setNeedsRelogin] = useState(false)

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<CheckoutFormValues>({
    resolver: zodResolver(checkoutSchema),
  })

  async function onSubmit(values: CheckoutFormValues) {
    setSubmitError(null)
    setNeedsRelogin(false)
    setProcessingPayment(true)
    try {
      const result = await submitCheckout.mutateAsync({
        shippingAddress: {
          fullName: values.fullName,
          phone: values.phone,
          addressLine1: values.addressLine1,
          addressLine2: values.addressLine2,
          city: values.city,
          state: values.state,
          postalCode: values.postalCode,
        },
        notes: values.notes,
      })

      if (paymentMethod === 'COD') {
        setConfirmation({ ...result, paymentStatus: 'CASH_ON_DELIVERY' })
        showToast({
          title: `Order #${result.orderNumber} Placed!`,
          description: 'Cash on Delivery confirmed.',
          variant: 'success',
        })
        return
      }

      try {
        const initiated = await paymentService.initiateRazorpayPayment(Number(result.orderId))
        if (!initiated.checkoutKeyId || !initiated.providerOrderId) {
          throw new Error('Razorpay gateway did not return checkout credentials.')
        }

        const rzpSuccess = await paymentService.openRazorpayCheckout({
          keyId: initiated.checkoutKeyId,
          orderId: initiated.providerOrderId,
          amountInRupees: initiated.paymentAmount,
          currency: initiated.currencyCode,
          orderNumber: result.orderNumber,
          customerName: values.fullName,
          customerPhone: values.phone,
        })

        const verified = await paymentService.verifyRazorpayPayment({
          paymentId: initiated.paymentId,
          providerOrderId: rzpSuccess.razorpay_order_id,
          providerPaymentId: rzpSuccess.razorpay_payment_id,
          providerSignature: rzpSuccess.razorpay_signature,
        })

        setConfirmation({
          ...result,
          paymentId: verified.providerPaymentId || rzpSuccess.razorpay_payment_id,
          paymentStatus: verified.paymentStatus,
        })
        showToast({
          title: 'Payment Successful!',
          description: `Order #${result.orderNumber} confirmed via Razorpay.`,
          variant: 'success',
        })
      } catch (payErr: unknown) {
        const backendMsg =
          (payErr as { response?: { data?: { message?: string } } })?.response?.data?.message ||
          (payErr instanceof Error ? payErr.message : null)
        showToast({
          title: 'Payment Failed',
          description: backendMsg || 'Razorpay payment was not completed.',
          variant: 'error',
        })
        setSubmitError(
          `Order #${result.orderNumber} was created, but Razorpay payment could not be completed: ${
            backendMsg || 'Ensure RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET are configured.'
          }`,
        )
      }
    } catch (err: unknown) {
      const status = (err as { response?: { status?: number } })?.response?.status
      const message = (err as { response?: { data?: { message?: string } } })?.response?.data
        ?.message
      if (status === 401 || status === 403) {
        setNeedsRelogin(true)
        setSubmitError('Your session has expired or you are not signed in. Please sign in to complete your order.')
      } else {
        setSubmitError(
          message || 'Unable to place order. Please verify backend checkout availability.',
        )
      }
    } finally {
      setProcessingPayment(false)
    }
  }

  if (confirmation) {
    return (
      <div className="mx-auto max-w-2xl px-4 py-14 sm:px-6 lg:px-8">
        <div className="rounded-2xl border border-border bg-card p-8 text-center">
          <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-full bg-accent text-primary">
            <CheckCircle2 className="h-7 w-7" />
          </div>
          <h1 className="mt-4 font-display text-2xl font-bold text-foreground">
            Order Placed Successfully
          </h1>
          <p className="mt-2 text-sm text-muted-foreground">
            Order <span className="font-semibold text-foreground">#{confirmation.orderNumber}</span>{' '}
            ({confirmation.status}) — Total:{' '}
            <span className="font-semibold text-foreground">
              {formatCurrency(confirmation.payableTotal, confirmation.currency)}
            </span>
          </p>
          {confirmation.paymentId && (
            <p className="mt-1 text-xs text-primary">
              Razorpay Payment ID: <span className="font-mono font-semibold">{confirmation.paymentId}</span> ({confirmation.paymentStatus})
            </p>
          )}
          <div className="mt-6 flex justify-center gap-3">
            <Link to="/orders">
              <Button>View My Orders</Button>
            </Link>
            <Link to="/shop">
              <Button variant="outline">Continue Shopping</Button>
            </Link>
          </div>
        </div>
      </div>
    )
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8 lg:py-12">
      <div className="border-b border-border pb-6">
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          Checkout
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Enter your delivery address. Final order totals and inventory checks are verified by the backend.
        </p>
      </div>

      <div className="mt-8">
        {isLoading ? (
          <LoadingGridSkeleton count={2} columnsClass="grid-cols-1 lg:grid-cols-2" />
        ) : isError ? (
          <UnavailableState
            title="Checkout Unavailable"
            description="Unable to load your cart for checkout. Please verify connectivity to the Golden Life backend."
            onRetry={() => refetch()}
          />
        ) : !authenticated ? (
          <div className="rounded-xl border border-border bg-card p-8 text-center">
            <h2 className="font-display text-lg font-bold text-foreground">
              Sign In Required to Complete Checkout
            </h2>
            <p className="mt-2 text-sm text-muted-foreground">
              Please sign in to your GoldenLife account so your order and Razorpay payment can be
              securely linked to your profile.
            </p>
            <div className="mt-5 flex justify-center gap-3">
              <Link to="/login?redirect=/checkout">
                <Button>Sign In to Continue</Button>
              </Link>
              <Link to="/register">
                <Button variant="outline">Create Account</Button>
              </Link>
            </div>
          </div>
        ) : !cart || cart.items.length === 0 ? (
          <div className="rounded-xl border border-border bg-card p-8 text-center">
            <p className="text-sm text-muted-foreground">
              Your cart is empty. Add products before proceeding to checkout.
            </p>
            <Link to="/shop" className="mt-4 inline-block">
              <Button>Browse Marketplace</Button>
            </Link>
          </div>
        ) : (
          <form onSubmit={handleSubmit(onSubmit)} className="grid gap-8 lg:grid-cols-12">
            <div className="space-y-6 rounded-xl border border-border bg-card p-6 lg:col-span-8">
              <h2 className="font-display text-lg font-bold text-foreground">
                Delivery Address
              </h2>

              <div className="grid gap-4 sm:grid-cols-2">
                <div>
                  <label className="block text-xs font-semibold text-foreground">
                    Full Name
                  </label>
                  <input
                    {...register('fullName')}
                    className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                  />
                  {errors.fullName && (
                    <p className="mt-1 text-xs text-destructive">{errors.fullName.message}</p>
                  )}
                </div>

                <div>
                  <label className="block text-xs font-semibold text-foreground">
                    Phone Number
                  </label>
                  <input
                    {...register('phone')}
                    className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                  />
                  {errors.phone && (
                    <p className="mt-1 text-xs text-destructive">{errors.phone.message}</p>
                  )}
                </div>
              </div>

              <div>
                <label className="block text-xs font-semibold text-foreground">
                  Address Line 1
                </label>
                <input
                  {...register('addressLine1')}
                  className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
                {errors.addressLine1 && (
                  <p className="mt-1 text-xs text-destructive">{errors.addressLine1.message}</p>
                )}
              </div>

              <div>
                <label className="block text-xs font-semibold text-foreground">
                  Address Line 2 (Optional)
                </label>
                <input
                  {...register('addressLine2')}
                  className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
              </div>

              <div className="grid gap-4 sm:grid-cols-3">
                <div>
                  <label className="block text-xs font-semibold text-foreground">City</label>
                  <input
                    {...register('city')}
                    className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                  />
                  {errors.city && (
                    <p className="mt-1 text-xs text-destructive">{errors.city.message}</p>
                  )}
                </div>

                <div>
                  <label className="block text-xs font-semibold text-foreground">State</label>
                  <input
                    {...register('state')}
                    className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                  />
                  {errors.state && (
                    <p className="mt-1 text-xs text-destructive">{errors.state.message}</p>
                  )}
                </div>

                <div>
                  <label className="block text-xs font-semibold text-foreground">
                    Postal / PIN Code
                  </label>
                  <input
                    {...register('postalCode')}
                    className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                  />
                  {errors.postalCode && (
                    <p className="mt-1 text-xs text-destructive">{errors.postalCode.message}</p>
                  )}
                </div>
              </div>

              <div>
                <label className="block text-xs font-semibold text-foreground">
                  Delivery Notes (Optional)
                </label>
                <textarea
                  {...register('notes')}
                  rows={3}
                  className="mt-1.5 w-full rounded-md border border-input bg-background p-3 text-sm focus:border-primary focus:outline-none"
                />
              </div>

              {submitError && (
                <div className="rounded-md bg-destructive/10 px-3 py-2.5 text-xs font-medium text-destructive">
                  <p>{submitError}</p>
                  {needsRelogin && (
                    <Link
                      to="/login?redirect=/checkout"
                      className="mt-2 inline-block font-semibold underline"
                    >
                      Sign In Now →
                    </Link>
                  )}
                </div>
              )}
            </div>

            {/* Order Summary */}
            <aside className="lg:col-span-4">
              <div className="sticky top-24 rounded-xl border border-border bg-card p-6">
                <h2 className="font-display text-lg font-bold text-foreground">
                  Order Summary ({cart.itemCount} items)
                </h2>

                <div className="mt-4 space-y-2 border-t border-border pt-4">
                  <p className="text-xs font-semibold uppercase tracking-wide text-muted-foreground">
                    Payment Method
                  </p>
                  <div className="grid grid-cols-1 gap-2">
                    <button
                      type="button"
                      onClick={() => setPaymentMethod('RAZORPAY')}
                      className={`flex items-center gap-3 rounded-lg border px-3 py-2.5 text-left text-xs transition-colors ${
                        paymentMethod === 'RAZORPAY'
                          ? 'border-primary bg-primary/5 font-semibold text-primary'
                          : 'border-border bg-background text-foreground hover:bg-surface'
                      }`}
                    >
                      <CreditCard className="h-4 w-4 shrink-0" />
                      <div>
                        <p className="font-semibold">Pay Online (Razorpay)</p>
                        <p className="text-[11px] text-muted-foreground">
                          UPI, Credit/Debit Cards, NetBanking &amp; Wallets
                        </p>
                      </div>
                    </button>
                    <button
                      type="button"
                      onClick={() => setPaymentMethod('COD')}
                      className={`flex items-center gap-3 rounded-lg border px-3 py-2.5 text-left text-xs transition-colors ${
                        paymentMethod === 'COD'
                          ? 'border-primary bg-primary/5 font-semibold text-primary'
                          : 'border-border bg-background text-foreground hover:bg-surface'
                      }`}
                    >
                      <Truck className="h-4 w-4 shrink-0" />
                      <div>
                        <p className="font-semibold">Cash on Delivery</p>
                        <p className="text-[11px] text-muted-foreground">
                          Pay at your doorstep upon delivery
                        </p>
                      </div>
                    </button>
                  </div>
                </div>
                <dl className="mt-4 space-y-2.5 border-t border-border pt-4 text-sm">
                  <div className="flex justify-between">
                    <dt className="text-muted-foreground">Subtotal</dt>
                    <dd>{formatCurrency(cart.subtotal, cart.currency)}</dd>
                  </div>
                  {cart.discountTotal > 0 && (
                    <div className="flex justify-between text-success">
                      <dt>Discount</dt>
                      <dd>-{formatCurrency(cart.discountTotal, cart.currency)}</dd>
                    </div>
                  )}
                  <div className="flex justify-between">
                    <dt className="text-muted-foreground">Taxes (GST)</dt>
                    <dd>{formatCurrency(cart.taxTotal, cart.currency)}</dd>
                  </div>
                  <div className="flex justify-between">
                    <dt className="text-muted-foreground">Delivery</dt>
                    <dd>{formatCurrency(cart.deliveryCharge, cart.currency)}</dd>
                  </div>
                  <div className="flex justify-between border-t border-border pt-3 text-base font-bold text-foreground">
                    <dt>Total Payable</dt>
                    <dd>{formatCurrency(cart.payableTotal, cart.currency)}</dd>
                  </div>
                </dl>

                <Button
                  type="submit"
                  size="lg"
                  className="mt-6 w-full gap-2"
                  disabled={submitCheckout.isPending || processingPayment}
                >
                  <Lock className="h-4 w-4" />
                  <span>
                    {submitCheckout.isPending || processingPayment
                      ? paymentMethod === 'RAZORPAY'
                        ? 'Opening Razorpay...'
                        : 'Placing Order...'
                      : paymentMethod === 'RAZORPAY'
                        ? 'Pay with Razorpay'
                        : 'Place Order (COD)'}
                  </span>
                </Button>
              </div>
            </aside>
          </form>
        )}
      </div>
    </div>
  )
}
