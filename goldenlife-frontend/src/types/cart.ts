export interface CartItem {
  id: string
  productId: string
  productSlug: string
  productName: string
  brand?: string
  domainName: string
  variantId: string
  sku: string
  variantLabel: string
  imageUrl?: string
  unitPrice: number
  mrp?: number
  quantity: number
  lineTotal: number
  inStock: boolean
  currency: string
}

export interface CartSummary {
  id: string
  items: CartItem[]
  itemCount: number
  subtotal: number
  discountTotal: number
  taxTotal: number
  deliveryCharge: number
  payableTotal: number
  appliedCouponCode?: string
  currency: string
}

export interface AddToCartRequest {
  productId: string
  variantId: string
  quantity: number
}

export interface UpdateCartItemRequest {
  quantity: number
}

export interface ShippingAddress {
  fullName: string
  phone: string
  addressLine1: string
  addressLine2?: string
  city: string
  state: string
  postalCode: string
}

export interface CheckoutRequest {
  shippingAddress: ShippingAddress
  paymentMethod?: string
  notes?: string
}

export interface OrderConfirmation {
  orderId: string
  orderNumber: string
  status: string
  payableTotal: number
  currency: string
  createdAt: string
}

export interface ServiceabilityResponse {
  serviceable: boolean
  message: string
  estimatedDispatchNote?: string
}
