import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { membershipService } from '@/services/membership/membershipService'
import type {
  CreateServiceRequestPayload,
  KitSelectionItem,
  ReferralLifecycleStatus,
  ServiceFeedbackPayload,
} from '@/types/membership'

export const membershipKeys = {
  all: ['membership'] as const,
  overview: () => [...membershipKeys.all, 'overview'] as const,
  plans: () => [...membershipKeys.all, 'plans'] as const,
  me: () => [...membershipKeys.all, 'me'] as const,
  kitProducts: (planId: string) => [...membershipKeys.all, 'kit-products', planId] as const,
  benefitCategories: () => [...membershipKeys.all, 'benefit-categories'] as const,
  benefitDetail: (slug: string) => [...membershipKeys.all, 'benefit-detail', slug] as const,
  services: () => [...membershipKeys.all, 'services'] as const,
  serviceRequests: (slug?: string) =>
    [...membershipKeys.all, 'service-requests', slug ?? 'all'] as const,
  referralSummary: () => [...membershipKeys.all, 'referral-summary'] as const,
  referrals: (status?: ReferralLifecycleStatus) =>
    [...membershipKeys.all, 'referrals', status ?? 'ALL'] as const,
  rewardTransactions: () => [...membershipKeys.all, 'reward-transactions'] as const,
}

export function useMembershipOverview() {
  return useQuery({
    queryKey: membershipKeys.overview(),
    queryFn: ({ signal }) => membershipService.getOverview(signal),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function useMembershipPlans() {
  return useQuery({
    queryKey: membershipKeys.plans(),
    queryFn: ({ signal }) => membershipService.getPlans(signal),
    staleTime: 5 * 60 * 1000,
    retry: false,
  })
}

export function useMyMembership() {
  return useQuery({
    queryKey: membershipKeys.me(),
    queryFn: ({ signal }) => membershipService.getMyMembership(signal),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function useEligibleKitProducts(planId: string | undefined) {
  return useQuery({
    queryKey: membershipKeys.kitProducts(planId ?? ''),
    queryFn: ({ signal }) => membershipService.getEligibleKitProducts(planId!, signal),
    enabled: Boolean(planId),
    staleTime: 2 * 60 * 1000,
    retry: false,
  })
}

export function useValidateKit() {
  return useMutation({
    mutationFn: ({ planId, items }: { planId: string; items: KitSelectionItem[] }) =>
      membershipService.validateKit(planId, items),
  })
}

export function usePurchaseMembership() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ planId, items }: { planId: string; items: KitSelectionItem[] }) =>
      membershipService.purchaseMembership(planId, items),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: membershipKeys.all })
    },
  })
}

export function useBenefitCategories() {
  return useQuery({
    queryKey: membershipKeys.benefitCategories(),
    queryFn: ({ signal }) => membershipService.getBenefitCategories(signal),
    staleTime: 5 * 60 * 1000,
    retry: false,
  })
}

export function useBenefitDetail(slug: string | undefined) {
  return useQuery({
    queryKey: membershipKeys.benefitDetail(slug ?? ''),
    queryFn: ({ signal }) => membershipService.getBenefitDetail(slug!, signal),
    enabled: Boolean(slug),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function useRequestDocumentAccess() {
  return useMutation({
    mutationFn: (documentId: string) =>
      membershipService.requestDocumentAccess(documentId),
  })
}

export function useServiceCategories() {
  return useQuery({
    queryKey: membershipKeys.services(),
    queryFn: ({ signal }) => membershipService.getServiceCategories(signal),
    staleTime: 5 * 60 * 1000,
    retry: false,
  })
}

export function useMyServiceRequests(serviceSlug?: string) {
  return useQuery({
    queryKey: membershipKeys.serviceRequests(serviceSlug),
    queryFn: ({ signal }) => membershipService.getMyServiceRequests(serviceSlug, signal),
    staleTime: 30 * 1000,
    retry: false,
  })
}

export function useCreateServiceRequest() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: CreateServiceRequestPayload) =>
      membershipService.createServiceRequest(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: membershipKeys.all })
    },
  })
}

export function useConfirmServiceCompletion() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (requestId: string) =>
      membershipService.confirmServiceCompletion(requestId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: membershipKeys.all })
    },
  })
}

export function useSubmitServiceFeedback() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({
      requestId,
      payload,
    }: {
      requestId: string
      payload: ServiceFeedbackPayload
    }) => membershipService.submitServiceFeedback(requestId, payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: membershipKeys.all })
    },
  })
}

export function useReferralSummary() {
  return useQuery({
    queryKey: membershipKeys.referralSummary(),
    queryFn: ({ signal }) => membershipService.getReferralSummary(signal),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function useReferrals(status?: ReferralLifecycleStatus) {
  return useQuery({
    queryKey: membershipKeys.referrals(status),
    queryFn: ({ signal }) => membershipService.getReferrals(status, signal),
    staleTime: 30 * 1000,
    retry: false,
  })
}

export function useRewardTransactions() {
  return useQuery({
    queryKey: membershipKeys.rewardTransactions(),
    queryFn: ({ signal }) => membershipService.getRewardTransactions(signal),
    staleTime: 60 * 1000,
    retry: false,
  })
}
