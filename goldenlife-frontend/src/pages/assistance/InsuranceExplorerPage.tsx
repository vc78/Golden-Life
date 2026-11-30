import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { Bookmark, Check, PhoneCall, Scale, Search, Shield } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useInsurancePlans, useSavedOpportunities } from '@/hooks/useAssistance'
import { DataSourceBadge } from '@/features/assistance/components/DataSourceBadge'
import { AssistanceRequestModal } from '@/features/assistance/components/AssistanceRequestModal'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'
import { formatCurrency } from '@/utils/format'
import type { InsuranceCategory, InsurancePlan } from '@/types/assistance'

const insuranceCategories: Array<{ label: string; value: InsuranceCategory | '' }> = [
  { label: 'All Plans', value: '' },
  { label: 'Health Insurance', value: 'HEALTH' },
  { label: 'Life Insurance', value: 'LIFE' },
  { label: 'Vehicle Insurance', value: 'VEHICLE' },
  { label: 'Home Insurance', value: 'HOME' },
  { label: 'Business Insurance', value: 'BUSINESS' },
  { label: 'Travel Insurance', value: 'TRAVEL' },
]

export function InsuranceExplorerPage() {
  const [searchParams] = useSearchParams()
  const [category, setCategory] = useState<InsuranceCategory | ''>('')
  const [query, setQuery] = useState(searchParams.get('q') ?? '')
  const [compareIds, setCompareIds] = useState<string[]>([])
  const [requestModalOpen, setRequestModalOpen] = useState(false)
  const [selectedPlanName, setSelectedPlanName] = useState('')

  const { data: plans, isLoading, isError, refetch } = useInsurancePlans({
    category: category || undefined,
    q: query || undefined,
  })
  const { isSaved, toggleSave } = useSavedOpportunities()

  const comparedPlans: InsurancePlan[] = (plans ?? []).filter((p) =>
    compareIds.includes(p.id),
  )

  function toggleCompare(id: string) {
    setCompareIds((prev) =>
      prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id].slice(-3),
    )
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="flex flex-col justify-between gap-4 border-b border-border pb-6 lg:flex-row lg:items-end">
        <div>
          <span className="inline-flex items-center gap-1.5 text-xs font-semibold uppercase tracking-widest text-gold-hover">
            <Shield className="h-3.5 w-3.5" />
            <span>GoldenLife Insurance Assistance</span>
          </span>
          <h1 className="mt-1.5 font-display text-3xl font-bold tracking-tight text-foreground">
            Insurance Discovery &amp; Plan Comparison
          </h1>
          <p className="mt-1.5 max-w-2xl text-sm text-muted-foreground">
            Compare verified insurance providers across Health, Life, Vehicle, Home, Business, and Travel categories. Estimates are clearly distinguished from confirmed quotations.
          </p>
        </div>

        <Button
          className="gap-2 rounded-xl"
          onClick={() => {
            setSelectedPlanName('Insurance Advisor Callback')
            setRequestModalOpen(true)
          }}
        >
          <PhoneCall className="h-4 w-4" />
          <span>Find an Insurance Advisor</span>
        </Button>
      </div>

      {/* Category Tabs & Search */}
      <div className="mt-6 flex flex-col justify-between gap-4 lg:flex-row lg:items-center">
        <div className="flex flex-wrap gap-2">
          {insuranceCategories.map((cat) => (
            <button
              key={cat.label}
              type="button"
              onClick={() => setCategory(cat.value)}
              className={`rounded-full border px-3.5 py-1.5 text-xs font-medium transition-colors ${
                category === cat.value
                  ? 'border-primary bg-primary text-primary-foreground'
                  : 'border-border bg-card text-muted-foreground hover:bg-surface'
              }`}
            >
              {cat.label}
            </button>
          ))}
        </div>

        <div className="relative w-full lg:w-72">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <input
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search plans or providers..."
            className="h-10 w-full rounded-xl border border-input bg-card pl-9 pr-3 text-xs focus:border-primary focus:outline-none"
          />
        </div>
      </div>

      {/* Side-by-Side Comparison Bar */}
      {comparedPlans.length > 0 && (
        <section className="mt-6 rounded-2xl border border-gold-border bg-gold-soft/50 p-5">
          <div className="flex items-center justify-between">
            <h2 className="flex items-center gap-2 font-display text-base font-bold text-foreground">
              <Scale className="h-4 w-4 text-gold-hover" />
              <span>Comparing {comparedPlans.length} Plans</span>
            </h2>
            <button
              type="button"
              onClick={() => setCompareIds([])}
              className="text-xs font-semibold text-primary hover:underline"
            >
              Clear Comparison
            </button>
          </div>
          <div className="mt-4 grid gap-4 md:grid-cols-3">
            {comparedPlans.map((p) => (
              <div key={p.id} className="rounded-xl border border-border bg-card p-4 text-xs">
                <p className="font-bold text-foreground">{p.planName}</p>
                <p className="text-muted-foreground">{p.providerName}</p>
                <p className="mt-2 font-display text-base font-bold text-primary">
                  {formatCurrency(p.estimatedPremium, p.currency)} / {p.premiumFrequency}
                </p>
                <p className="mt-1 text-muted-foreground">{p.coverageSummary}</p>
              </div>
            ))}
          </div>
        </section>
      )}

      {/* Plans Grid */}
      <div className="mt-8">
        {isLoading ? (
          <LoadingGridSkeleton count={3} columnsClass="grid-cols-1 md:grid-cols-3" />
        ) : isError || !plans ? (
          <UnavailableState
            title="Insurance Plans Unavailable"
            description="Verified insurance plans, coverage comparisons, claim assistance, and renewal reminders will populate once connected to /api/assistance/insurance/plans. Use 'Find an Insurance Advisor' above to submit a callback request."
            onRetry={() => refetch()}
          />
        ) : plans.length === 0 ? (
          <EmptyState
            title="No Insurance Plans Found"
            description="No verified plans matched your current category or search."
          />
        ) : (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {plans.map((plan) => {
              const isComparing = compareIds.includes(plan.id)
              return (
                <article
                  key={plan.id}
                  className="gl-card-luxury flex flex-col justify-between rounded-2xl p-6"
                >
                  <div>
                    <div className="flex items-center justify-between gap-2">
                      <span className="text-xs font-semibold text-primary">
                        {plan.providerName}
                      </span>
                      <DataSourceBadge status={plan.sourceStatus} />
                    </div>
                    <h3 className="mt-2 font-display text-lg font-bold text-foreground">
                      {plan.planName}
                    </h3>
                    <p className="mt-2 font-display text-2xl font-bold text-foreground">
                      {formatCurrency(plan.estimatedPremium, plan.currency)}
                      <span className="text-xs font-normal text-muted-foreground">
                        {' '}
                        / {plan.premiumFrequency}{' '}
                        {plan.isEstimate ? '(Estimate)' : '(Confirmed Quote)'}
                      </span>
                    </p>
                    <p className="mt-2 text-xs text-muted-foreground">{plan.coverageSummary}</p>

                    <ul className="mt-4 space-y-1.5 border-t border-border pt-3">
                      {plan.policyBenefits.slice(0, 4).map((b) => (
                        <li key={b} className="flex items-start gap-1.5 text-xs text-foreground">
                          <Check className="mt-0.5 h-3.5 w-3.5 shrink-0 text-primary" />
                          <span>{b}</span>
                        </li>
                      ))}
                    </ul>
                  </div>

                  <div className="mt-5 flex flex-wrap gap-2 border-t border-border pt-4">
                    <Button
                      size="sm"
                      className="flex-1"
                      onClick={() => {
                        setSelectedPlanName(plan.planName)
                        setRequestModalOpen(true)
                      }}
                    >
                      Request Callback
                    </Button>
                    <Button
                      variant={isComparing ? 'secondary' : 'outline'}
                      size="sm"
                      onClick={() => toggleCompare(plan.id)}
                    >
                      {isComparing ? 'Comparing' : 'Compare'}
                    </Button>
                    <Button
                      variant="ghost"
                      size="icon"
                      aria-label={`Save ${plan.planName}`}
                      onClick={() =>
                        toggleSave({
                          id: plan.id,
                          domain: 'insurance',
                          title: plan.planName,
                          subtitle: plan.providerName,
                          href: '/assistance/insurance',
                        })
                      }
                    >
                      <Bookmark
                        className={`h-4 w-4 ${isSaved(plan.id) ? 'fill-current text-gold-hover' : ''}`}
                      />
                    </Button>
                  </div>
                </article>
              )
            })}
          </div>
        )}
      </div>

      <AssistanceRequestModal
        open={requestModalOpen}
        domain="insurance"
        title="Insurance Assistance Request"
        defaultSubject={selectedPlanName}
        onClose={() => setRequestModalOpen(false)}
      />
    </div>
  )
}
