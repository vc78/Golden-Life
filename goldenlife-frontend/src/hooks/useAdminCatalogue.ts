import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { catalogueKeys } from '@/hooks/useCatalogue'
import {
  adminCatalogueService,
  type UpsertCategoryPayload,
  type UpsertDomainPayload,
  type UpsertProductPayload,
  type UpsertVariantPayload,
} from '@/services/admin/adminCatalogueService'
import type { BannerUpsertPayload, SectionUpsertPayload } from '@/types/catalogue'

export const adminCatalogueKeys = {
  all: ['admin-catalogue'] as const,
  domains: () => [...adminCatalogueKeys.all, 'domains'] as const,
  products: (page: number, q?: string) =>
    [...adminCatalogueKeys.all, 'products', page, q ?? ''] as const,
  banners: (includeDeleted = false) =>
    [...adminCatalogueKeys.all, 'banners', includeDeleted] as const,
  bannerVersions: (id: string) => [...adminCatalogueKeys.all, 'banner-versions', id] as const,
  sections: (includeDeleted = false) =>
    [...adminCatalogueKeys.all, 'sections', includeDeleted] as const,
  preview: () => [...adminCatalogueKeys.all, 'preview'] as const,
  history: (q?: string, contentType?: string, action?: string) =>
    [...adminCatalogueKeys.all, 'history', q ?? '', contentType ?? '', action ?? ''] as const,
  media: (q?: string, fromDate?: string) =>
    [...adminCatalogueKeys.all, 'media', q ?? '', fromDate ?? ''] as const,
}

export function useAdminDomains() {
  return useQuery({
    queryKey: adminCatalogueKeys.domains(),
    queryFn: ({ signal }) => adminCatalogueService.listAllDomains(signal),
    retry: false,
  })
}

export function useCreateDomain() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: UpsertDomainPayload) =>
      adminCatalogueService.createDomain(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: adminCatalogueKeys.domains() })
      queryClient.invalidateQueries({ queryKey: catalogueKeys.all })
    },
  })
}

export function useCreateCategory() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: UpsertCategoryPayload) =>
      adminCatalogueService.createCategory(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: adminCatalogueKeys.domains() })
      queryClient.invalidateQueries({ queryKey: catalogueKeys.all })
    },
  })
}

export function useAdminProducts(page = 1, q?: string) {
  return useQuery({
    queryKey: adminCatalogueKeys.products(page, q),
    queryFn: ({ signal }) => adminCatalogueService.listAdminProducts(page, q, signal),
    retry: false,
  })
}

export function useCreateProduct() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: UpsertProductPayload) =>
      adminCatalogueService.createProduct(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: adminCatalogueKeys.all })
      queryClient.invalidateQueries({ queryKey: catalogueKeys.all })
    },
  })
}

export function useToggleProductPublish() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ productId, active }: { productId: string; active: boolean }) =>
      adminCatalogueService.toggleProductPublish(productId, active),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: adminCatalogueKeys.all })
      queryClient.invalidateQueries({ queryKey: catalogueKeys.all })
    },
  })
}

export function useAddProductVariant() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({
      productId,
      payload,
    }: {
      productId: string
      payload: UpsertVariantPayload
    }) => adminCatalogueService.addProductVariant(productId, payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: adminCatalogueKeys.all })
      queryClient.invalidateQueries({ queryKey: catalogueKeys.all })
    },
  })
}

function invalidateCmsQueries(queryClient: ReturnType<typeof useQueryClient>) {
  queryClient.invalidateQueries({ queryKey: adminCatalogueKeys.all })
  queryClient.invalidateQueries({ queryKey: catalogueKeys.homepage() })
}

export function useAdminBanners(includeDeleted = false) {
  return useQuery({
    queryKey: adminCatalogueKeys.banners(includeDeleted),
    queryFn: ({ signal }) => adminCatalogueService.listBanners(includeDeleted, signal),
    retry: false,
  })
}

export function useCreateBanner() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: BannerUpsertPayload) => adminCatalogueService.createBanner(payload),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useUpdateBanner() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, payload }: { id: string; payload: BannerUpsertPayload }) =>
      adminCatalogueService.updateBanner(id, payload),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function usePublishBanner() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => adminCatalogueService.publishBanner(id),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useUnpublishBanner() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => adminCatalogueService.unpublishBanner(id),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useDuplicateBanner() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => adminCatalogueService.duplicateBanner(id),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useUndoBanner() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, expectedVersion }: { id: string; expectedVersion?: number }) =>
      adminCatalogueService.undoBanner(id, expectedVersion),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useBannerVersions(id: string | null) {
  return useQuery({
    queryKey: adminCatalogueKeys.bannerVersions(id ?? ''),
    queryFn: ({ signal }) => adminCatalogueService.listBannerVersions(id!, signal),
    enabled: Boolean(id),
    retry: false,
  })
}

export function useRestoreBannerVersion() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({
      id,
      versionId,
      expectedVersion,
    }: {
      id: string
      versionId: string
      expectedVersion?: number
    }) => adminCatalogueService.restoreBannerVersion(id, versionId, expectedVersion),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useSoftDeleteBanner() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => adminCatalogueService.softDeleteBanner(id),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useRestoreDeletedBanner() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => adminCatalogueService.restoreDeletedBanner(id),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function usePermanentDeleteBanner() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => adminCatalogueService.permanentDeleteBanner(id),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useAdminHomepageSections(includeDeleted = false) {
  return useQuery({
    queryKey: adminCatalogueKeys.sections(includeDeleted),
    queryFn: ({ signal }) => adminCatalogueService.listHomepageSections(includeDeleted, signal),
    retry: false,
  })
}

export function useSaveHomepageSection() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (payload: SectionUpsertPayload) =>
      adminCatalogueService.saveHomepageSection(payload),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useUpdateHomepageSection() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, payload }: { id: string; payload: SectionUpsertPayload }) =>
      adminCatalogueService.updateHomepageSection(id, payload),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useDuplicateHomepageSection() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => adminCatalogueService.duplicateHomepageSection(id),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useReorderHomepageSections() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (orderedIds: number[]) =>
      adminCatalogueService.reorderHomepageSections(orderedIds),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useSoftDeleteHomepageSection() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => adminCatalogueService.softDeleteHomepageSection(id),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useRestoreHomepageSection() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => adminCatalogueService.restoreHomepageSection(id),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function usePermanentDeleteHomepageSection() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => adminCatalogueService.permanentDeleteHomepageSection(id),
    onSuccess: () => invalidateCmsQueries(queryClient),
  })
}

export function useHomepagePreview(enabled = true) {
  return useQuery({
    queryKey: adminCatalogueKeys.preview(),
    queryFn: ({ signal }) => adminCatalogueService.getHomepagePreview(signal),
    enabled,
    retry: false,
  })
}

export function usePublishingHistory(
  params?: { q?: string; contentType?: string; action?: string },
  enabled = true,
) {
  return useQuery({
    queryKey: adminCatalogueKeys.history(params?.q, params?.contentType, params?.action),
    queryFn: ({ signal }) => adminCatalogueService.listPublishingHistory(params, signal),
    enabled,
    retry: false,
  })
}

export function useAdminMedia(
  params?: { q?: string; fromDate?: string },
  enabled = true,
) {
  return useQuery({
    queryKey: adminCatalogueKeys.media(params?.q, params?.fromDate),
    queryFn: ({ signal }) => adminCatalogueService.listMedia(params, signal),
    enabled,
    retry: false,
  })
}

export function useUploadMedia() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ file, onProgress }: { file: File; onProgress?: (pct: number) => void }) =>
      adminCatalogueService.uploadMedia(file, onProgress),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: adminCatalogueKeys.all })
    },
  })
}

export function useDeleteMedia() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => adminCatalogueService.deleteMedia(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: adminCatalogueKeys.all })
    },
  })
}
