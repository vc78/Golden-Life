import { Link, useParams } from 'react-router-dom'
import {
  CheckCircle2,
  ChevronRight,
  ClipboardList,
  ShieldCheck,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useBenefitDetail } from '@/hooks/useMembership'
import { BenefitDocumentList } from '@/features/membership/components/BenefitDocumentList'
import { SubscriptionRequiredPanel } from '@/features/membership/components/SubscriptionRequiredPanel'
import {
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'

export function BenefitDetailPage() {
  const { benefitSlug = '' } = useParams()
  const { data: benefit, isLoading, isError, refetch } = useBenefitDetail(benefitSlug)

  const fallbackTitle = benefitSlug
    .split('-')
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join(' ')

  if (isLoading) {
    return (
      <div className="space-y-6">
        <LoadingGridSkeleton count={2} columnsClass="grid-cols-1" />
      </div>
    )
  }

  if (isError || !benefit) {
    return (
      <div className="space-y-6">
        <nav aria-label="Breadcrumb" className="flex items-center gap-1.5 text-xs text-muted-foreground">
          <Link to="/membership" className="hover:text-primary">
            Overview
          </Link>
          <ChevronRight className="h-3.5 w-3.5" />
          <Link to="/membership/benefits" className="hover:text-primary">
            Benefits
          </Link>
          <ChevronRight className="h-3.5 w-3.5" />
          <span className="font-medium text-foreground">{fallbackTitle}</span>
        </nav>

        <div className="border-b border-border pb-5">
          <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
            {fallbackTitle}
          </h1>
          <p className="mt-1.5 text-sm text-muted-foreground">
            Benefit terms, eligibility conditions, protected documents, and service-request actions are awaiting authorized business configuration.
          </p>
        </div>

        <SubscriptionRequiredPanel
          benefitName={fallbackTitle}
          reason="Benefit eligibility and protected actions are verified by the Golden Life backend once connected."
        />

        <UnavailableState
          title={`${fallbackTitle} Configuration Unavailable`}
          description="Live benefit terms, eligibility requirements, and protected documents will load here automatically from /api/benefits/{slug}."
          onRetry={() => refetch()}
        />
      </div>
    )
  }

  return (
    <div className="space-y-8">
      {/* Breadcrumb */}
      <nav aria-label="Breadcrumb" className="flex items-center gap-1.5 text-xs text-muted-foreground">
        <Link to="/membership" className="hover:text-primary">
          Overview
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <Link to="/membership/benefits" className="hover:text-primary">
          Benefits
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <span className="font-medium text-foreground">{benefit.name}</span>
      </nav>

      {/* Benefit Header */}
      <div className="border-b border-border pb-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
            {benefit.name}
          </h1>
          <span
            className={`inline-flex items-center gap-1.5 rounded-full border px-3 py-1 text-xs font-semibold ${
              benefit.hasAccess
                ? 'border-primary/30 bg-accent text-primary'
                : 'border-gold-border bg-gold-soft text-gold-foreground'
            }`}
          >
            <ShieldCheck className="h-3.5 w-3.5" />
            <span>{benefit.hasAccess ? 'Eligible & Active' : 'Access Restricted'}</span>
          </span>
        </div>

        <p className="mt-3 max-w-3xl text-sm leading-relaxed text-muted-foreground">
          {benefit.description}
        </p>

        {!benefit.configured && (
          <div className="mt-4 rounded-lg border border-gold-border bg-gold-soft px-4 py-2.5 text-xs font-medium text-gold-foreground">
            This benefit is awaiting authorized business configuration for final terms and entitlements.
          </div>
        )}
      </div>

      {/* Subscription Gating Panel */}
      {!benefit.hasAccess && (
        <SubscriptionRequiredPanel
          benefitName={benefit.name}
          reason={benefit.accessStatusReason}
        />
      )}

      {/* Eligibility & Terms */}
      <div className="grid gap-6 lg:grid-cols-2">
        <section className="rounded-xl border border-border bg-card p-6">
          <h2 className="font-display text-base font-bold text-foreground">
            Eligibility Requirements
          </h2>
          {benefit.eligibilityRequirements.length > 0 ? (
            <ul className="mt-4 space-y-2.5">
              {benefit.eligibilityRequirements.map((item) => (
                <li key={item} className="flex items-start gap-2 text-sm text-foreground">
                  <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-primary" />
                  <span>{item}</span>
                </li>
              ))}
            </ul>
          ) : (
            <p className="mt-3 text-sm text-muted-foreground">
              Eligibility rules are awaiting authorized business configuration.
            </p>
          )}
        </section>

        <section className="rounded-xl border border-border bg-card p-6">
          <h2 className="font-display text-base font-bold text-foreground">
            Applicable Terms
          </h2>
          {benefit.terms.length > 0 ? (
            <ul className="mt-4 list-disc space-y-2 pl-5 text-sm text-muted-foreground">
              {benefit.terms.map((term) => (
                <li key={term}>{term}</li>
              ))}
            </ul>
          ) : (
            <p className="mt-3 text-sm text-muted-foreground">
              Benefit terms are awaiting authorized business configuration.
            </p>
          )}
        </section>
      </div>

      {/* Protected Benefit Documents */}
      <section className="space-y-4">
        <h2 className="font-display text-lg font-bold text-foreground">
          Benefit Documents &amp; Resources
        </h2>
        <BenefitDocumentList documents={benefit.documents} hasAccess={benefit.hasAccess} />
      </section>

      {/* Service Request Entry */}
      {benefit.hasAccess && benefit.serviceRequestEnabled && (
        <section className="flex flex-col justify-between gap-4 rounded-xl border border-border bg-card p-6 sm:flex-row sm:items-center">
          <div>
            <h2 className="font-display text-base font-bold text-foreground">
              Need Assistance under {benefit.name}?
            </h2>
            <p className="mt-1 text-sm text-muted-foreground">
              Submit a new service request or track coordinator and partner progress.
            </p>
          </div>
          <Link to={`/services/${benefit.slug}`}>
            <Button className="gap-2">
              <ClipboardList className="h-4 w-4" />
              <span>Open Service Requests</span>
            </Button>
          </Link>
        </section>
      )}
    </div>
  )
}
