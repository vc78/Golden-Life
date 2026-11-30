import { useMemo, useState } from 'react'
import {
  ArchiveRestore,
  CheckCircle2,
  Copy,
  Eye,
  EyeOff,
  GripVertical,
  History,
  Image as ImageIcon,
  Layers,
  Monitor,
  Pencil,
  RotateCcw,
  Search,
  ShieldCheck,
  Smartphone,
  Sparkles,
  Trash2,
  Undo2,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import { resolveMediaUrl } from '@/features/marketplace/components/HeroBannerCarousel'
import { ImageUploadField } from '@/pages/admin/cms/ImageUploadField'
import { BannerVersionModal } from '@/pages/admin/cms/BannerVersionModal'
import { LivePreviewPanel } from '@/pages/admin/cms/LivePreviewPanel'
import { SuperAdminRbacPanel } from '@/pages/admin/cms/SuperAdminRbacPanel'
import { useMyAdminProfile } from '@/hooks/useAdminEnterprise'
import {
  useAdminBanners,
  useAdminHomepageSections,
  useAdminMedia,
  useCreateBanner,
  useDeleteMedia,
  useDuplicateBanner,
  useDuplicateHomepageSection,
  usePermanentDeleteBanner,
  usePermanentDeleteHomepageSection,
  usePublishBanner,
  usePublishingHistory,
  useReorderHomepageSections,
  useRestoreDeletedBanner,
  useRestoreHomepageSection,
  useSaveHomepageSection,
  useSoftDeleteBanner,
  useSoftDeleteHomepageSection,
  useUndoBanner,
  useUnpublishBanner,
  useUpdateBanner,
  useUpdateHomepageSection,
} from '@/hooks/useAdminCatalogue'
import type {
  BannerUpsertPayload,
  HomepageSectionConfig,
  HomepageSectionType,
  PromoBanner,
  SectionUpsertPayload,
} from '@/types/catalogue'

type CmsTab = 'rbac' | 'banners' | 'sections' | 'preview' | 'history' | 'trash' | 'media'

interface ConfirmActionState {
  title: string
  description: string
  confirmLabel: string
  destructive?: boolean
  onConfirm: () => Promise<void>
}

function emptyBannerForm(): BannerUpsertPayload {
  return {
    title: '',
    subtitle: '',
    imageUrl: '',
    mobileImageUrl: '',
    altText: '',
    campaignName: '',
    primaryCtaLabel: 'Explore Now',
    primaryCtaHref: '/shop',
    secondaryCtaLabel: '',
    secondaryCtaHref: '',
    displayOrder: 1,
    active: true,
    status: 'PUBLISHED',
    startDate: '',
    endDate: '',
  }
}

function emptySectionForm(): SectionUpsertPayload {
  return {
    key: '',
    title: '',
    subtitle: '',
    description: '',
    backgroundImageUrl: '',
    type: 'PRODUCT_GRID',
    domainSlug: 'groceries',
    viewAllHref: '/shop',
    displayOrder: 1,
    active: true,
    startDate: '',
    endDate: '',
  }
}

function toInputDateTime(iso?: string): string {
  if (!iso) return ''
  return iso.slice(0, 16)
}

function extractErrorMessage(err: unknown, fallback: string): string {
  return (
    (err as { response?: { data?: { message?: string } } })?.response?.data?.message ?? fallback
  )
}

export function AdminSettingsPage() {
  const { data: profile, isLoading: profileLoading } = useMyAdminProfile()
  const [activeTab, setActiveTab] = useState<CmsTab>('rbac')
  const [feedback, setFeedback] = useState<{ type: 'success' | 'error'; text: string } | null>(
    null,
  )
  const [confirmModal, setConfirmModal] = useState<ConfirmActionState | null>(null)
  const [confirmBusy, setConfirmBusy] = useState(false)

  // Queries
  const bannersQuery = useAdminBanners(false)
  const deletedBannersQuery = useAdminBanners(true)
  const sectionsQuery = useAdminHomepageSections(false)
  const deletedSectionsQuery = useAdminHomepageSections(true)

  // Banner state
  const [editingBannerId, setEditingBannerId] = useState<string | null>(null)
  const [bannerForm, setBannerForm] = useState<BannerUpsertPayload>(emptyBannerForm)
  const [bannerPreviewMode, setBannerPreviewMode] = useState<'desktop' | 'mobile'>('desktop')
  const [versionModalBanner, setVersionModalBanner] = useState<PromoBanner | null>(null)

  const createBanner = useCreateBanner()
  const updateBanner = useUpdateBanner()
  const publishBanner = usePublishBanner()
  const unpublishBanner = useUnpublishBanner()
  const duplicateBanner = useDuplicateBanner()
  const undoBanner = useUndoBanner()
  const softDeleteBanner = useSoftDeleteBanner()
  const restoreDeletedBanner = useRestoreDeletedBanner()
  const permanentDeleteBanner = usePermanentDeleteBanner()

  // Section state
  const [editingSectionId, setEditingSectionId] = useState<string | null>(null)
  const [sectionForm, setSectionForm] = useState<SectionUpsertPayload>(emptySectionForm)
  const [dragSectionId, setDragSectionId] = useState<string | null>(null)

  const saveSection = useSaveHomepageSection()
  const updateSection = useUpdateHomepageSection()
  const duplicateSection = useDuplicateHomepageSection()
  const reorderSections = useReorderHomepageSections()
  const softDeleteSection = useSoftDeleteHomepageSection()
  const restoreSection = useRestoreHomepageSection()
  const permanentDeleteSection = usePermanentDeleteHomepageSection()

  // History filters
  const [historySearch, setHistorySearch] = useState('')
  const [historyContentType, setHistoryContentType] = useState('')
  const [historyAction, setHistoryAction] = useState('')
  const historyQuery = usePublishingHistory(
    {
      q: historySearch || undefined,
      contentType: historyContentType || undefined,
      action: historyAction || undefined,
    },
    activeTab === 'history',
  )

  // Media filters
  const [mediaSearch, setMediaSearch] = useState('')
  const [mediaFromDate, setMediaFromDate] = useState('')
  const mediaQuery = useAdminMedia(
    {
      q: mediaSearch || undefined,
      fromDate: mediaFromDate || undefined,
    },
    activeTab === 'media',
  )
  const deleteMedia = useDeleteMedia()
  const [newMediaUrl, setNewMediaUrl] = useState('')

  const notifySuccess = (text: string) => setFeedback({ type: 'success', text })
  const notifyError = (text: string) => setFeedback({ type: 'error', text })

  const handleSaveBanner = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!bannerForm.title.trim()) {
      notifyError('Banner headline is required.')
      return
    }
    try {
      if (editingBannerId) {
        await updateBanner.mutateAsync({ id: editingBannerId, payload: bannerForm })
        notifySuccess(`Banner "${bannerForm.title}" updated and version snapshot saved.`)
      } else {
        await createBanner.mutateAsync(bannerForm)
        notifySuccess(`Banner "${bannerForm.title}" created.`)
      }
      setEditingBannerId(null)
      setBannerForm(emptyBannerForm())
    } catch (err) {
      notifyError(extractErrorMessage(err, 'Failed to save promotional banner.'))
    }
  }

  const startEditBanner = (b: PromoBanner) => {
    setEditingBannerId(b.id)
    setBannerForm({
      title: b.title,
      subtitle: b.subtitle ?? '',
      imageUrl: b.imageUrl ?? '',
      mobileImageUrl: b.mobileImageUrl ?? '',
      altText: b.altText ?? '',
      campaignName: b.campaignName ?? '',
      primaryCtaLabel: b.primaryCtaLabel,
      primaryCtaHref: b.primaryCtaHref,
      secondaryCtaLabel: b.secondaryCtaLabel ?? '',
      secondaryCtaHref: b.secondaryCtaHref ?? '',
      displayOrder: b.displayOrder,
      active: b.active,
      status: b.status ?? (b.active ? 'PUBLISHED' : 'DRAFT'),
      startDate: toInputDateTime(b.startDate),
      endDate: toInputDateTime(b.endDate),
      expectedVersion: b.versionNumber,
    })
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const handleSaveSection = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!sectionForm.title.trim()) {
      notifyError('Section title is required.')
      return
    }
    try {
      if (editingSectionId) {
        await updateSection.mutateAsync({ id: editingSectionId, payload: sectionForm })
        notifySuccess(`Section "${sectionForm.title}" updated.`)
      } else {
        await saveSection.mutateAsync(sectionForm)
        notifySuccess(`Section "${sectionForm.title}" created.`)
      }
      setEditingSectionId(null)
      setSectionForm(emptySectionForm())
    } catch (err) {
      notifyError(extractErrorMessage(err, 'Failed to save homepage section.'))
    }
  }

  const startEditSection = (s: HomepageSectionConfig) => {
    setEditingSectionId(s.id)
    setSectionForm({
      key: s.key,
      title: s.title,
      subtitle: s.subtitle ?? '',
      description: s.description ?? '',
      backgroundImageUrl: s.backgroundImageUrl ?? '',
      type: s.type,
      domainSlug: s.domainSlug ?? '',
      viewAllHref: s.viewAllHref ?? '',
      displayOrder: s.displayOrder,
      active: s.active,
      startDate: toInputDateTime(s.startDate),
      endDate: toInputDateTime(s.endDate),
    })
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const handleSectionDrop = async (targetId: string) => {
    if (!dragSectionId || dragSectionId === targetId) return
    const list = [...(sectionsQuery.data ?? [])]
    const fromIdx = list.findIndex((s) => s.id === dragSectionId)
    const toIdx = list.findIndex((s) => s.id === targetId)
    if (fromIdx < 0 || toIdx < 0) return
    const [moved] = list.splice(fromIdx, 1)
    list.splice(toIdx, 0, moved)
    setDragSectionId(null)
    try {
      await reorderSections.mutateAsync(list.map((s) => Number(s.id)))
      notifySuccess('Homepage section order updated.')
    } catch (err) {
      notifyError(extractErrorMessage(err, 'Failed to reorder sections.'))
    }
  }

  const moveSectionByStep = async (index: number, delta: -1 | 1) => {
    const list = [...(sectionsQuery.data ?? [])]
    const targetIdx = index + delta
    if (targetIdx < 0 || targetIdx >= list.length) return
    const [moved] = list.splice(index, 1)
    list.splice(targetIdx, 0, moved)
    try {
      await reorderSections.mutateAsync(list.map((s) => Number(s.id)))
      notifySuccess('Homepage section order updated.')
    } catch (err) {
      notifyError(extractErrorMessage(err, 'Failed to reorder sections.'))
    }
  }

  const runConfirmed = async () => {
    if (!confirmModal) return
    setConfirmBusy(true)
    try {
      await confirmModal.onConfirm()
      setConfirmModal(null)
    } finally {
      setConfirmBusy(false)
    }
  }

  const deletedCount = useMemo(
    () => (deletedBannersQuery.data?.length ?? 0) + (deletedSectionsQuery.data?.length ?? 0),
    [deletedBannersQuery.data, deletedSectionsQuery.data],
  )

  const tabs: { id: CmsTab; label: string; icon: React.ReactNode; badge?: number }[] = [
    {
      id: 'rbac',
      label: 'Admin Accounts & RBAC',
      icon: <ShieldCheck className="h-4 w-4" />,
    },
    {
      id: 'banners',
      label: 'Promotional Banners',
      icon: <Sparkles className="h-4 w-4" />,
      badge: bannersQuery.data?.length,
    },
    {
      id: 'sections',
      label: 'Homepage Sections',
      icon: <Layers className="h-4 w-4" />,
      badge: sectionsQuery.data?.length,
    },
    { id: 'preview', label: 'Live Preview', icon: <Eye className="h-4 w-4" /> },
    { id: 'history', label: 'Publishing History', icon: <History className="h-4 w-4" /> },
    {
      id: 'trash',
      label: 'Deleted Items',
      icon: <Trash2 className="h-4 w-4" />,
      badge: deletedCount > 0 ? deletedCount : undefined,
    },
    { id: 'media', label: 'Image Library', icon: <ImageIcon className="h-4 w-4" /> },
  ]

  return (
    <div className="space-y-6">
      <div className="border-b border-border pb-4">
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground">
          Storefront Content &amp; Publishing CMS
        </h1>
        <p className="mt-1 text-sm text-muted-foreground">
          Manage promotional banners, homepage sections, scheduled campaigns, version history,
          media assets, and live storefront previews.
        </p>
      </div>

      {feedback && (
        <div
          className={`flex items-center justify-between gap-3 rounded-xl border px-4 py-3 text-sm font-medium ${
            feedback.type === 'success'
              ? 'border-primary/30 bg-primary/10 text-primary'
              : 'border-destructive/30 bg-destructive/10 text-destructive'
          }`}
        >
          <span className="flex items-center gap-2">
            {feedback.type === 'success' && <CheckCircle2 className="h-4 w-4 shrink-0" />}
            {feedback.text}
          </span>
          <button
            type="button"
            onClick={() => setFeedback(null)}
            className="text-xs underline opacity-80 hover:opacity-100"
          >
            Dismiss
          </button>
        </div>
      )}

      {/* Super Admin Gate */}
      {!profileLoading && profile && !profile.superAdmin ? (
        <div className="rounded-2xl border border-destructive/30 bg-destructive/10 p-6 text-sm font-medium text-destructive">
          Access Denied (403): Settings, Admin Accounts, and Dynamic RBAC are restricted
          exclusively to the Super Admin.
        </div>
      ) : (
        <>
          {/* CMS & Super Admin Tab Navigation */}
      <div className="flex flex-wrap gap-2 border-b border-border pb-3">
        {tabs.map((t) => (
          <button
            key={t.id}
            type="button"
            onClick={() => setActiveTab(t.id)}
            className={`inline-flex items-center gap-2 rounded-xl px-4 py-2 text-sm font-medium transition-colors ${
              activeTab === t.id
                ? 'bg-primary text-primary-foreground shadow-sm'
                : 'border border-border bg-card text-foreground hover:bg-surface'
            }`}
          >
            {t.icon}
            <span>{t.label}</span>
            {t.badge !== undefined && (
              <span
                className={`rounded-full px-2 py-0.5 text-[11px] font-semibold ${
                  activeTab === t.id
                    ? 'bg-white/20 text-white'
                    : 'bg-surface text-muted-foreground'
                }`}
              >
                {t.badge}
              </span>
            )}
          </button>
        ))}
      </div>

      {/* TAB 0: SUPER ADMIN RBAC & ACCOUNTS */}
      {activeTab === 'rbac' && <SuperAdminRbacPanel />}

      {/* TAB 1: PROMOTIONAL BANNERS */}
      {activeTab === 'banners' && (
        <div className="grid grid-cols-1 gap-6 xl:grid-cols-12">
          <div className="space-y-5 rounded-2xl border border-border bg-card p-6 xl:col-span-5">
            <div className="flex items-center justify-between gap-2">
              <h2 className="font-display text-lg font-semibold text-foreground">
                {editingBannerId ? 'Edit Promotional Banner' : 'Add Promotional Banner'}
              </h2>
              {editingBannerId && (
                <Button
                  type="button"
                  size="sm"
                  variant="ghost"
                  onClick={() => {
                    setEditingBannerId(null)
                    setBannerForm(emptyBannerForm())
                  }}
                >
                  Cancel Edit
                </Button>
              )}
            </div>

            <form onSubmit={handleSaveBanner} className="space-y-4">
              <div>
                <label className="mb-1 block text-xs font-medium text-foreground">Headline *</label>
                <input
                  required
                  value={bannerForm.title}
                  onChange={(e) => setBannerForm((p) => ({ ...p, title: e.target.value }))}
                  placeholder="Healthy Choices. Greater Opportunities."
                  className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                />
              </div>

              <div>
                <label className="mb-1 block text-xs font-medium text-foreground">Subtitle</label>
                <textarea
                  rows={2}
                  value={bannerForm.subtitle ?? ''}
                  onChange={(e) => setBannerForm((p) => ({ ...p, subtitle: e.target.value }))}
                  placeholder="From fresh groceries to essential services — GoldenLife is here."
                  className="w-full rounded-lg border border-border bg-background p-3 text-sm"
                />
              </div>

              <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">
                    Campaign Name
                  </label>
                  <input
                    value={bannerForm.campaignName ?? ''}
                    onChange={(e) =>
                      setBannerForm((p) => ({ ...p, campaignName: e.target.value }))
                    }
                    placeholder="Harvest Launch 2026"
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  />
                </div>
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">
                    Image Alt Text
                  </label>
                  <input
                    value={bannerForm.altText ?? ''}
                    onChange={(e) => setBannerForm((p) => ({ ...p, altText: e.target.value }))}
                    placeholder="Family with fresh organic groceries"
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  />
                </div>
              </div>

              <ImageUploadField
                label="Desktop Banner Image"
                value={bannerForm.imageUrl}
                onChange={(url) => setBannerForm((p) => ({ ...p, imageUrl: url }))}
                helperText="Recommended 1600×700px · JPEG, PNG, WebP (Max 10 MB)"
              />

              <ImageUploadField
                label="Mobile Banner Image (Optional)"
                value={bannerForm.mobileImageUrl}
                onChange={(url) => setBannerForm((p) => ({ ...p, mobileImageUrl: url }))}
                helperText="Optional portrait/compact image for small screens"
              />

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">
                    Primary CTA Label
                  </label>
                  <input
                    required
                    value={bannerForm.primaryCtaLabel}
                    onChange={(e) =>
                      setBannerForm((p) => ({ ...p, primaryCtaLabel: e.target.value }))
                    }
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  />
                </div>
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">
                    Primary CTA Route
                  </label>
                  <input
                    required
                    value={bannerForm.primaryCtaHref}
                    onChange={(e) =>
                      setBannerForm((p) => ({ ...p, primaryCtaHref: e.target.value }))
                    }
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">Status</label>
                  <select
                    value={bannerForm.status ?? 'PUBLISHED'}
                    onChange={(e) =>
                      setBannerForm((p) => ({
                        ...p,
                        status: e.target.value,
                        active: e.target.value === 'PUBLISHED' || e.target.value === 'SCHEDULED',
                      }))
                    }
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  >
                    <option value="PUBLISHED">PUBLISHED</option>
                    <option value="DRAFT">DRAFT</option>
                    <option value="SCHEDULED">SCHEDULED</option>
                  </select>
                </div>
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">
                    Display Priority
                  </label>
                  <input
                    type="number"
                    min={1}
                    value={bannerForm.displayOrder}
                    onChange={(e) =>
                      setBannerForm((p) => ({
                        ...p,
                        displayOrder: Number(e.target.value) || 1,
                      }))
                    }
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">
                    Start Date (Optional)
                  </label>
                  <input
                    type="datetime-local"
                    value={bannerForm.startDate ?? ''}
                    onChange={(e) => setBannerForm((p) => ({ ...p, startDate: e.target.value }))}
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  />
                </div>
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">
                    End Date (Optional)
                  </label>
                  <input
                    type="datetime-local"
                    value={bannerForm.endDate ?? ''}
                    onChange={(e) => setBannerForm((p) => ({ ...p, endDate: e.target.value }))}
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  />
                </div>
              </div>

              {/* Inline Banner Preview */}
              <div className="rounded-xl border border-border bg-surface p-3">
                <div className="mb-2 flex items-center justify-between">
                  <span className="text-xs font-semibold text-foreground">Live Banner Preview</span>
                  <div className="inline-flex rounded-lg border border-border bg-card p-0.5">
                    <button
                      type="button"
                      onClick={() => setBannerPreviewMode('desktop')}
                      className={`inline-flex items-center gap-1 rounded px-2 py-1 text-[11px] font-medium ${
                        bannerPreviewMode === 'desktop'
                          ? 'bg-primary text-primary-foreground'
                          : 'text-muted-foreground'
                      }`}
                    >
                      <Monitor className="h-3 w-3" /> Desktop
                    </button>
                    <button
                      type="button"
                      onClick={() => setBannerPreviewMode('mobile')}
                      className={`inline-flex items-center gap-1 rounded px-2 py-1 text-[11px] font-medium ${
                        bannerPreviewMode === 'mobile'
                          ? 'bg-primary text-primary-foreground'
                          : 'text-muted-foreground'
                      }`}
                    >
                      <Smartphone className="h-3 w-3" /> Mobile
                    </button>
                  </div>
                </div>
                <div
                  className={`relative overflow-hidden rounded-lg bg-forest-deep text-white ${
                    bannerPreviewMode === 'mobile' ? 'mx-auto h-48 max-w-[260px]' : 'h-36 w-full'
                  }`}
                >
                  <img
                    src={resolveMediaUrl(
                      bannerPreviewMode === 'mobile' && bannerForm.mobileImageUrl
                        ? bannerForm.mobileImageUrl
                        : bannerForm.imageUrl,
                    )}
                    alt={bannerForm.altText || bannerForm.title || 'Banner preview'}
                    className="h-full w-full object-cover opacity-75"
                  />
                  <div className="absolute inset-0 bg-gradient-to-r from-forest-deep/90 via-forest-deep/55 to-transparent p-4">
                    <p className="font-display text-sm font-bold leading-snug">
                      {bannerForm.title || 'Banner Headline Preview'}
                    </p>
                    <p className="mt-1 line-clamp-2 text-[11px] text-white/85">
                      {bannerForm.subtitle || 'Banner subtitle appears here'}
                    </p>
                    <span className="mt-2 inline-block rounded-full bg-gold-hover px-2.5 py-0.5 text-[10px] font-semibold text-forest-deep">
                      {bannerForm.primaryCtaLabel || 'Explore Now'}
                    </span>
                  </div>
                </div>
              </div>

              <div className="flex items-center gap-2 pt-1">
                <Button
                  type="submit"
                  className="flex-1"
                  disabled={createBanner.isPending || updateBanner.isPending}
                >
                  {editingBannerId ? 'Save Changes' : 'Create Banner'}
                </Button>
                {editingBannerId && (
                  <Button
                    type="button"
                    variant="outline"
                    onClick={() => {
                      setEditingBannerId(null)
                      setBannerForm(emptyBannerForm())
                    }}
                  >
                    Cancel
                  </Button>
                )}
              </div>
            </form>
          </div>

          {/* Existing Banners List */}
          <div className="space-y-4 xl:col-span-7">
            <div className="flex items-center justify-between">
              <h2 className="font-display text-lg font-semibold text-foreground">
                Active & Draft Banners ({bannersQuery.data?.length ?? 0})
              </h2>
            </div>

            {bannersQuery.isLoading ? (
              <div className="rounded-2xl border border-border bg-card p-8 text-center text-sm text-muted-foreground">
                Loading banners…
              </div>
            ) : (bannersQuery.data?.length ?? 0) === 0 ? (
              <div className="rounded-2xl border border-border bg-card p-8 text-center text-sm text-muted-foreground">
                No promotional banners yet. Create one on the left.
              </div>
            ) : (
              <div className="space-y-3">
                {(bannersQuery.data ?? []).map((b) => (
                  <div
                    key={b.id}
                    className="overflow-hidden rounded-2xl border border-border bg-card p-4 shadow-sm"
                  >
                    <div className="flex flex-col gap-4 sm:flex-row">
                      <div className="h-28 w-full shrink-0 overflow-hidden rounded-xl bg-surface sm:w-44">
                        <img
                          src={resolveMediaUrl(b.imageUrl)}
                          alt={b.altText || b.title}
                          className="h-full w-full object-cover"
                        />
                      </div>

                      <div className="min-w-0 flex-1 space-y-1.5">
                        <div className="flex flex-wrap items-center gap-2">
                          <span
                            className={`rounded-full px-2.5 py-0.5 text-[11px] font-semibold ${
                              b.active && b.status !== 'DRAFT'
                                ? 'bg-primary/10 text-primary'
                                : 'bg-amber-500/15 text-amber-800'
                            }`}
                          >
                            {b.status ?? (b.active ? 'PUBLISHED' : 'DRAFT')}
                          </span>
                          <span className="rounded-full border border-border bg-surface px-2 py-0.5 text-[11px] font-medium text-foreground">
                            Priority #{b.displayOrder}
                          </span>
                          <span className="rounded-full border border-border bg-surface px-2 py-0.5 text-[11px] text-muted-foreground">
                            v{b.versionNumber ?? 1}
                          </span>
                          {b.campaignName && (
                            <span className="rounded-full bg-gold-hover/15 px-2 py-0.5 text-[11px] font-medium text-forest-deep">
                              {b.campaignName}
                            </span>
                          )}
                        </div>

                        <h3 className="font-display text-base font-bold text-foreground">
                          {b.title}
                        </h3>
                        {b.subtitle && (
                          <p className="line-clamp-2 text-xs text-muted-foreground">{b.subtitle}</p>
                        )}
                        <p className="text-[11px] text-muted-foreground">
                          CTA: <span className="font-medium">{b.primaryCtaLabel}</span> →{' '}
                          <span className="font-mono">{b.primaryCtaHref}</span>
                          {b.updatedBy && ` · Updated by ${b.updatedBy}`}
                        </p>
                      </div>
                    </div>

                    <div className="mt-4 flex flex-wrap items-center gap-2 border-t border-border pt-3">
                      <Button size="sm" variant="outline" onClick={() => startEditBanner(b)}>
                        <Pencil className="mr-1 h-3.5 w-3.5" />
                        Edit
                      </Button>

                      {b.active ? (
                        <Button
                          size="sm"
                          variant="outline"
                          disabled={unpublishBanner.isPending}
                          onClick={async () => {
                            try {
                              await unpublishBanner.mutateAsync(b.id)
                              notifySuccess(`Unpublished "${b.title}".`)
                            } catch (err) {
                              notifyError(extractErrorMessage(err, 'Failed to unpublish banner.'))
                            }
                          }}
                        >
                          <EyeOff className="mr-1 h-3.5 w-3.5" />
                          Unpublish
                        </Button>
                      ) : (
                        <Button
                          size="sm"
                          disabled={publishBanner.isPending}
                          onClick={async () => {
                            try {
                              await publishBanner.mutateAsync(b.id)
                              notifySuccess(`Published "${b.title}" to storefront.`)
                            } catch (err) {
                              notifyError(extractErrorMessage(err, 'Failed to publish banner.'))
                            }
                          }}
                        >
                          <Eye className="mr-1 h-3.5 w-3.5" />
                          Publish
                        </Button>
                      )}

                      <Button
                        size="sm"
                        variant="outline"
                        disabled={duplicateBanner.isPending}
                        onClick={async () => {
                          try {
                            await duplicateBanner.mutateAsync(b.id)
                            notifySuccess(`Duplicated "${b.title}" as a draft copy.`)
                          } catch (err) {
                            notifyError(extractErrorMessage(err, 'Failed to duplicate banner.'))
                          }
                        }}
                      >
                        <Copy className="mr-1 h-3.5 w-3.5" />
                        Duplicate
                      </Button>

                      <Button
                        size="sm"
                        variant="outline"
                        disabled={undoBanner.isPending}
                        onClick={async () => {
                          try {
                            await undoBanner.mutateAsync({
                              id: b.id,
                              expectedVersion: b.versionNumber,
                            })
                            notifySuccess(`Undid last change to "${b.title}".`)
                          } catch (err) {
                            notifyError(extractErrorMessage(err, 'Cannot undo banner change.'))
                          }
                        }}
                      >
                        <Undo2 className="mr-1 h-3.5 w-3.5" />
                        Undo
                      </Button>

                      <Button
                        size="sm"
                        variant="outline"
                        onClick={() => setVersionModalBanner(b)}
                      >
                        <History className="mr-1 h-3.5 w-3.5" />
                        History
                      </Button>

                      <Button
                        size="sm"
                        variant="outline"
                        className="ml-auto text-destructive hover:bg-destructive/10"
                        onClick={() =>
                          setConfirmModal({
                            title: 'Move Banner to Deleted Items?',
                            description: `"${b.title}" will be unpublished immediately and moved to the Deleted Items archive, where you can restore it later.`,
                            confirmLabel: 'Move to Deleted Items',
                            destructive: true,
                            onConfirm: async () => {
                              try {
                                await softDeleteBanner.mutateAsync(b.id)
                                notifySuccess(`Moved "${b.title}" to Deleted Items.`)
                              } catch (err) {
                                notifyError(extractErrorMessage(err, 'Failed to delete banner.'))
                              }
                            },
                          })
                        }
                      >
                        <Trash2 className="mr-1 h-3.5 w-3.5" />
                        Delete
                      </Button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* TAB 2: HOMEPAGE SECTIONS */}
      {activeTab === 'sections' && (
        <div className="grid grid-cols-1 gap-6 xl:grid-cols-12">
          <div className="space-y-4 rounded-2xl border border-border bg-card p-6 xl:col-span-5">
            <div className="flex items-center justify-between gap-2">
              <h2 className="font-display text-lg font-semibold text-foreground">
                {editingSectionId ? 'Edit Homepage Section' : 'Add Homepage Section'}
              </h2>
              {editingSectionId && (
                <Button
                  type="button"
                  size="sm"
                  variant="ghost"
                  onClick={() => {
                    setEditingSectionId(null)
                    setSectionForm(emptySectionForm())
                  }}
                >
                  Cancel Edit
                </Button>
              )}
            </div>

            <form onSubmit={handleSaveSection} className="space-y-4">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">
                    Section Key *
                  </label>
                  <input
                    required
                    value={sectionForm.key ?? ''}
                    onChange={(e) => setSectionForm((p) => ({ ...p, key: e.target.value }))}
                    placeholder="fresh-vegetables"
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  />
                </div>
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">
                    Section Type
                  </label>
                  <select
                    value={sectionForm.type}
                    onChange={(e) =>
                      setSectionForm((p) => ({
                        ...p,
                        type: e.target.value as HomepageSectionType,
                      }))
                    }
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  >
                    <option value="PRODUCT_GRID">PRODUCT_GRID</option>
                    <option value="FEATURED_CATEGORIES">FEATURED_CATEGORIES</option>
                    <option value="CATEGORY_GRID">CATEGORY_GRID</option>
                    <option value="FEATURED_PRODUCTS">FEATURED_PRODUCTS</option>
                    <option value="PROMOTIONAL_COLLECTION">PROMOTIONAL_COLLECTION</option>
                    <option value="BANNER">BANNER</option>
                    <option value="MEMBERSHIP_PROMO">MEMBERSHIP_PROMO</option>
                  </select>
                </div>
              </div>

              <div>
                <label className="mb-1 block text-xs font-medium text-foreground">Title *</label>
                <input
                  required
                  value={sectionForm.title}
                  onChange={(e) => setSectionForm((p) => ({ ...p, title: e.target.value }))}
                  placeholder="Farm-Fresh Vegetables & Organics"
                  className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                />
              </div>

              <div>
                <label className="mb-1 block text-xs font-medium text-foreground">Subtitle</label>
                <input
                  value={sectionForm.subtitle ?? ''}
                  onChange={(e) => setSectionForm((p) => ({ ...p, subtitle: e.target.value }))}
                  placeholder="Handpicked daily from trusted local growers"
                  className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                />
              </div>

              <div>
                <label className="mb-1 block text-xs font-medium text-foreground">
                  Description
                </label>
                <textarea
                  rows={2}
                  value={sectionForm.description ?? ''}
                  onChange={(e) => setSectionForm((p) => ({ ...p, description: e.target.value }))}
                  className="w-full rounded-lg border border-border bg-background p-3 text-sm"
                />
              </div>

              <ImageUploadField
                label="Section Background / Spotlight Image (Optional)"
                value={sectionForm.backgroundImageUrl}
                onChange={(url) => setSectionForm((p) => ({ ...p, backgroundImageUrl: url }))}
              />

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">
                    Domain Slug
                  </label>
                  <input
                    value={sectionForm.domainSlug ?? ''}
                    onChange={(e) => setSectionForm((p) => ({ ...p, domainSlug: e.target.value }))}
                    placeholder="groceries"
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  />
                </div>
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">
                    View All Route
                  </label>
                  <input
                    value={sectionForm.viewAllHref ?? ''}
                    onChange={(e) =>
                      setSectionForm((p) => ({ ...p, viewAllHref: e.target.value }))
                    }
                    placeholder="/shop"
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="mb-1 block text-xs font-medium text-foreground">
                    Display Order
                  </label>
                  <input
                    type="number"
                    min={1}
                    value={sectionForm.displayOrder}
                    onChange={(e) =>
                      setSectionForm((p) => ({
                        ...p,
                        displayOrder: Number(e.target.value) || 1,
                      }))
                    }
                    className="h-10 w-full rounded-lg border border-border bg-background px-3 text-sm"
                  />
                </div>
                <div className="flex items-end pb-2">
                  <label className="flex items-center gap-2 text-sm font-medium text-foreground">
                    <input
                      type="checkbox"
                      checked={sectionForm.active}
                      onChange={(e) => setSectionForm((p) => ({ ...p, active: e.target.checked }))}
                    />
                    Visible on Storefront
                  </label>
                </div>
              </div>

              <div className="flex items-center gap-2 pt-1">
                <Button
                  type="submit"
                  className="flex-1"
                  disabled={saveSection.isPending || updateSection.isPending}
                >
                  {editingSectionId ? 'Save Section Changes' : 'Add Section'}
                </Button>
                {editingSectionId && (
                  <Button
                    type="button"
                    variant="outline"
                    onClick={() => {
                      setEditingSectionId(null)
                      setSectionForm(emptySectionForm())
                    }}
                  >
                    Cancel
                  </Button>
                )}
              </div>
            </form>
          </div>

          <div className="space-y-3 xl:col-span-7">
            <div className="flex items-center justify-between">
              <div>
                <h2 className="font-display text-lg font-semibold text-foreground">
                  Homepage Sections ({sectionsQuery.data?.length ?? 0})
                </h2>
                <p className="text-xs text-muted-foreground">
                  Drag and drop sections (or use Up/Down) to reorder how they appear on the
                  homepage.
                </p>
              </div>
            </div>

            {(sectionsQuery.data ?? []).map((sec, idx) => (
              <div
                key={sec.id}
                draggable
                onDragStart={() => setDragSectionId(sec.id)}
                onDragOver={(e) => e.preventDefault()}
                onDrop={() => handleSectionDrop(sec.id)}
                className={`rounded-2xl border bg-card p-4 transition-all ${
                  dragSectionId === sec.id
                    ? 'border-primary opacity-60'
                    : 'border-border hover:border-primary/40'
                }`}
              >
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div className="flex items-start gap-3">
                    <div className="mt-1 cursor-grab text-muted-foreground">
                      <GripVertical className="h-5 w-5" />
                    </div>
                    <div>
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="rounded-full bg-surface px-2 py-0.5 text-[11px] font-semibold text-foreground">
                          #{sec.displayOrder}
                        </span>
                        <span className="rounded-full border border-border px-2 py-0.5 text-[11px] font-medium text-muted-foreground">
                          {sec.type}
                        </span>
                        <span
                          className={`rounded-full px-2 py-0.5 text-[11px] font-semibold ${
                            sec.active
                              ? 'bg-primary/10 text-primary'
                              : 'bg-amber-500/15 text-amber-800'
                          }`}
                        >
                          {sec.active ? 'Visible' : 'Hidden'}
                        </span>
                      </div>
                      <h3 className="mt-1 font-display text-base font-bold text-foreground">
                        {sec.title}
                      </h3>
                      <p className="text-xs text-muted-foreground">
                        Key: <span className="font-mono">{sec.key}</span>
                        {sec.subtitle ? ` · ${sec.subtitle}` : ''}
                      </p>
                    </div>
                  </div>

                  <div className="flex items-center gap-1">
                    <Button
                      size="sm"
                      variant="ghost"
                      disabled={idx === 0 || reorderSections.isPending}
                      onClick={() => moveSectionByStep(idx, -1)}
                      title="Move Up"
                    >
                      ↑
                    </Button>
                    <Button
                      size="sm"
                      variant="ghost"
                      disabled={
                        idx === (sectionsQuery.data?.length ?? 1) - 1 || reorderSections.isPending
                      }
                      onClick={() => moveSectionByStep(idx, 1)}
                      title="Move Down"
                    >
                      ↓
                    </Button>
                  </div>
                </div>

                <div className="mt-3 flex flex-wrap items-center gap-2 border-t border-border pt-3">
                  <Button size="sm" variant="outline" onClick={() => startEditSection(sec)}>
                    <Pencil className="mr-1 h-3.5 w-3.5" />
                    Edit
                  </Button>

                  <Button
                    size="sm"
                    variant="outline"
                    onClick={async () => {
                      try {
                        await updateSection.mutateAsync({
                          id: sec.id,
                          payload: {
                            key: sec.key,
                            title: sec.title,
                            subtitle: sec.subtitle,
                            description: sec.description,
                            backgroundImageUrl: sec.backgroundImageUrl,
                            type: sec.type,
                            domainSlug: sec.domainSlug,
                            viewAllHref: sec.viewAllHref,
                            displayOrder: sec.displayOrder,
                            active: !sec.active,
                            startDate: toInputDateTime(sec.startDate),
                            endDate: toInputDateTime(sec.endDate),
                          },
                        })
                        notifySuccess(
                          `Section "${sec.title}" is now ${!sec.active ? 'visible' : 'hidden'}.`,
                        )
                      } catch (err) {
                        notifyError(extractErrorMessage(err, 'Failed to toggle section.'))
                      }
                    }}
                  >
                    {sec.active ? (
                      <>
                        <EyeOff className="mr-1 h-3.5 w-3.5" /> Hide
                      </>
                    ) : (
                      <>
                        <Eye className="mr-1 h-3.5 w-3.5" /> Show
                      </>
                    )}
                  </Button>

                  <Button
                    size="sm"
                    variant="outline"
                    onClick={async () => {
                      try {
                        await duplicateSection.mutateAsync(sec.id)
                        notifySuccess(`Duplicated "${sec.title}" as a hidden copy.`)
                      } catch (err) {
                        notifyError(extractErrorMessage(err, 'Failed to duplicate section.'))
                      }
                    }}
                  >
                    <Copy className="mr-1 h-3.5 w-3.5" />
                    Duplicate
                  </Button>

                  <Button
                    size="sm"
                    variant="outline"
                    className="ml-auto text-destructive hover:bg-destructive/10"
                    onClick={() =>
                      setConfirmModal({
                        title: 'Delete Homepage Section?',
                        description: `"${sec.title}" will be hidden from the storefront and moved to Deleted Items.`,
                        confirmLabel: 'Move to Deleted Items',
                        destructive: true,
                        onConfirm: async () => {
                          try {
                            await softDeleteSection.mutateAsync(sec.id)
                            notifySuccess(`Moved "${sec.title}" to Deleted Items.`)
                          } catch (err) {
                            notifyError(extractErrorMessage(err, 'Failed to delete section.'))
                          }
                        },
                      })
                    }
                  >
                    <Trash2 className="mr-1 h-3.5 w-3.5" />
                    Delete
                  </Button>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* TAB 3: LIVE PREVIEW */}
      {activeTab === 'preview' && <LivePreviewPanel />}

      {/* TAB 4: PUBLISHING HISTORY */}
      {activeTab === 'history' && (
        <div className="space-y-4 rounded-2xl border border-border bg-card p-6">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <h2 className="font-display text-lg font-semibold text-foreground">
                Immutable Publishing History
              </h2>
              <p className="text-xs text-muted-foreground">
                Audit trail of all banner, section, and media CMS changes.
              </p>
            </div>

            <div className="flex flex-wrap items-center gap-2">
              <div className="relative">
                <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
                <input
                  value={historySearch}
                  onChange={(e) => setHistorySearch(e.target.value)}
                  placeholder="Search content or admin…"
                  className="h-9 rounded-lg border border-border bg-background pl-9 pr-3 text-xs"
                />
              </div>
              <select
                value={historyContentType}
                onChange={(e) => setHistoryContentType(e.target.value)}
                className="h-9 rounded-lg border border-border bg-background px-2.5 text-xs"
              >
                <option value="">All Types</option>
                <option value="BANNER">Banners</option>
                <option value="SECTION">Sections</option>
              </select>
              <select
                value={historyAction}
                onChange={(e) => setHistoryAction(e.target.value)}
                className="h-9 rounded-lg border border-border bg-background px-2.5 text-xs"
              >
                <option value="">All Actions</option>
                <option value="CREATED">CREATED</option>
                <option value="EDITED">EDITED</option>
                <option value="PUBLISHED">PUBLISHED</option>
                <option value="UNPUBLISHED">UNPUBLISHED</option>
                <option value="UNDO">UNDO</option>
                <option value="RESTORED">RESTORED</option>
                <option value="DELETED">DELETED</option>
                <option value="REORDERED">REORDERED</option>
              </select>
            </div>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-border bg-surface text-muted-foreground">
                <tr>
                  <th className="px-3 py-2.5 font-semibold">Timestamp</th>
                  <th className="px-3 py-2.5 font-semibold">Content</th>
                  <th className="px-3 py-2.5 font-semibold">Action</th>
                  <th className="px-3 py-2.5 font-semibold">Transition</th>
                  <th className="px-3 py-2.5 font-semibold">Admin</th>
                  <th className="px-3 py-2.5 font-semibold">Details</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-border">
                {(historyQuery.data ?? []).map((entry) => (
                  <tr key={entry.id} className="hover:bg-surface/60">
                    <td className="whitespace-nowrap px-3 py-2.5 text-muted-foreground">
                      {new Date(entry.performedAt).toLocaleString()}
                    </td>
                    <td className="px-3 py-2.5">
                      <span className="font-medium text-foreground">{entry.contentName}</span>
                      <span className="ml-1.5 rounded bg-surface px-1.5 py-0.5 text-[10px] text-muted-foreground">
                        {entry.contentType}
                      </span>
                    </td>
                    <td className="px-3 py-2.5">
                      <span className="rounded-full bg-primary/10 px-2 py-0.5 text-[10px] font-semibold text-primary">
                        {entry.action}
                      </span>
                    </td>
                    <td className="px-3 py-2.5 text-muted-foreground">
                      {entry.previousStatus || entry.newStatus
                        ? `${entry.previousStatus ?? '—'} → ${entry.newStatus ?? '—'}`
                        : '—'}
                    </td>
                    <td className="px-3 py-2.5 font-medium text-foreground">{entry.performedBy}</td>
                    <td className="px-3 py-2.5 text-muted-foreground">{entry.details ?? '—'}</td>
                  </tr>
                ))}
                {!historyQuery.isLoading && (historyQuery.data?.length ?? 0) === 0 && (
                  <tr>
                    <td colSpan={6} className="py-8 text-center text-muted-foreground">
                      No publishing history records match the current filters.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* TAB 5: DELETED ITEMS ARCHIVE */}
      {activeTab === 'trash' && (
        <div className="space-y-6">
          <div className="rounded-2xl border border-border bg-card p-6">
            <h2 className="font-display text-lg font-semibold text-foreground">
              Deleted Promotional Banners ({deletedBannersQuery.data?.length ?? 0})
            </h2>
            <div className="mt-4 space-y-3">
              {(deletedBannersQuery.data ?? []).length === 0 ? (
                <p className="text-sm text-muted-foreground">No deleted banners in archive.</p>
              ) : (
                (deletedBannersQuery.data ?? []).map((b) => (
                  <div
                    key={b.id}
                    className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-border bg-surface p-4"
                  >
                    <div>
                      <p className="font-semibold text-foreground">{b.title}</p>
                      <p className="text-xs text-muted-foreground">
                        Version v{b.versionNumber ?? 1} · {b.campaignName ?? 'No campaign'}
                      </p>
                    </div>
                    <div className="flex items-center gap-2">
                      <Button
                        size="sm"
                        variant="outline"
                        onClick={async () => {
                          try {
                            await restoreDeletedBanner.mutateAsync(b.id)
                            notifySuccess(`Restored banner "${b.title}" as DRAFT.`)
                          } catch (err) {
                            notifyError(extractErrorMessage(err, 'Failed to restore banner.'))
                          }
                        }}
                      >
                        <ArchiveRestore className="mr-1.5 h-3.5 w-3.5" />
                        Restore
                      </Button>
                      <Button
                        size="sm"
                        variant="outline"
                        className="text-destructive hover:bg-destructive/10"
                        onClick={() =>
                          setConfirmModal({
                            title: 'Permanently Delete Banner?',
                            description: `This will permanently delete "${b.title}" and its version history. This action cannot be undone.`,
                            confirmLabel: 'Delete Permanently',
                            destructive: true,
                            onConfirm: async () => {
                              try {
                                await permanentDeleteBanner.mutateAsync(b.id)
                                notifySuccess(`Permanently deleted "${b.title}".`)
                              } catch (err) {
                                notifyError(
                                  extractErrorMessage(err, 'Failed to permanently delete banner.'),
                                )
                              }
                            },
                          })
                        }
                      >
                        <Trash2 className="mr-1.5 h-3.5 w-3.5" />
                        Delete Permanently
                      </Button>
                    </div>
                  </div>
                ))
              )}
            </div>
          </div>

          <div className="rounded-2xl border border-border bg-card p-6">
            <h2 className="font-display text-lg font-semibold text-foreground">
              Deleted Homepage Sections ({deletedSectionsQuery.data?.length ?? 0})
            </h2>
            <div className="mt-4 space-y-3">
              {(deletedSectionsQuery.data ?? []).length === 0 ? (
                <p className="text-sm text-muted-foreground">No deleted sections in archive.</p>
              ) : (
                (deletedSectionsQuery.data ?? []).map((sec) => (
                  <div
                    key={sec.id}
                    className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-border bg-surface p-4"
                  >
                    <div>
                      <p className="font-semibold text-foreground">{sec.title}</p>
                      <p className="text-xs text-muted-foreground">
                        {sec.type} · Key: {sec.key}
                      </p>
                    </div>
                    <div className="flex items-center gap-2">
                      <Button
                        size="sm"
                        variant="outline"
                        onClick={async () => {
                          try {
                            await restoreSection.mutateAsync(sec.id)
                            notifySuccess(`Restored section "${sec.title}".`)
                          } catch (err) {
                            notifyError(extractErrorMessage(err, 'Failed to restore section.'))
                          }
                        }}
                      >
                        <RotateCcw className="mr-1.5 h-3.5 w-3.5" />
                        Restore
                      </Button>
                      <Button
                        size="sm"
                        variant="outline"
                        className="text-destructive hover:bg-destructive/10"
                        onClick={() =>
                          setConfirmModal({
                            title: 'Permanently Delete Section?',
                            description: `This will permanently delete "${sec.title}". This action cannot be undone.`,
                            confirmLabel: 'Delete Permanently',
                            destructive: true,
                            onConfirm: async () => {
                              try {
                                await permanentDeleteSection.mutateAsync(sec.id)
                                notifySuccess(`Permanently deleted "${sec.title}".`)
                              } catch (err) {
                                notifyError(
                                  extractErrorMessage(err, 'Failed to permanently delete section.'),
                                )
                              }
                            },
                          })
                        }
                      >
                        <Trash2 className="mr-1.5 h-3.5 w-3.5" />
                        Delete Permanently
                      </Button>
                    </div>
                  </div>
                ))
              )}
            </div>
          </div>
        </div>
      )}

      {/* TAB 6: IMAGE LIBRARY */}
      {activeTab === 'media' && (
        <div className="space-y-6">
          <div className="rounded-2xl border border-border bg-card p-6">
            <h2 className="mb-3 font-display text-lg font-semibold text-foreground">
              Upload New Media Asset
            </h2>
            <ImageUploadField
              label="Upload Image to Library"
              value={newMediaUrl}
              onChange={(url) => {
                setNewMediaUrl(url)
                if (url) {
                  notifySuccess('Image uploaded and added to Media Library.')
                  mediaQuery.refetch()
                }
              }}
            />
          </div>

          <div className="rounded-2xl border border-border bg-card p-6">
            <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
              <h2 className="font-display text-lg font-semibold text-foreground">
                Stored Images ({mediaQuery.data?.length ?? 0})
              </h2>
              <div className="flex flex-wrap items-center gap-2">
                <div className="relative">
                  <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
                  <input
                    value={mediaSearch}
                    onChange={(e) => setMediaSearch(e.target.value)}
                    placeholder="Search filename…"
                    className="h-9 rounded-lg border border-border bg-background pl-9 pr-3 text-xs"
                  />
                </div>
                <input
                  type="date"
                  value={mediaFromDate}
                  onChange={(e) => setMediaFromDate(e.target.value)}
                  className="h-9 rounded-lg border border-border bg-background px-2.5 text-xs"
                />
              </div>
            </div>

            {(mediaQuery.data?.length ?? 0) === 0 ? (
              <p className="py-8 text-center text-sm text-muted-foreground">
                No media assets found. Upload an image above to build your library.
              </p>
            ) : (
              <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
                {(mediaQuery.data ?? []).map((asset) => (
                  <div
                    key={asset.id}
                    className="overflow-hidden rounded-xl border border-border bg-surface"
                  >
                    <div className="aspect-video w-full overflow-hidden bg-background">
                      <img
                        src={resolveMediaUrl(asset.fileUrl)}
                        alt={asset.originalFileName}
                        className="h-full w-full object-cover"
                      />
                    </div>
                    <div className="space-y-2 p-3">
                      <div className="flex items-start justify-between gap-2">
                        <p className="truncate text-xs font-semibold text-foreground">
                          {asset.originalFileName}
                        </p>
                        {asset.inUse && (
                          <span className="shrink-0 rounded-full bg-primary/10 px-2 py-0.5 text-[10px] font-semibold text-primary">
                            In Use
                          </span>
                        )}
                      </div>
                      <p className="text-[11px] text-muted-foreground">
                        {asset.width && asset.height ? `${asset.width}×${asset.height}px · ` : ''}
                        {(asset.fileSizeBytes / 1024).toFixed(1)} KB · {asset.uploadedBy}
                      </p>
                      <div className="flex items-center gap-2 pt-1">
                        <Button
                          size="sm"
                          variant="outline"
                          className="flex-1"
                          onClick={() => {
                            navigator.clipboard?.writeText(asset.fileUrl)
                            notifySuccess(`Copied URL: ${asset.fileUrl}`)
                          }}
                        >
                          <Copy className="mr-1 h-3 w-3" />
                          Copy URL
                        </Button>
                        <Button
                          size="sm"
                          variant="outline"
                          disabled={asset.inUse || deleteMedia.isPending}
                          title={
                            asset.inUse
                              ? 'Cannot delete an image referenced by active banners or sections'
                              : 'Delete image'
                          }
                          onClick={() =>
                            setConfirmModal({
                              title: 'Delete Media Asset?',
                              description: `Delete "${asset.originalFileName}" from storage?`,
                              confirmLabel: 'Delete Image',
                              destructive: true,
                              onConfirm: async () => {
                                try {
                                  await deleteMedia.mutateAsync(asset.id)
                                  notifySuccess(`Deleted "${asset.originalFileName}".`)
                                } catch (err) {
                                  notifyError(extractErrorMessage(err, 'Failed to delete image.'))
                                }
                              },
                            })
                          }
                        >
                          <Trash2 className="h-3.5 w-3.5 text-destructive" />
                        </Button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}
        </>
      )}

      {/* Version History Modal */}
      <BannerVersionModal
        bannerId={versionModalBanner?.id ?? null}
        bannerTitle={versionModalBanner?.title}
        currentVersion={versionModalBanner?.versionNumber}
        onClose={() => setVersionModalBanner(null)}
        onRestored={(msg) => notifySuccess(msg)}
        onError={(msg) => notifyError(msg)}
      />

      {/* Confirmation Modal */}
      {confirmModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
          <div className="w-full max-w-md rounded-2xl border border-border bg-card p-6 shadow-xl">
            <h3 className="font-display text-lg font-bold text-foreground">
              {confirmModal.title}
            </h3>
            <p className="mt-2 text-sm text-muted-foreground">{confirmModal.description}</p>
            <div className="mt-6 flex justify-end gap-2">
              <Button
                type="button"
                variant="outline"
                disabled={confirmBusy}
                onClick={() => setConfirmModal(null)}
              >
                Cancel
              </Button>
              <Button
                type="button"
                variant={confirmModal.destructive ? 'destructive' : 'default'}
                disabled={confirmBusy}
                onClick={runConfirmed}
              >
                {confirmBusy ? 'Processing…' : confirmModal.confirmLabel}
              </Button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
