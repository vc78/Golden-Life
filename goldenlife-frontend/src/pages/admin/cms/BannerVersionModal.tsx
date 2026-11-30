import { History, RotateCcw, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useBannerVersions, useRestoreBannerVersion } from '@/hooks/useAdminCatalogue'
import type { BannerVersion } from '@/types/catalogue'

interface BannerVersionModalProps {
  bannerId: string | null
  bannerTitle?: string
  currentVersion?: number
  onClose: () => void
  onRestored?: (msg: string) => void
  onError?: (msg: string) => void
}

export function BannerVersionModal({
  bannerId,
  bannerTitle,
  currentVersion,
  onClose,
  onRestored,
  onError,
}: BannerVersionModalProps) {
  const versionsQuery = useBannerVersions(bannerId)
  const restoreVersion = useRestoreBannerVersion()

  if (!bannerId) return null

  const handleRestore = async (v: BannerVersion) => {
    try {
      await restoreVersion.mutateAsync({
        id: bannerId,
        versionId: v.versionId,
        expectedVersion: currentVersion,
      })
      onRestored?.(`Restored "${bannerTitle ?? 'Banner'}" to version v${v.versionNumber}.`)
      onClose()
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ??
        'Failed to restore banner version.'
      onError?.(msg)
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
      <div className="max-h-[82vh] w-full max-w-2xl overflow-hidden rounded-2xl border border-border bg-card shadow-xl">
        <div className="flex items-center justify-between border-b border-border px-5 py-4">
          <div className="flex items-center gap-2">
            <History className="h-4 w-4 text-primary" />
            <div>
              <h3 className="font-display text-base font-semibold text-foreground">
                Version History — {bannerTitle}
              </h3>
              <p className="text-xs text-muted-foreground">
                Current version: v{currentVersion ?? 1}
              </p>
            </div>
          </div>
          <Button size="sm" variant="ghost" onClick={onClose}>
            <X className="h-4 w-4" />
          </Button>
        </div>

        <div className="max-h-[64vh] space-y-3 overflow-y-auto p-5">
          {versionsQuery.isLoading ? (
            <p className="text-sm text-muted-foreground">Loading version snapshots…</p>
          ) : (versionsQuery.data?.length ?? 0) === 0 ? (
            <p className="text-sm text-muted-foreground">
              No previous versions recorded for this banner yet.
            </p>
          ) : (
            (versionsQuery.data ?? []).map((v) => (
              <div
                key={v.versionId}
                className="flex flex-col justify-between gap-3 rounded-xl border border-border bg-surface p-4 sm:flex-row sm:items-center"
              >
                <div className="min-w-0 flex-1 space-y-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="rounded-full bg-primary/10 px-2.5 py-0.5 text-xs font-semibold text-primary">
                      v{v.versionNumber}
                    </span>
                    <span className="rounded-full border border-border bg-card px-2 py-0.5 text-[11px] font-medium text-foreground">
                      {v.actionType}
                    </span>
                    <span className="rounded-full bg-card px-2 py-0.5 text-[11px] text-muted-foreground">
                      {v.status} · Priority #{v.displayOrder}
                    </span>
                  </div>
                  <p className="truncate font-medium text-foreground">{v.title}</p>
                  {v.subtitle && (
                    <p className="truncate text-xs text-muted-foreground">{v.subtitle}</p>
                  )}
                  <p className="text-[11px] text-muted-foreground">
                    Modified by <span className="font-medium text-foreground">{v.modifiedBy}</span>{' '}
                    on {new Date(v.modifiedAt).toLocaleString()}
                  </p>
                </div>

                <Button
                  size="sm"
                  variant="outline"
                  disabled={restoreVersion.isPending}
                  onClick={() => handleRestore(v)}
                >
                  <RotateCcw className="mr-1.5 h-3.5 w-3.5" />
                  Restore v{v.versionNumber}
                </Button>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  )
}
