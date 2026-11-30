import { Link } from 'react-router-dom'
import { Bookmark, ClipboardList, Trash2 } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useSavedOpportunities } from '@/hooks/useAssistance'
import { EmptyState, UnavailableState } from '@/components/common/StateFeedback'

export function MyAssistancePage() {
  const { saved, toggleSave } = useSavedOpportunities()

  return (
    <div className="mx-auto max-w-6xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="border-b border-border pb-6">
        <h1 className="font-display text-3xl font-bold tracking-tight text-foreground">
          My Assistance Dashboard
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Manage your saved properties, jobs, scholarships, insurance plans, and submitted assistance requests.
        </p>
      </div>

      {/* Saved Opportunities */}
      <section className="mt-8 space-y-4">
        <h2 className="flex items-center gap-2 font-display text-xl font-bold text-foreground">
          <Bookmark className="h-5 w-5 text-gold-hover" />
          <span>Saved Opportunities ({saved.length})</span>
        </h2>

        {saved.length === 0 ? (
          <EmptyState
            title="No Saved Opportunities"
            description="Bookmark properties, jobs, scholarships, or insurance plans across the Assistance Hub to track them here."
          />
        ) : (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {saved.map((item) => (
              <div
                key={item.id}
                className="flex flex-col justify-between rounded-xl border border-border bg-card p-5"
              >
                <div>
                  <span className="text-[11px] font-semibold uppercase tracking-wider text-gold-hover">
                    {item.domain.replace('-', ' ')}
                  </span>
                  <h3 className="mt-1 font-display text-base font-bold text-foreground">
                    {item.title}
                  </h3>
                  {item.subtitle && (
                    <p className="mt-1 text-xs text-muted-foreground">{item.subtitle}</p>
                  )}
                </div>

                <div className="mt-4 flex items-center justify-between gap-2 border-t border-border pt-3">
                  <Link to={item.href}>
                    <Button size="sm" variant="outline">
                      Open
                    </Button>
                  </Link>
                  <Button
                    size="icon"
                    variant="ghost"
                    aria-label={`Remove ${item.title}`}
                    onClick={() => toggleSave(item)}
                  >
                    <Trash2 className="h-4 w-4 text-destructive" />
                  </Button>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      {/* Submitted Requests */}
      <section className="mt-12 space-y-4">
        <h2 className="flex items-center gap-2 font-display text-xl font-bold text-foreground">
          <ClipboardList className="h-5 w-5 text-primary" />
          <span>Submitted Assistance Requests &amp; Inquiries</span>
        </h2>

        <UnavailableState
          title="Live Request Tracking Unavailable"
          description="Your submitted property inquiries, advisor callbacks, job applications, and assistance tickets will load here once signed in and connected to /api/assistance/requests."
        />
      </section>
    </div>
  )
}
