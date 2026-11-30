import { apiRequest } from './client';
import type {
  AuthenticatedUser,
  Brand,
  CartValidationResponse,
  Category,
  CustomerAddress,
  LoginResponse,
  MembershipPlan,
  Order,
  PagedResponse,
  PaymentMethod,
  PaymentResponse,
  Product,
  SpringPage,
  SupportTicket,
  UserNotification,
} from '../types/api';

export const authApi = {
  login: (identifier: string, password: string) =>
    apiRequest<LoginResponse>('/api/v1/auth/login', {
      method: 'POST',
      body: JSON.stringify({ identifier, password, loginSource: 'WEBSITE' }),
    }),
  loginWithGoogle: (idToken: string) =>
    apiRequest<LoginResponse>('/api/v1/auth/google', {
      method: 'POST',
      body: JSON.stringify({ idToken, loginSource: 'WEBSITE' }),
    }),
  registerCustomer: (payload: { fullName: string; email: string; mobileNumber: string; password: string }) =>
    apiRequest<{ userId: number; fullName: string; email: string; mobileNumber: string }>('/api/v1/customers/register', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  sendOtp: (mobileNumber: string, purpose: 'LOGIN' | 'REGISTRATION' | 'MOBILE_VERIFICATION' | 'PASSWORD_RESET') =>
    apiRequest<{ purpose: string; maskedDestination: string; expiresInSeconds: number; message: string; demoOtpCode?: string }>('/api/v1/auth/otp/send', {
      method: 'POST',
      body: JSON.stringify({ mobileNumber, purpose }),
    }),
  verifyOtp: (mobileNumber: string, otp: string, purpose: 'LOGIN' | 'REGISTRATION' | 'MOBILE_VERIFICATION' | 'PASSWORD_RESET') =>
    apiRequest<{ verified: boolean; purpose: string; message: string; loginSession?: LoginResponse }>('/api/v1/auth/otp/verify', {
      method: 'POST',
      body: JSON.stringify({ mobileNumber, otp, purpose }),
    }),
  me: () => apiRequest<AuthenticatedUser>('/api/v1/auth/me'),
  logout: (refreshToken?: string) =>
    apiRequest<void>('/api/v1/auth/logout', {
      method: 'POST',
      body: JSON.stringify({ refreshToken }),
    }),
};

export const catalogApi = {
  getProducts: (page = 0, size = 12) =>
    apiRequest<PagedResponse<Product>>(`/api/v1/catalog/products?page=${page}&size=${size}`),
  searchProducts: (query: string, categoryId?: number) => {
    const params = new URLSearchParams();
    if (query) params.set('keyword', query);
    if (categoryId) params.set('categoryId', String(categoryId));
    return apiRequest<PagedResponse<Product>>(`/api/v1/catalog/products/search?${params.toString()}`);
  },
  getProduct: (productId: number) => apiRequest<Product>(`/api/v1/catalog/products/${productId}`),
  getCategories: () => apiRequest<PagedResponse<Category>>('/api/v1/catalog/categories?size=50'),
  getBrands: () => apiRequest<PagedResponse<Brand>>('/api/v1/catalog/brands?size=50'),
};

export const cartApi = {
  validate: (items: Array<{ variantId: number; quantity: number }>, couponCode?: string, hasMembership = false) =>
    apiRequest<CartValidationResponse>('/api/v1/cart/validate', {
      method: 'POST',
      body: JSON.stringify({ items, couponCode: couponCode || null, hasMembership }),
    }),
};

export const customerApi = {
  getProfile: () => apiRequest<Record<string, unknown>>('/api/v1/customers/profile'),
  updateProfile: (payload: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>('/api/v1/customers/profile', {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  getAddresses: () => apiRequest<CustomerAddress[]>('/api/v1/customers/addresses'),
  addAddress: (payload: Omit<CustomerAddress, 'addressId'>) =>
    apiRequest<CustomerAddress>('/api/v1/customers/addresses', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  deleteAddress: (addressId: number) =>
    apiRequest<void>(`/api/v1/customers/addresses/${addressId}`, { method: 'DELETE' }),
};

export const orderApi = {
  createOrder: (payload: {
    shippingAddressId: number;
    billingAddressId?: number;
    orderType?: 'PRODUCT' | 'MEMBERSHIP' | 'MIXED';
    couponCode?: string;
    idempotencyKey: string;
    customerNotes?: string;
    items: Array<{ variantId: number; quantity: number }>;
  }) =>
    apiRequest<Order>('/api/v1/orders', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  getMyOrders: (page = 0, size = 20) =>
    apiRequest<PagedResponse<Order>>(`/api/v1/orders?page=${page}&size=${size}`),
  getOrder: (orderId: number) => apiRequest<Order>(`/api/v1/orders/${orderId}`),
  cancelOrder: (orderId: number, reason: string) =>
    apiRequest<Order>(`/api/v1/orders/${orderId}/cancel`, {
      method: 'POST',
      body: JSON.stringify({ cancellationReason: reason }),
    }),
};

export const paymentApi = {
  getMethods: () => apiRequest<PaymentMethod[]>('/api/v1/payments/methods'),
  initiatePayment: (payload: { orderId: number; paymentMethodId?: number; providerCode?: string; idempotencyKey: string }) =>
    apiRequest<PaymentResponse>('/api/v1/payments/initiate', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  verifyPayment: (payload: {
    paymentId: number;
    providerOrderId: string;
    providerPaymentId: string;
    providerSignature: string;
  }) =>
    apiRequest<PaymentResponse>('/api/v1/payments/verify', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
};

export const membershipApi = {
  getPlans: () => apiRequest<PagedResponse<MembershipPlan>>('/api/v1/memberships/plans?size=20'),
  getMyMembership: () => apiRequest<Record<string, unknown>>('/api/v1/memberships/me'),
};

export const supportApi = {
  getMyTickets: () => apiRequest<PagedResponse<SupportTicket>>('/api/v1/support/tickets?size=20'),
  createTicket: (payload: { subject: string; description: string; categoryId?: number; priorityId?: number }) =>
    apiRequest<SupportTicket>('/api/v1/support/tickets', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
};

export const notificationApi = {
  getMyNotifications: () => apiRequest<SpringPage<UserNotification>>('/api/v1/notifications/me?size=20'),
  markAsRead: (recipientId: number) =>
    apiRequest<UserNotification>(`/api/v1/notifications/${recipientId}/read`, { method: 'PATCH' }),
};

export const complianceApi = {
  getConsents: () => apiRequest<Array<Record<string, unknown>>>('/api/v1/compliance/consents/me'),
  recordConsent: (consentType: string, consentVersion: string, accepted: boolean) =>
    apiRequest<Record<string, unknown>>('/api/v1/compliance/consents', {
      method: 'POST',
      body: JSON.stringify({ consentType, consentVersion, accepted }),
    }),
  getPrivacyRequests: () => apiRequest<SpringPage<Record<string, unknown>>>('/api/v1/compliance/privacy-requests/me'),
  submitPrivacyRequest: (requestType: string, description: string) =>
    apiRequest<Record<string, unknown>>('/api/v1/compliance/privacy-requests', {
      method: 'POST',
      body: JSON.stringify({ requestType, description }),
    }),
};

export const adminApi = {
  getUsers: (page = 0, size = 20) => apiRequest<PagedResponse<Record<string, unknown>>>(`/api/v1/admin/users?page=${page}&size=${size}`),
  createAdmin: (payload: { fullName: string; email: string; mobileNumber: string; initialPassword: string; roleNames: string[] }) =>
    apiRequest<Record<string, unknown>>('/api/v1/admin/users/admins', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  updateUserStatus: (userId: number, targetStatus: string, reason: string) =>
    apiRequest<Record<string, unknown>>(`/api/v1/admin/users/${userId}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ targetStatus, reason }),
    }),
  getOrders: (page = 0, size = 20) => apiRequest<PagedResponse<Order>>(`/api/v1/admin/orders?page=${page}&size=${size}`),
  getPayments: (page = 0, size = 20) => apiRequest<PagedResponse<PaymentResponse>>(`/api/v1/admin/payments?page=${page}&size=${size}`),
  getCatalogProducts: (page = 0, size = 20) => apiRequest<PagedResponse<Product>>(`/api/v1/catalog/admin/products?page=${page}&size=${size}`),
  getAnalyticsDashboard: () => apiRequest<Record<string, unknown>>('/api/v1/analytics/executive-dashboard'),
  getFinanceTransactions: () => apiRequest<SpringPage<Record<string, unknown>>>('/api/v1/admin/finance/transactions?size=20'),
  getSuppliers: () => apiRequest<SpringPage<Record<string, unknown>>>('/api/v1/admin/procurement/suppliers?size=20'),
  getDeliveryPartners: () => apiRequest<SpringPage<Record<string, unknown>>>('/api/v1/delivery/partners?size=20'),
  getCampaigns: () => apiRequest<SpringPage<Record<string, unknown>>>('/api/v1/admin/marketing/campaigns?size=20'),
  getRoles: () => apiRequest<Array<Record<string, unknown>>>('/api/v1/security/roles'),
  getWarehouses: () => apiRequest<PagedResponse<Record<string, unknown>>>('/api/v1/inventory/warehouses?size=20'),
};
