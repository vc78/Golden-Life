import { useState } from 'react'
import { Monitor, RefreshCw, Smartphone, Tablet } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { HeroBannerCarousel } from '@/features/marketplace/components/HeroBannerCarousel'
import { DynamicSectionRenderer } from '@/features/marketplace/components/DynamicSectionRenderer'
import { useHomepagePreview } from '@/hooks/useAdminCatalogue'

type ViewportMode = 'desktop' | 'tablet' | 'mobile'

export function LivePreviewPanel() {
  const [viewport, setViewport] = useState<ViewportMode>('desktop')
  const previewQuery = useHomepagePreview(true)

  const frameWidthClass =
    viewport === 'desktop'
      ? 'w-full'
      : viewport === 'tablet'
        ? 'mx-auto max-w-[768px]'
        : 'mx-auto max-w-[390px]'

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-border bg-card px-4 py-3">
        <div>
          <h2 className="font-display text-base font-semibold text-foreground">
            Live Storefront Preview
          </h2>
          <p className="text-xs text-muted-foreground">
            Previews all non-deleted banners & active sections (including drafts and scheduled
            campaigns) before publishing to the live homepage.
          </p>
        </div>

        <div className="flex items-center gap-2">
          <div className="inline-flex rounded-lg border border-border bg-surface p-0.5">
            <button
              type="button"
              onClick={() => setViewport('desktop')}
              className={`inline-flex items-center gap-1.5 rounded-md px-2.5 py-1.5 text-xs font-medium ${
                viewport === 'desktop'
                  ? 'bg-primary text-primary-foreground'
                  : 'text-muted-foreground hover:text-foreground'
              }`}
            >
              <Monitor className="h-3.5 w-3.5" />
              Desktop
            </button>
            <button
              type="button"
              onClick={() => setViewport('tablet')}
              className={`inline-flex items-center gap-1.5 rounded-md px-2.5 py-1.5 text-xs font-medium ${
                viewport === 'tablet'
                  ? 'bg-primary text-primary-foreground'
                  : 'text-muted-foreground hover:text-foreground'
              }`}
            >
              <Tablet className="h-3.5 w-3.5" />
              Tablet
            </button>
            <button
              type="button"
              onClick={() => setViewport('mobile')}
              className={`inline-flex items-center gap-1.5 rounded-md px-2.5 py-1.5 text-xs font-medium ${
                viewport === 'mobile'
                  ? 'bg-primary text-primary-foreground'
                  : 'text-muted-foreground hover:text-foreground'
              }`}
            >
              <Smartphone className="h-3.5 w-3.5" />
              Mobile
            </button>
          </div>

          <Button
            size="sm"
            variant="outline"
            onClick={() => previewQuery.refetch()}
            disabled={previewQuery.isFetching}
          >
            <RefreshCw className="mr-1.5 h-3.5 w-3.5" />
            Refresh
          </Button>
        </div>
      </div>

      <div className="overflow-x-auto rounded-2xl border border-border bg-surface p-4">
        {previewQuery.isLoading ? (
          <div className="py-16 text-center text-sm text-muted-foreground">
            Loading storefront preview…
          </div>
        ) : (
          <div
            className={`${frameWidthClass} overflow-hidden rounded-xl border border-border bg-background shadow-md transition-all`}
          >
            <HeroBannerCarousel banners={previewQuery.data?.banners} />
            {(previewQuery.data?.sections ?? []).map((sec) => (
              <DynamicSectionRenderer key={sec.id} section={sec} />
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
