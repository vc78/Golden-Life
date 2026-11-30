export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface ApiErrorResponse {
  status: number;
  error: string;
  errorCode?: string;
  message: string;
  path?: string;
  requestId?: string;
  validationErrors?: Record<string, string>;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface SpringPage<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export type UserStatus = 'ACTIVE' | 'INACTIVE' | 'BLOCKED' | 'PENDING_VERIFICATION';

export interface AuthenticatedUser {
  userId: number;
  fullName: string;
  email: string | null;
  mobileNumber: string;
  accountStatus: UserStatus;
  emailVerified: boolean;
  mobileVerified: boolean;
  sessionId: number | null;
  roles: string[];
  permissions: string[];
}

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInSeconds: number;
  sessionId: number | null;
}

export interface LoginResponse {
  user: AuthenticatedUser;
  tokens: TokenResponse;
}

export interface CustomerAddress {
  addressId: number;
  addressType: 'HOME' | 'WORK' | 'OTHER';
  recipientName: string;
  recipientMobile: string;
  addressLine1: string;
  addressLine2?: string;
  landmark?: string;
  city: string;
  district?: string;
  state: string;
  country: string;
  postalCode: string;
  isDefault: boolean;
}

export interface Category {
  categoryId: number;
  parentCategoryId: number | null;
  categoryName: string;
  categorySlug: string;
  categoryDescription?: string;
  imageUrl?: string;
  displayOrder: number;
  active: boolean;
}

export interface Brand {
  brandId: number;
  brandName: string;
  brandSlug: string;
  brandDescription?: string;
  logoUrl?: string;
  countryOfOrigin?: string;
  active: boolean;
}

export interface ProductVariant {
  variantId: number;
  sku: string;
  variantName: string;
  packQuantity: number;
  unitOfMeasure: string;
  mrp: number;
  sellingPrice: number;
  active: boolean;
}

export interface ProductImage {
  imageId: number;
  imageUrl: string;
  altText?: string;
  primaryImage: boolean;
}

export interface Product {
  productId: number;
  productName: string;
  productSlug: string;
  productDescription?: string;
  productShortDescription?: string;
  manufacturerName?: string;
  category?: Category;
  brand?: Brand;
  productType: string;
  gstRate: number;
  countryOfOrigin?: string;
  returnable: boolean;
  productStatus: string;
  variants: ProductVariant[];
  images: ProductImage[];
  ratingSummary?: {
    productId: number;
    averageRating: number;
    approvedReviewCount: number;
  };
}

export interface CartValidationLine {
  variantId: number;
  productId: number;
  sku: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
  available: boolean;
}

export interface CartValidationResponse {
  valid: boolean;
  items: CartValidationLine[];
  subtotal: number;
  discountAmount: number;
  totalAmount: number;
  appliedCouponCode: string | null;
  couponMessage: string | null;
}

export interface OrderItem {
  orderItemId: number;
  variantId: number;
  productNameSnapshot: string;
  variantNameSnapshot: string;
  skuSnapshot: string;
  quantity: number;
  unitPrice: number;
  discountAmount: number;
  taxAmount: number;
  lineTotal: number;
}

export interface Order {
  orderId: number;
  orderNumber: string;
  userId: number;
  orderType: 'PRODUCT' | 'MEMBERSHIP' | 'MIXED';
  orderStatus: string;
  currencyCode: string;
  itemsSubtotal: number;
  discountTotal: number;
  taxTotal: number;
  shippingFee: number;
  handlingFee: number;
  grandTotal: number;
  customerNotes?: string;
  placedAt: string;
  confirmedAt?: string;
  deliveredAt?: string;
  cancelledAt?: string;
  items: OrderItem[];
  paymentInitiated: boolean;
  paymentNumber?: string;
}

export interface PaymentMethod {
  paymentMethodId: number;
  methodCode: string;
  methodName: string;
  methodType: string;
  paymentProvider: string;
  online: boolean;
  active: boolean;
}

export interface PaymentResponse {
  paymentId: number;
  paymentNumber: string;
  orderId: number;
  orderNumber: string;
  paymentProvider: string;
  paymentStatus: string;
  currencyCode: string;
  paymentAmount: number;
  providerOrderId: string | null;
  providerPaymentId: string | null;
  checkoutKeyId: string | null;
}

export interface MembershipPlan {
  membershipPlanId: number;
  planCode: string;
  planName: string;
  planDescription?: string;
  membershipFee: number;
  currencyCode: string;
  validityDays: number;
  membershipType: string;
  active: boolean;
  benefits?: Array<{ benefitId: number; benefitName: string; benefitDescription?: string }>;
}

export interface SupportTicket {
  ticketId: number;
  ticketNumber: string;
  subject: string;
  description: string;
  ticketStatus: string;
  createdAt: string;
}

export interface UserNotification {
  notificationRecipientId: number;
  notificationId: number;
  title: string;
  body: string;
  deliveryStatus: string;
  readStatus: 'UNREAD' | 'READ';
  createdAt: string;
}
