import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  adminEnterpriseService,
  type AdminModuleCode,
  type AdminProfile,
  type ModulePermission,
} from '@/services/admin/adminEnterpriseService'

export const adminEnterpriseKeys = {
  all: ['admin-enterprise'] as const,
  me: () => [...adminEnterpriseKeys.all, 'me'] as const,
  admins: () => [...adminEnterpriseKeys.all, 'admins'] as const,
  logs: (adminUserId?: number, moduleCode?: string) =>
    [...adminEnterpriseKeys.all, 'logs', adminUserId ?? 0, moduleCode ?? ''] as const,
  analytics: (range: string, fromDate?: string, toDate?: string) =>
    [...adminEnterpriseKeys.all, 'analytics', range, fromDate ?? '', toDate ?? ''] as const,
  notifications: () => [...adminEnterpriseKeys.all, 'notifications'] as const,
  inventory: (q?: string, stockFilter?: string) =>
    [...adminEnterpriseKeys.all, 'inventory', q ?? '', stockFilter ?? ''] as const,
  memberships: () => [...adminEnterpriseKeys.all, 'memberships'] as const,
  coupons: () => [...adminEnterpriseKeys.all, 'coupons'] as const,
  reviews: (rating?: number, status?: string, q?: string) =>
    [...adminEnterpriseKeys.all, 'reviews', rating ?? 0, status ?? '', q ?? ''] as const,
}

export function hasModulePermission(
  profile: AdminProfile | undefined,
  moduleCode: AdminModuleCode,
  action: 'view' | 'create' | 'edit' | 'delete' | 'export' | 'approve' | 'manage' = 'view',
): boolean {
  if (!profile) return false
  if (profile.superAdmin) return true
  if (moduleCode === 'SETTINGS') return false
  const perm = profile.permissions.find((p) => p.moduleCode === moduleCode)
  if (!perm) return false
  return Boolean(perm[action] || perm.manage)
}

export function useMyAdminProfile() {
  return useQuery({
    queryKey: adminEnterpriseKeys.me(),
    queryFn: ({ signal }) => adminEnterpriseService.getMyProfile(signal),
    retry: false,
  })
}

export function useAdminAccounts(enabled = true) {
  return useQuery({
    queryKey: adminEnterpriseKeys.admins(),
    queryFn: ({ signal }) => adminEnterpriseService.listAdmins(signal),
    enabled,
    retry: false,
  })
}

export function useCreateAdminAccount() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: adminEnterpriseService.createAdmin,
    onSuccess: () => qc.invalidateQueries({ queryKey: adminEnterpriseKeys.admins() }),
  })
}

export function useUpdateAdminPermissions() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ userId, permissions }: { userId: number; permissions: ModulePermission[] }) =>
      adminEnterpriseService.updatePermissions(userId, permissions),
    onSuccess: () => qc.invalidateQueries({ queryKey: adminEnterpriseKeys.all }),
  })
}

export function useUpdateAdminStatus() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ userId, active }: { userId: number; active: boolean }) =>
      adminEnterpriseService.updateAdminStatus(userId, active),
    onSuccess: () => qc.invalidateQueries({ queryKey: adminEnterpriseKeys.admins() }),
  })
}

export function useRevokeAdminSessions() {
  return useMutation({
    mutationFn: (userId: number) => adminEnterpriseService.revokeAdminSessions(userId),
  })
}

export function useResetAdminPassword() {
  return useMutation({
    mutationFn: ({ userId, newPassword }: { userId: number; newPassword: string }) =>
      adminEnterpriseService.resetAdminPassword(userId, newPassword),
  })
}

export function useAdminActivityLogs(
  params?: { adminUserId?: number; moduleCode?: string },
  enabled = true,
) {
  return useQuery({
    queryKey: adminEnterpriseKeys.logs(params?.adminUserId, params?.moduleCode),
    queryFn: ({ signal }) => adminEnterpriseService.listActivityLogs(params, signal),
    enabled,
    retry: false,
  })
}

export function useEnterpriseAnalytics(range: string, fromDate?: string, toDate?: string) {
  return useQuery({
    queryKey: adminEnterpriseKeys.analytics(range, fromDate, toDate),
    queryFn: ({ signal }) =>
      adminEnterpriseService.getAnalytics({ range, fromDate, toDate }, signal),
    retry: false,
  })
}

export function useAdminNotifications() {
  return useQuery({
    queryKey: adminEnterpriseKeys.notifications(),
    queryFn: ({ signal }) => adminEnterpriseService.getNotifications(signal),
    retry: false,
  })
}

export function useEnterpriseInventory(q?: string, stockFilter?: string) {
  return useQuery({
    queryKey: adminEnterpriseKeys.inventory(q, stockFilter),
    queryFn: ({ signal }) => adminEnterpriseService.getInventory({ q, stockFilter }, signal),
    retry: false,
  })
}

export function useAdjustStock() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: adminEnterpriseService.adjustStock,
    onSuccess: () => qc.invalidateQueries({ queryKey: adminEnterpriseKeys.all }),
  })
}

export function useEnterpriseMemberships() {
  return useQuery({
    queryKey: adminEnterpriseKeys.memberships(),
    queryFn: ({ signal }) => adminEnterpriseService.listMemberships(signal),
    retry: false,
  })
}

export function useAdminCoupons() {
  return useQuery({
    queryKey: adminEnterpriseKeys.coupons(),
    queryFn: ({ signal }) => adminEnterpriseService.listCoupons(signal),
    retry: false,
  })
}

export function useSaveCoupon() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ id, payload }: { id?: number; payload: Record<string, unknown> }) =>
      id
        ? adminEnterpriseService.updateCoupon(id, payload)
        : adminEnterpriseService.createCoupon(payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: adminEnterpriseKeys.coupons() }),
  })
}

export function useDeleteCoupon() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (id: number) => adminEnterpriseService.deleteCoupon(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: adminEnterpriseKeys.coupons() }),
  })
}

export function useAdminReviews(rating?: number, status?: string, q?: string) {
  return useQuery({
    queryKey: adminEnterpriseKeys.reviews(rating, status, q),
    queryFn: ({ signal }) => adminEnterpriseService.listReviews({ rating, status, q }, signal),
    retry: false,
  })
}

export function useModerateReview() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ reviewId, status }: { reviewId: number; status: string }) =>
      adminEnterpriseService.moderateReview(reviewId, status),
    onSuccess: () => qc.invalidateQueries({ queryKey: adminEnterpriseKeys.all }),
  })
}

export function useDeleteReview() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (reviewId: number) => adminEnterpriseService.deleteReview(reviewId),
    onSuccess: () => qc.invalidateQueries({ queryKey: adminEnterpriseKeys.all }),
  })
}
