import { useState } from 'react'
import { Download, Eye, FileText, Lock } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useRequestDocumentAccess } from '@/hooks/useMembership'
import { DocumentPreviewModal } from '@/features/membership/components/DocumentPreviewModal'
import { EmptyState } from '@/components/common/StateFeedback'
import type { BenefitDocument } from '@/types/membership'

interface BenefitDocumentListProps {
  documents: BenefitDocument[]
  hasAccess: boolean
}

export function BenefitDocumentList({ documents, hasAccess }: BenefitDocumentListProps) {
  const requestAccess = useRequestDocumentAccess()
  const [previewDoc, setPreviewDoc] = useState<{
    title: string
    signedUrl: string
    fileType: string
  } | null>(null)
  const [accessError, setAccessError] = useState<string | null>(null)

  async function handleAction(doc: BenefitDocument, mode: 'preview' | 'download') {
    setAccessError(null)
    try {
      const res = await requestAccess.mutateAsync(doc.id)
      if (mode === 'preview') {
        setPreviewDoc({
          title: doc.title,
          signedUrl: res.signedUrl,
          fileType: res.fileType || doc.fileType,
        })
      } else {
        window.open(res.signedUrl, '_blank', 'noopener,noreferrer')
      }
    } catch {
      setAccessError(
        'Unable to obtain authorized document access. Verify active membership and backend connectivity.',
      )
    }
  }

  if (documents.length === 0) {
    return (
      <EmptyState
        title="No Documents Available"
        description="Official benefit documents and guides will appear here once published by Golden Life."
      />
    )
  }

  return (
    <div className="space-y-3">
      {accessError && (
        <p className="rounded-lg border border-destructive/30 bg-destructive/10 px-4 py-2.5 text-xs font-medium text-destructive">
          {accessError}
        </p>
      )}

      {documents.map((doc) => (
        <div
          key={doc.id}
          className="flex flex-col justify-between gap-4 rounded-xl border border-border bg-card p-4 sm:flex-row sm:items-center"
        >
          <div className="flex items-start gap-3">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-accent text-primary">
              <FileText className="h-5 w-5" />
            </div>
            <div>
              <div className="flex flex-wrap items-center gap-2">
                <h3 className="font-display text-sm font-bold text-foreground">
                  {doc.title}
                </h3>
                <span className="rounded bg-surface px-2 py-0.5 text-[10px] font-semibold uppercase text-muted-foreground">
                  {doc.fileType} · v{doc.version}
                </span>
              </div>
              {doc.description && (
                <p className="mt-1 text-xs text-muted-foreground">{doc.description}</p>
              )}
              <p className="mt-1 text-[11px] text-muted-foreground">
                Category: {doc.category} · Updated:{' '}
                {new Date(doc.uploadDate).toLocaleDateString()} · Access: {doc.accessRequired}
              </p>
            </div>
          </div>

          <div className="flex shrink-0 flex-wrap items-center gap-2">
            {!hasAccess ? (
              <span className="inline-flex items-center gap-1.5 rounded-md border border-gold-border bg-gold-soft px-3 py-1.5 text-xs font-semibold text-gold-foreground">
                <Lock className="h-3.5 w-3.5" />
                <span>Active Membership Required</span>
              </span>
            ) : (
              <>
                {doc.previewAvailable && (
                  <Button
                    variant="outline"
                    size="sm"
                    className="gap-1.5"
                    disabled={requestAccess.isPending}
                    onClick={() => handleAction(doc, 'preview')}
                  >
                    <Eye className="h-3.5 w-3.5" />
                    <span>Preview</span>
                  </Button>
                )}
                {doc.downloadAvailable && (
                  <Button
                    size="sm"
                    className="gap-1.5"
                    disabled={requestAccess.isPending}
                    onClick={() => handleAction(doc, 'download')}
                  >
                    <Download className="h-3.5 w-3.5" />
                    <span>Download</span>
                  </Button>
                )}
              </>
            )}
          </div>
        </div>
      ))}

      {previewDoc && (
        <DocumentPreviewModal
          title={previewDoc.title}
          signedUrl={previewDoc.signedUrl}
          fileType={previewDoc.fileType}
          onClose={() => setPreviewDoc(null)}
        />
      )}
    </div>
  )
}
