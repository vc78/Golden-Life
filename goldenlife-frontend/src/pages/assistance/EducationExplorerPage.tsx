import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { Bookmark, CalendarClock, ExternalLink, GraduationCap, Search } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useEducationOpportunities, useSavedOpportunities } from '@/hooks/useAssistance'
import { DataSourceBadge } from '@/features/assistance/components/DataSourceBadge'
import { AssistanceRequestModal } from '@/features/assistance/components/AssistanceRequestModal'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'

const educationCategories = [
  'All',
  'Scholarships',
  'Government Education Schemes',
  'Private Scholarships',
  'College Admissions',
  'University Admissions',
  'Online Courses',
  'Skill Development Programs',
  'Competitive Exam Preparation',
  'Internship Programs',
  'Study Abroad Assistance',
]

export function EducationExplorerPage() {
  const [searchParams] = useSearchParams()
  const [category, setCategory] = useState('All')
  const [level, setLevel] = useState('')
  const [query, setQuery] = useState(searchParams.get('q') ?? '')
  const [modalOpen, setModalOpen] = useState(false)

  const { data: items, isLoading, isError, refetch } = useEducationOpportunities({
    category: category === 'All' ? undefined : category,
    educationLevel: level || undefined,
    q: query || undefined,
  })
  const { isSaved, toggleSave } = useSavedOpportunities()

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="flex flex-col justify-between gap-4 border-b border-border pb-6 lg:flex-row lg:items-end">
        <div>
          <span className="inline-flex items-center gap-1.5 text-xs font-semibold uppercase tracking-widest text-gold-hover">
            <GraduationCap className="h-3.5 w-3.5" />
            <span>GoldenLife Education Assistance</span>
          </span>
          <h1 className="mt-1.5 font-display text-3xl font-bold tracking-tight text-foreground">
            Scholarships, Admissions &amp; Skill Discovery
          </h1>
          <p className="mt-1.5 max-w-2xl text-sm text-muted-foreground">
            Explore verified government schemes, scholarships, college admissions, and skill programs with official portal links and application deadlines.
          </p>
        </div>

        <Button className="rounded-xl" onClick={() => setModalOpen(true)}>
          Request Education Guidance
        </Button>
      </div>

      {/* Category Pills */}
      <div className="mt-6 flex flex-wrap gap-2">
        {educationCategories.map((cat) => (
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

      {/* Search & Level Filter */}
      <div className="mt-5 flex flex-col gap-3 sm:flex-row">
        <div className="relative flex-1">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <input
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search scholarships, courses, exams, universities..."
            className="h-10 w-full rounded-xl border border-input bg-card pl-9 pr-3 text-xs focus:border-primary focus:outline-none"
          />
        </div>
        <select
          value={level}
          onChange={(e) => setLevel(e.target.value)}
          className="h-10 rounded-xl border border-input bg-card px-3 text-xs focus:border-primary focus:outline-none"
        >
          <option value="">All Education Levels</option>
          <option value="SCHOOL">School</option>
          <option value="UNDERGRADUATE">Undergraduate</option>
          <option value="POSTGRADUATE">Postgraduate</option>
          <option value="DIPLOMA">Diploma / Skill</option>
        </select>
      </div>

      {/* Results */}
      <div className="mt-8">
        {isLoading ? (
          <LoadingGridSkeleton count={3} columnsClass="grid-cols-1 md:grid-cols-3" />
        ) : isError || !items ? (
          <UnavailableState
            title="Education Opportunities Unavailable"
            description="Verified scholarships, government education schemes, deadlines, and official portal links will populate once connected to /api/assistance/education."
            onRetry={() => refetch()}
          />
        ) : items.length === 0 ? (
          <EmptyState
            title="No Opportunities Found"
            description="No verified education opportunities matched your filters."
          />
        ) : (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {items.map((item) => (
              <article
                key={item.id}
                className="gl-card-luxury flex flex-col justify-between rounded-2xl p-6"
              >
                <div>
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-xs font-semibold text-primary">
                      {item.providerName}
                    </span>
                    <DataSourceBadge status={item.sourceStatus} />
                  </div>
                  <h3 className="mt-2 font-display text-lg font-bold text-foreground">
                    {item.title}
                  </h3>
                  <p className="mt-1 text-xs text-muted-foreground">
                    {item.category} · {item.educationLevel}
                  </p>
                  {item.amountDisplay && (
                    <p className="mt-2 font-display text-base font-bold text-gold-hover">
                      {item.amountDisplay}
                    </p>
                  )}
                  {item.applicationDeadline && (
                    <p className="mt-2 flex items-center gap-1.5 text-xs text-foreground">
                      <CalendarClock className="h-3.5 w-3.5 text-primary" />
                      <span>
                        Deadline: {new Date(item.applicationDeadline).toLocaleDateString()}
                      </span>
                    </p>
                  )}
                </div>

                <div className="mt-5 flex items-center gap-2 border-t border-border pt-4">
                  {item.officialPortalUrl && (
                    <a
                      href={item.officialPortalUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="flex-1"
                    >
                      <Button size="sm" className="w-full gap-1.5">
                        <span>Official Portal</span>
                        <ExternalLink className="h-3.5 w-3.5" />
                      </Button>
                    </a>
                  )}
                  <Button
                    variant="outline"
                    size="icon"
                    aria-label={`Save ${item.title}`}
                    onClick={() =>
                      toggleSave({
                        id: item.id,
                        domain: 'education',
                        title: item.title,
                        subtitle: item.providerName,
                        href: '/assistance/education',
                      })
                    }
                  >
                    <Bookmark
                      className={`h-4 w-4 ${isSaved(item.id) ? 'fill-current text-gold-hover' : ''}`}
                    />
                  </Button>
                </div>
              </article>
            ))}
          </div>
        )}
      </div>

      <AssistanceRequestModal
        open={modalOpen}
        domain="education"
        title="Education Assistance Request"
        onClose={() => setModalOpen(false)}
      />
    </div>
  )
}
