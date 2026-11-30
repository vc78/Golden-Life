import { apiClient } from '@/services/api/client'

export type AdminModuleCode =
  | 'DASHBOARD'
  | 'PRODUCTS'
  | 'CATEGORIES'
  | 'INVENTORY'
  | 'ORDERS'
  | 'CUSTOMERS'
  | 'MEMBERSHIPS'
  | 'ASSISTANCE'
  | 'REPORTS'
  | 'COUPONS'
  | 'REVIEWS'
  | 'SETTINGS'

export interface ModulePermission {
  moduleCode: AdminModuleCode | string
  view: boolean
  create: boolean
  edit: boolean
  delete: boolean
  export: boolean
  approve: boolean
  manage: boolean
}

export interface AdminProfile {
  userId: number
  fullName: string
  email: string
  mobileNumber: string
  role: 'SUPER_ADMIN' | 'ADMIN' | string
  superAdmin: boolean
  accountStatus: string
  permissions: ModulePermission[]
}

export interface AdminActivityLogItem {
  id: number
  adminUserId: number
  adminName: string
  adminEmail?: string
  action: string
  moduleCode: string
  recordId?: string
  previousValues?: string
  updatedValues?: string
  ipAddress?: string
  createdAt: string
}

export interface AdminNotificationItem {
  id: string
  title: string
  module: string
  to: string
  severity: 'INFO' | 'WARNING' | string
}

export interface EnterpriseAnalyticsResponse {
  range: string
  startDate: string
  endDate: string
  currency: string
  totalRevenue?: number
  revenueGrowthPct?: number
  totalOrders?: number
  pendingOrders?: number
  processingOrders?: number
  shippedOrders?: number
  completedOrders?: number
  cancelledOrders?: number
  refundedOrders?: number
  revenueSeries?: { date: string; revenue: number; orders: number }[]
  orderStatusDistribution?: Record<string, number>
  paymentMethodDistribution?: Record<string, number>
  categorySales?: Record<string, number>
  topProducts?: { name: string; revenue: number; quantity: number }[]
  totalCustomers?: number
  activeCustomers?: number
  inactiveCustomers?: number
  totalProducts?: number
  activeProducts?: number
  lowStockProducts?: number
  outOfStockProducts?: number
  totalMemberships?: number
  activeMemberships?: number
  expiredMemberships?: number
  totalMembershipRevenue?: number
  totalReferralRevenue?: number
  totalEnquiries?: number
  openEnquiries?: number
}

export interface CouponItem {
  id: number
  couponCode: string
  description?: string
  discountType: 'PERCENTAGE' | 'FIXED' | string
  discountValue: number
  minOrderAmount?: number
  maxDiscountAmount?: number
  usageLimit?: number
  perCustomerLimit?: number
  usedCount: number
  applicableScope: string
  applicableTargetId?: string
  startDate?: string
  expiryDate?: string
  active: boolean
  createdAt?: string
}

export interface AdminReviewItem {
  reviewId: number
  customerName: string
  productId: number
  productName: string
  productImageUrl?: string
  rating: number
  title?: string
  comment?: string
  verifiedPurchase: boolean
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'HIDDEN' | string
  createdAt: string
}

export interface InventoryItemRow {
  stockId: number
  productId: number
  productName: string
  variantName: string
  sku: string
  categoryName: string
  totalQuantity: number
  reservedQuantity: number
  availableQuantity: number
  reorderThreshold: number
  status: 'IN_STOCK' | 'LOW_STOCK' | 'OUT_OF_STOCK' | string
  unitPrice: number
  lastUpdated?: string
}

export interface InventoryOverviewResponse {
  totalItems: number
  availableStock: number
  lowStockCount: number
  outOfStockCount: number
  inventoryValuation: number
  items: InventoryItemRow[]
}

export const adminEnterpriseService = {
  async getMyProfile(signal?: AbortSignal): Promise<AdminProfile> {
    const { data } = await apiClient.get<AdminProfile>('/api/admin/rbac/me', { signal })
    return data
  },

  async listAdmins(signal?: AbortSignal): Promise<AdminProfile[]> {
    const { data } = await apiClient.get<AdminProfile[]>('/api/admin/rbac/admins', { signal })
    return data
  },

  async createAdmin(payload: {
    fullName: string
    email: string
    mobileNumber?: string
    password: string
    permissions: ModulePermission[]
  }): Promise<AdminProfile> {
    const { data } = await apiClient.post<AdminProfile>('/api/admin/rbac/admins', payload)
    return data
  },

  async updatePermissions(userId: number, permissions: ModulePermission[]): Promise<AdminProfile> {
    const { data } = await apiClient.put<AdminProfile>(
      `/api/admin/rbac/admins/${userId}/permissions`,
      permissions,
    )
    return data
  },

  async updateAdminStatus(userId: number, active: boolean): Promise<AdminProfile> {
    const { data } = await apiClient.patch<AdminProfile>(
      `/api/admin/rbac/admins/${userId}/status`,
      { active },
    )
    return data
  },

  async revokeAdminSessions(userId: number): Promise<void> {
    await apiClient.post(`/api/admin/rbac/admins/${userId}/revoke-sessions`)
  },

  async resetAdminPassword(userId: number, newPassword: string): Promise<void> {
    await apiClient.post(`/api/admin/rbac/admins/${userId}/reset-password`, { newPassword })
  },

  async listActivityLogs(
    params?: { adminUserId?: number; moduleCode?: string },
    signal?: AbortSignal,
  ): Promise<AdminActivityLogItem[]> {
    const { data } = await apiClient.get<AdminActivityLogItem[]>(
      '/api/admin/rbac/activity-logs',
      { params, signal },
    )
    return data
  },

  async getAnalytics(
    params: { range: string; fromDate?: string; toDate?: string },
    signal?: AbortSignal,
  ): Promise<EnterpriseAnalyticsResponse> {
    const { data } = await apiClient.get<EnterpriseAnalyticsResponse>(
      '/api/admin/enterprise/analytics',
      { params, signal },
    )
    return data
  },

  async getNotifications(signal?: AbortSignal): Promise<AdminNotificationItem[]> {
    const { data } = await apiClient.get<AdminNotificationItem[]>(
      '/api/admin/enterprise/notifications',
      { signal },
    )
    return data
  },

  async getOrderDetail(orderId: string): Promise<Record<string, unknown>> {
    const { data } = await apiClient.get<Record<string, unknown>>(
      `/api/admin/enterprise/orders/${orderId}/detail`,
    )
    return data
  },

  async getInventory(
    params?: { q?: string; stockFilter?: string },
    signal?: AbortSignal,
  ): Promise<InventoryOverviewResponse> {
    const { data } = await apiClient.get<InventoryOverviewResponse>(
      '/api/admin/enterprise/inventory',
      { params, signal },
    )
    return data
  },

  async adjustStock(payload: { stockId: number; delta: number; reason: string }) {
    const { data } = await apiClient.post('/api/admin/enterprise/inventory/adjust', payload)
    return data
  },

  async getCustomerProfile(userId: string): Promise<Record<string, unknown>> {
    const { data } = await apiClient.get<Record<string, unknown>>(
      `/api/admin/enterprise/customers/${userId}/profile`,
    )
    return data
  },

  async toggleCustomerStatus(userId: string, active: boolean) {
    const { data } = await apiClient.patch(`/api/admin/enterprise/customers/${userId}/status`, {
      active,
    })
    return data
  },

  async listMemberships(signal?: AbortSignal): Promise<Record<string, unknown>[]> {
    const { data } = await apiClient.get<Record<string, unknown>[]>(
      '/api/admin/enterprise/memberships',
      { signal },
    )
    return data
  },

  async listCoupons(signal?: AbortSignal): Promise<CouponItem[]> {
    const { data } = await apiClient.get<CouponItem[]>('/api/admin/coupons', { signal })
    return data
  },

  async createCoupon(payload: Partial<CouponItem>): Promise<CouponItem> {
    const { data } = await apiClient.post<CouponItem>('/api/admin/coupons', payload)
    return data
  },

  async updateCoupon(id: number, payload: Partial<CouponItem>): Promise<CouponItem> {
    const { data } = await apiClient.put<CouponItem>(`/api/admin/coupons/${id}`, payload)
    return data
  },

  async deleteCoupon(id: number): Promise<void> {
    await apiClient.delete(`/api/admin/coupons/${id}`)
  },

  async listReviews(
    params?: { rating?: number; status?: string; q?: string },
    signal?: AbortSignal,
  ): Promise<AdminReviewItem[]> {
    const { data } = await apiClient.get<AdminReviewItem[]>('/api/admin/reviews', {
      params,
      signal,
    })
    return data
  },

  async moderateReview(reviewId: number, status: string): Promise<AdminReviewItem> {
    const { data } = await apiClient.patch<AdminReviewItem>(
      `/api/admin/reviews/${reviewId}/status`,
      { status },
    )
    return data
  },

  async deleteReview(reviewId: number): Promise<void> {
    await apiClient.delete(`/api/admin/reviews/${reviewId}`)
  },
}
