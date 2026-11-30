import { apiClient } from '@/services/api/client'
import type { ProductSummary } from '@/types/catalogue'
import type {
  BenefitCategory,
  BenefitDetail,
  CreateServiceRequestPayload,
  DocumentAccessResponse,
  KitSelectionItem,
  KitValidationResponse,
  MembershipCheckoutResponse,
  MembershipOverview,
  MembershipPlan,
  MembershipStatus,
  ReferralLifecycleStatus,
  ReferralRecord,
  ReferralSummary,
  RewardTransaction,
  ServiceCategoryInfo,
  ServiceFeedbackPayload,
  ServiceRequestItem,
} from '@/types/membership'

/**
 * Membership, Benefits, Documents, Service Requests, Referrals, and Rewards API service.
 * Endpoints represent the expected Spring Boot REST contracts to be verified
 * against backend controllers.
 */
export const membershipService = {
  async getOverview(signal?: AbortSignal): Promise<MembershipOverview> {
    const { data } = await apiClient.get<MembershipOverview>('/api/memberships/overview', {
      signal,
    })
    return data
  },

  async getPlans(signal?: AbortSignal): Promise<MembershipPlan[]> {
    const { data } = await apiClient.get<MembershipPlan[]>('/api/memberships/plans', { signal })
    return data.filter((p) => p.active)
  },

  async getMyMembership(signal?: AbortSignal): Promise<MembershipStatus | null> {
    const { data } = await apiClient.get<MembershipStatus | null>('/api/memberships/me', {
      signal,
    })
    return data
  },

  async getEligibleKitProducts(
    planId: string,
    signal?: AbortSignal,
  ): Promise<ProductSummary[]> {
    const { data } = await apiClient.get<ProductSummary[]>(
      `/api/memberships/plans/${encodeURIComponent(planId)}/kit-products`,
      { signal },
    )
    return data
  },

  async validateKit(
    planId: string,
    items: KitSelectionItem[],
  ): Promise<KitValidationResponse> {
    const { data } = await apiClient.post<KitValidationResponse>(
      `/api/memberships/plans/${encodeURIComponent(planId)}/kit/validate`,
      { items },
    )
    return data
  },

  async purchaseMembership(
    planId: string,
    items: KitSelectionItem[],
  ): Promise<MembershipCheckoutResponse> {
    const { data } = await apiClient.post<MembershipCheckoutResponse>(
      `/api/memberships/plans/${encodeURIComponent(planId)}/checkout`,
      { items },
    )
    return data
  },

  async getBenefitCategories(signal?: AbortSignal): Promise<BenefitCategory[]> {
    const { data } = await apiClient.get<BenefitCategory[]>('/api/benefits/categories', {
      signal,
    })
    return data.filter((c) => c.active).sort((a, b) => a.displayOrder - b.displayOrder)
  },

  async getBenefitDetail(slug: string, signal?: AbortSignal): Promise<BenefitDetail> {
    const { data } = await apiClient.get<BenefitDetail>(
      `/api/benefits/${encodeURIComponent(slug)}`,
      { signal },
    )
    return data
  },

  async requestDocumentAccess(documentId: string): Promise<DocumentAccessResponse> {
    const { data } = await apiClient.post<DocumentAccessResponse>(
      `/api/benefits/documents/${encodeURIComponent(documentId)}/access`,
    )
    return data
  },

  async getServiceCategories(signal?: AbortSignal): Promise<ServiceCategoryInfo[]> {
    const { data } = await apiClient.get<ServiceCategoryInfo[]>('/api/services', { signal })
    return data
  },

  async getMyServiceRequests(
    serviceSlug?: string,
    signal?: AbortSignal,
  ): Promise<ServiceRequestItem[]> {
    const { data } = await apiClient.get<ServiceRequestItem[]>('/api/services/requests', {
      params: serviceSlug ? { serviceSlug } : undefined,
      signal,
    })
    return data
  },

  async createServiceRequest(
    payload: CreateServiceRequestPayload,
  ): Promise<ServiceRequestItem> {
    const { data } = await apiClient.post<ServiceRequestItem>('/api/services/requests', payload)
    return data
  },

  async confirmServiceCompletion(requestId: string): Promise<ServiceRequestItem> {
    const { data } = await apiClient.post<ServiceRequestItem>(
      `/api/services/requests/${encodeURIComponent(requestId)}/confirm`,
    )
    return data
  },

  async submitServiceFeedback(
    requestId: string,
    payload: ServiceFeedbackPayload,
  ): Promise<ServiceRequestItem> {
    const { data } = await apiClient.post<ServiceRequestItem>(
      `/api/services/requests/${encodeURIComponent(requestId)}/feedback`,
      payload,
    )
    return data
  },

  async getReferralSummary(signal?: AbortSignal): Promise<ReferralSummary> {
    const { data } = await apiClient.get<ReferralSummary>('/api/referrals/me', { signal })
    return data
  },

  async getReferrals(
    status?: ReferralLifecycleStatus,
    signal?: AbortSignal,
  ): Promise<ReferralRecord[]> {
    const { data } = await apiClient.get<ReferralRecord[]>('/api/referrals/tracking', {
      params: status ? { status } : undefined,
      signal,
    })
    return data
  },

  async getRewardTransactions(signal?: AbortSignal): Promise<RewardTransaction[]> {
    const { data } = await apiClient.get<RewardTransaction[]>('/api/rewards/transactions', {
      signal,
    })
    return data
  },
}
