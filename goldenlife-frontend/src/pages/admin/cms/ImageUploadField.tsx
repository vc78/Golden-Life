import { useRef, useState } from 'react'
import { Image as ImageIcon, Loader2, RefreshCw, Trash2, Upload } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { resolveMediaUrl } from '@/features/marketplace/components/HeroBannerCarousel'
import { useAdminMedia, useUploadMedia } from '@/hooks/useAdminCatalogue'
import type { MediaAsset } from '@/types/catalogue'

const MAX_BYTES = 10 * 1024 * 1024
const ACCEPTED_TYPES = ['image/jpeg', 'image/png', 'image/webp', 'image/gif']

interface ImageUploadFieldProps {
  label: string
  value?: string
  onChange: (url: string) => void
  helperText?: string
}

function formatBytes(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`
}

export function ImageUploadField({
  label,
  value,
  onChange,
  helperText,
}: ImageUploadFieldProps) {
  const inputRef = useRef<HTMLInputElement | null>(null)
  const uploadMedia = useUploadMedia()
  const mediaQuery = useAdminMedia({}, false)
  const [dragging, setDragging] = useState(false)
  const [progress, setProgress] = useState<number | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [meta, setMeta] = useState<{ width?: number; height?: number; size?: number } | null>(
    null,
  )
  const [showLibrary, setShowLibrary] = useState(false)

  const handleFile = async (file: File) => {
    setError(null)
    if (!ACCEPTED_TYPES.includes(file.type)) {
      setError('Unsupported format. Please upload JPEG, PNG, WebP, or GIF.')
      return
    }
    if (file.size > MAX_BYTES) {
      setError('File exceeds 10 MB limit.')
      return
    }

    try {
      setProgress(10)
      const asset = await uploadMedia.mutateAsync({
        file,
        onProgress: (pct) => setProgress(pct),
      })
      onChange(asset.fileUrl)
      setMeta({
        width: asset.width,
        height: asset.height,
        size: asset.fileSizeBytes,
      })
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ??
        'Upload failed. Please check the file and try again.'
      setError(msg)
    } finally {
      setProgress(null)
    }
  }

  const openLibrary = () => {
    setShowLibrary(true)
    mediaQuery.refetch()
  }

  return (
    <div className="space-y-2">
      <div className="flex items-center justify-between gap-2">
        <label className="block text-xs font-medium text-foreground">{label}</label>
        <button
          type="button"
          onClick={openLibrary}
          className="text-xs font-medium text-primary hover:underline"
        >
          Choose from Library
        </button>
      </div>

      <input
        ref={inputRef}
        type="file"
        accept="image/jpeg,image/png,image/webp,image/gif"
        className="hidden"
        onChange={(e) => {
          const file = e.target.files?.[0]
          if (file) handleFile(file)
          e.target.value = ''
        }}
      />

      {value ? (
        <div className="overflow-hidden rounded-xl border border-border bg-surface">
          <div className="relative h-40 w-full bg-background">
            <img
              src={resolveMediaUrl(value)}
              alt={label}
              className="h-full w-full object-cover"
              onLoad={(e) => {
                const img = e.currentTarget
                if (!meta?.width && img.naturalWidth) {
                  setMeta((prev) => ({
                    ...prev,
                    width: img.naturalWidth,
                    height: img.naturalHeight,
                  }))
                }
              }}
            />
          </div>
          <div className="flex flex-wrap items-center justify-between gap-2 border-t border-border px-3 py-2 text-xs">
            <div className="min-w-0 flex-1 truncate text-muted-foreground">
              <span className="font-mono text-[11px]">{value}</span>
              {meta?.width && meta?.height && (
                <span className="ml-2 text-foreground">
                  ({meta.width}×{meta.height}px
                  {meta.size ? ` · ${formatBytes(meta.size)}` : ''})
                </span>
              )}
            </div>
            <div className="flex items-center gap-1.5">
              <Button
                type="button"
                size="sm"
                variant="outline"
                onClick={() => inputRef.current?.click()}
                disabled={uploadMedia.isPending}
              >
                <RefreshCw className="mr-1 h-3.5 w-3.5" />
                Replace
              </Button>
              <Button
                type="button"
                size="sm"
                variant="outline"
                onClick={() => {
                  onChange('')
                  setMeta(null)
                }}
              >
                <Trash2 className="mr-1 h-3.5 w-3.5 text-destructive" />
                Remove
              </Button>
            </div>
          </div>
        </div>
      ) : (
        <div
          onDragOver={(e) => {
            e.preventDefault()
            setDragging(true)
          }}
          onDragLeave={() => setDragging(false)}
          onDrop={(e) => {
            e.preventDefault()
            setDragging(false)
            const file = e.dataTransfer.files?.[0]
            if (file) handleFile(file)
          }}
          onClick={() => inputRef.current?.click()}
          className={`flex cursor-pointer flex-col items-center justify-center rounded-xl border-2 border-dashed px-4 py-6 text-center transition-colors ${
            dragging
              ? 'border-primary bg-primary/5'
              : 'border-border bg-surface/60 hover:border-primary/50 hover:bg-surface'
          }`}
        >
          {uploadMedia.isPending ? (
            <>
              <Loader2 className="h-6 w-6 animate-spin text-primary" />
              <p className="mt-2 text-xs font-medium text-foreground">
                Uploading… {progress !== null ? `${progress}%` : ''}
              </p>
            </>
          ) : (
            <>
              <Upload className="h-6 w-6 text-primary" />
              <p className="mt-2 text-xs font-medium text-foreground">
                Drag & drop an image here, or click to browse
              </p>
              <p className="mt-1 text-[11px] text-muted-foreground">
                {helperText ?? 'JPEG, PNG, WebP, GIF · Max 10 MB'}
              </p>
            </>
          )}
        </div>
      )}

      {progress !== null && (
        <div className="h-1.5 w-full overflow-hidden rounded-full bg-surface">
          <div
            className="h-full bg-primary transition-all duration-200"
            style={{ width: `${progress}%` }}
          />
        </div>
      )}

      {error && <p className="text-xs font-medium text-destructive">{error}</p>}

      {showLibrary && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
          <div className="max-h-[80vh] w-full max-w-2xl overflow-hidden rounded-2xl border border-border bg-card shadow-xl">
            <div className="flex items-center justify-between border-b border-border px-5 py-3">
              <div className="flex items-center gap-2">
                <ImageIcon className="h-4 w-4 text-primary" />
                <h3 className="font-display text-base font-semibold">
                  Select from Media Library
                </h3>
              </div>
              <Button size="sm" variant="ghost" onClick={() => setShowLibrary(false)}>
                Close
              </Button>
            </div>
            <div className="max-h-[60vh] overflow-y-auto p-5">
              {mediaQuery.isLoading ? (
                <p className="text-sm text-muted-foreground">Loading media library…</p>
              ) : (mediaQuery.data?.length ?? 0) === 0 ? (
                <p className="text-sm text-muted-foreground">
                  No uploaded images in the library yet. Upload an image above to add it here.
                </p>
              ) : (
                <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
                  {(mediaQuery.data ?? []).map((asset: MediaAsset) => (
                    <button
                      key={asset.id}
                      type="button"
                      onClick={() => {
                        onChange(asset.fileUrl)
                        setMeta({
                          width: asset.width,
                          height: asset.height,
                          size: asset.fileSizeBytes,
                        })
                        setShowLibrary(false)
                      }}
                      className="group overflow-hidden rounded-xl border border-border bg-surface text-left transition-all hover:border-primary hover:shadow-sm"
                    >
                      <div className="aspect-video w-full overflow-hidden bg-background">
                        <img
                          src={resolveMediaUrl(asset.fileUrl)}
                          alt={asset.originalFileName}
                          className="h-full w-full object-cover transition-transform group-hover:scale-105"
                        />
                      </div>
                      <div className="p-2">
                        <p className="truncate text-xs font-medium text-foreground">
                          {asset.originalFileName}
                        </p>
                        <p className="text-[10px] text-muted-foreground">
                          {asset.width && asset.height
                            ? `${asset.width}×${asset.height} · `
                            : ''}
                          {formatBytes(asset.fileSizeBytes)}
                        </p>
                      </div>
                    </button>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
