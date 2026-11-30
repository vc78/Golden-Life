import { ExternalLink, X } from 'lucide-react'
import { Button } from '@/components/ui/button'

interface DocumentPreviewModalProps {
  title: string
  signedUrl: string
  fileType: string
  onClose: () => void
}

export function DocumentPreviewModal({
  title,
  signedUrl,
  fileType,
  onClose,
}: DocumentPreviewModalProps) {
  const isPdf = fileType.toLowerCase().includes('pdf')

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4"
      role="dialog"
      aria-modal="true"
      aria-label={`Document preview: ${title}`}
    >
      <div className="fixed inset-0 bg-foreground/45 backdrop-blur-xs" onClick={onClose} />
      <div className="relative z-10 flex h-[85vh] w-full max-w-4xl flex-col overflow-hidden rounded-2xl border border-border bg-card shadow-xl">
        <div className="flex items-center justify-between border-b border-border px-5 py-3.5">
          <div>
            <h2 className="font-display text-base font-bold text-foreground">{title}</h2>
            <p className="text-xs text-muted-foreground">
              Protected preview ({fileType.toUpperCase()})
            </p>
          </div>
          <div className="flex items-center gap-2">
            <a href={signedUrl} target="_blank" rel="noopener noreferrer">
              <Button variant="outline" size="sm" className="gap-1.5">
                <ExternalLink className="h-3.5 w-3.5" />
                <span>Open</span>
              </Button>
            </a>
            <Button variant="ghost" size="icon" onClick={onClose} aria-label="Close preview">
              <X className="h-4 w-4" />
            </Button>
          </div>
        </div>

        <div className="flex-1 bg-surface p-4">
          {isPdf ? (
            <iframe
              src={signedUrl}
              title={title}
              className="h-full w-full rounded-lg border border-border bg-card"
            />
          ) : (
            <div className="flex h-full flex-col items-center justify-center text-center">
              <p className="text-sm text-muted-foreground">
                Inline preview is available for PDF files. Use Open to view this document.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
