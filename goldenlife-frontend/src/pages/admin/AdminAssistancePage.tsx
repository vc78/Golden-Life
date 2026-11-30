import { ShieldCheck } from 'lucide-react'
import { UnavailableState } from '@/components/common/StateFeedback'

const adminModules = [
  'Property Listings & Owner Verification',
  'Employer Approvals & Job Vacancies',
  'Scholarships & Education Portals',
  'Healthcare Providers & Emergency Directory',
  'Insurance Providers & Plan Terms',
  'Government & Business Schemes',
  'Customer Inquiries & Verification Logs',
]

export function AdminAssistancePage() {
  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground">
          Assistance Hub Administration
        </h1>
        <p className="mt-1 text-sm text-muted-foreground">
          Manage listings, approve property/employer submissions, update verification status, and monitor expired entries across all six assistance domains.
        </p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {adminModules.map((mod) => (
          <div key={mod} className="rounded-xl border border-border bg-card p-5">
            <ShieldCheck className="h-5 w-5 text-primary" />
            <h2 className="mt-3 font-display text-sm font-bold text-foreground">{mod}</h2>
            <p className="mt-1 text-xs text-muted-foreground">
              Pending backend admin API integration.
            </p>
          </div>
        ))}
      </div>

      <UnavailableState
        title="Admin Assistance Endpoints Not Connected"
        description="Moderation queues, listing approvals, and verification controls will populate once connected to protected Spring Boot /api/admin/assistance/* endpoints."
      />
    </div>
  )
}
