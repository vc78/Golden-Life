import { FileText } from 'lucide-react'
import { UnavailableState } from '@/components/common/StateFeedback'

export function MyDocumentsPage() {
  return (
    <div className="space-y-6">
      <div className="border-b border-border pb-5">
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          My Documents
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Authorized benefit documents and service-request attachments issued through Golden Life.
        </p>
      </div>

      <UnavailableState
        title="Protected Document Library Unavailable"
        description="Your authorized benefit documents and short-lived signed downloads will appear here once connected to the Spring Boot document access service."
      />

      <div className="flex items-center gap-2 text-xs text-muted-foreground">
        <FileText className="h-4 w-4 text-primary" />
        <span>
          Documents are protected by server-side membership eligibility and audit logging.
        </span>
      </div>
    </div>
  )
}
