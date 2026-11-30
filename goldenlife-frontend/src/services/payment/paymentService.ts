import { apiClient } from '@/services/api/client'

interface ApiEnvelope<T> {
  success: boolean
  message: string
  data: T
}

export interface PaymentResponseDto {
  paymentId: number
  paymentNumber: string
  orderId: number
  orderNumber: string
  userId: number
  paymentMethodId?: number
  paymentProvider: string
  paymentStatus: string
  currencyCode: string
  paymentAmount: number
  providerOrderId?: string
  providerPaymentId?: string
  checkoutKeyId?: string
  failureReason?: string
}

export interface RazorpaySuccessPayload {
  razorpay_order_id: string
  razorpay_payment_id: string
  razorpay_signature: string
}

interface RazorpayInstance {
  open: () => void
  on: (event: string, cb: (res: { error?: { description?: string } }) => void) => void
}

declare global {
  interface Window {
    Razorpay?: new (options: Record<string, unknown>) => RazorpayInstance
  }
}

async function ensureRazorpayScript(): Promise<boolean> {
  if (typeof window !== 'undefined' && window.Razorpay) return true
  return new Promise((resolve) => {
    const script = document.createElement('script')
    script.src = 'https://checkout.razorpay.com/v1/checkout.js'
    script.async = true
    script.onload = () => resolve(Boolean(window.Razorpay))
    script.onerror = () => resolve(false)
    document.body.appendChild(script)
  })
}

export const paymentService = {
  async initiateRazorpayPayment(orderId: number): Promise<PaymentResponseDto> {
    const idempotencyKey = `gl-rzp-${orderId}-${Date.now()}`
    const { data } = await apiClient.post<ApiEnvelope<PaymentResponseDto>>(
      '/api/v1/payments/initiate',
      {
        orderId,
        providerCode: 'RAZORPAY',
        idempotencyKey,
      },
    )
    return data.data
  },

  async verifyRazorpayPayment(payload: {
    paymentId: number
    providerOrderId: string
    providerPaymentId: string
    providerSignature: string
  }): Promise<PaymentResponseDto> {
    const { data } = await apiClient.post<ApiEnvelope<PaymentResponseDto>>(
      '/api/v1/payments/verify',
      payload,
    )
    return data.data
  },

  async openRazorpayCheckout(params: {
    keyId: string
    orderId: string
    amountInRupees: number
    currency: string
    orderNumber: string
    customerName: string
    customerPhone: string
  }): Promise<RazorpaySuccessPayload> {
    const loaded = await ensureRazorpayScript()
    if (!loaded || !window.Razorpay) {
      throw new Error('Unable to load Razorpay Checkout SDK. Please check your network.')
    }

    return new Promise<RazorpaySuccessPayload>((resolve, reject) => {
      const rzp = new window.Razorpay!({
        key: params.keyId,
        amount: Math.round(params.amountInRupees * 100),
        currency: params.currency || 'INR',
        name: 'GoldenLife',
        description: `Order #${params.orderNumber}`,
        order_id: params.orderId,
        prefill: {
          name: params.customerName,
          contact: params.customerPhone,
        },
        theme: {
          color: '#14532D',
        },
        handler: (response: RazorpaySuccessPayload) => {
          resolve(response)
        },
        modal: {
          ondismiss: () => {
            reject(new Error('Razorpay payment window was closed before completion.'))
          },
        },
      })

      rzp.on('payment.failed', (resp) => {
        reject(
          new Error(resp?.error?.description || 'Razorpay payment failed. Please try again.'),
        )
      })

      rzp.open()
    })
  },

  async initiateMembershipRazorpay(planId: string): Promise<{
    razorpayOrderId: string
    keyId: string
    amount: number
    currency: string
    planId: string
    planName: string
  }> {
    const { data } = await apiClient.post('/api/memberships/razorpay/initiate', { planId })
    return data
  },

  async verifyMembershipRazorpay(payload: {
    planId: string
    razorpayOrderId: string
    razorpayPaymentId: string
    razorpaySignature: string
  }): Promise<{
    membershipId: string
    orderId: string
    paymentId: string
    status: string
    expiresAt: string
  }> {
    const { data } = await apiClient.post('/api/memberships/razorpay/verify', payload)
    return data
  },
}
