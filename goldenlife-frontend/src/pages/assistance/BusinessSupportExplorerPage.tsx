import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { ExternalLink, Landmark, Search, Wallet } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useBusinessPrograms } from '@/hooks/useAssistance'
import { DataSourceBadge } from '@/features/assistance/components/DataSourceBadge'
import { AssistanceRequestModal } from '@/features/assistance/components/AssistanceRequestModal'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'

const businessCategories = [
  'All',
  'Business Loans',
  'Government Business Schemes',
  'MSME Support',
  'Startup Funding',
  'Business Grants',
  'Business Registration',
  'GST Assistance',
  'Business Consultancy',
  'Marketing Support',
  'Skill Development',
  'Women Entrepreneurship Programs',
  'Business Networking',
]

export function BusinessSupportExplorerPage() {
  const [searchParams] = useSearchParams()
  const [category, setCategory] = useState('All')
  const [govOnly, setGovOnly] = useState(false)
  const [query, setQuery] = useState(searchParams.get('q') ?? '')
  const [modalOpen, setModalOpen] = useState(false)
  const [selectedProgram, setSelectedProgram] = useState('')

  const { data: programs, isLoading, isError, refetch } = useBusinessPrograms({
    category: category === 'All' ? undefined : category,
    governmentBackedOnly: govOnly || undefined,
    q: query || undefined,
  })

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="flex flex-col justify-between gap-4 border-b border-border pb-6 lg:flex-row lg:items-end">
        <div>
          <span className="inline-flex items-center gap-1.5 text-xs font-semibold uppercase tracking-widest text-gold-hover">
            <Wallet className="h-3.5 w-3.5" />
            <span>GoldenLife Small Business Support</span>
          </span>
          <h1 className="mt-1.5 font-display text-3xl font-bold tracking-tight text-foreground">
            MSME Schemes, Loans &amp; Startup Support
          </h1>
          <p className="mt-1.5 max-w-2xl text-sm text-muted-foreground">
            Discover government-backed business schemes, MSME support, registration services, and verified financial products. Government programs are clearly distinguished from private offerings.
          </p>
        </div>

        <Button
          className="rounded-xl"
          onClick={() => {
            setSelectedProgram('Business Assistance Request')
            setModalOpen(true)
          }}
        >
          Submit Business Requirement
        </Button>
      </div>

      {/* Category Pills */}
      <div className="mt-6 flex flex-wrap gap-2">
        {businessCategories.map((cat) => (
          <button
            key={cat}
            type="button"
            onClick={() => setCategory(cat)}
            className={`rounded-full border px-3 py-1.5 text-xs font-medium transition-colors ${
              category === cat
                ? 'border-primary bg-primary text-primary-foreground'
                : 'border-border bg-card text-muted-foreground hover:bg-surface'
            }`}
          >
            {cat}
          </button>
        ))}
      </div>

      {/* Search & Gov Filter */}
      <div className="mt-5 flex flex-col items-start justify-between gap-3 sm:flex-row sm:items-center">
        <div className="relative w-full flex-1">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <input
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search MSME schemes, GST, startup grants, loans..."
            className="h-10 w-full rounded-xl border border-input bg-card pl-9 pr-3 text-xs focus:border-primary focus:outline-none"
          />
        </div>
        <label className="flex cursor-pointer items-center gap-2 rounded-xl border border-border bg-card px-4 py-2.5 text-xs font-medium">
          <input
            type="checkbox"
            checked={govOnly}
            onChange={(e) => setGovOnly(e.target.checked)}
            className="h-3.5 w-3.5 accent-primary"
          />
          <Landmark className="h-3.5 w-3.5 text-primary" />
          <span>Government-Backed Only</span>
        </label>
      </div>

      {/* Results */}
      <div className="mt-8">
        {isLoading ? (
          <LoadingGridSkeleton count={3} columnsClass="grid-cols-1 md:grid-cols-3" />
        ) : isError || !programs ? (
          <UnavailableState
            title="Business Support Directory Unavailable"
            description="Verified MSME schemes, startup funding programs, and consultant directories will populate once connected to /api/assistance/business."
            onRetry={() => refetch()}
          />
        ) : programs.length === 0 ? (
          <EmptyState
            title="No Programs Found"
            description="No business support programs matched your current filters."
          />
        ) : (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {programs.map((prog) => (
              <article
                key={prog.id}
                className="gl-card-luxury flex flex-col justify-between rounded-2xl p-6"
              >
                <div>
                  <div className="flex items-center justify-between gap-2">
                    <span
                      className={`rounded-full px-2.5 py-0.5 text-[10px] font-semibold ${
                        prog.isGovernmentBacked
                          ? 'bg-accent text-primary'
                          : 'border border-gold-border bg-gold-soft text-gold-foreground'
                      }`}
                    >
                      {prog.isGovernmentBacked ? 'Government-Backed' : 'Private / Partner'}
                    </span>
                    <DataSourceBadge status={prog.sourceStatus} />
                  </div>
                  <h3 className="mt-3 font-display text-lg font-bold text-foreground">
                    {prog.title}
                  </h3>
                  <p className="mt-1 text-xs text-muted-foreground">
                    {prog.organizationName} · {prog.category}
                  </p>
                  {prog.fundingRangeDisplay && (
                    <p className="mt-2 font-display text-sm font-bold text-primary">
                      {prog.fundingRangeDisplay}
                    </p>
                  )}
                  {prog.interestRateDisplay && (
                    <p className="mt-1 text-xs text-muted-foreground">
                      Interest: {prog.interestRateDisplay}
                    </p>
                  )}
                </div>

                <div className="mt-5 flex gap-2 border-t border-border pt-4">
                  {prog.officialPortalUrl && (
                    <a
                      href={prog.officialPortalUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="flex-1"
                    >
                      <Button variant="outline" size="sm" className="w-full gap-1.5">
                        <span>Portal</span>
                        <ExternalLink className="h-3.5 w-3.5" />
                      </Button>
                    </a>
                  )}
                  <Button
                    size="sm"
                    className="flex-1"
                    onClick={() => {
                      setSelectedProgram(prog.title)
                      setModalOpen(true)
                    }}
                  >
                    Request Assistance
                  </Button>
                </div>
              </article>
            ))}
          </div>
        )}
      </div>

      <AssistanceRequestModal
        open={modalOpen}
        domain="business"
        title="Business Support Request"
        defaultSubject={selectedProgram}
        onClose={() => setModalOpen(false)}
      />
    </div>
  )
}
