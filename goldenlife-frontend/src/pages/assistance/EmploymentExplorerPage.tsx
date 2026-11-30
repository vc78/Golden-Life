import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import {
  Bookmark,
  Briefcase,
  CheckCircle2,
  MapPin,
  Plus,
  Search,
  X,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  useJobs,
  usePublishJob,
  useSavedOpportunities,
  useUserLocation,
} from '@/hooks/useAssistance'
import { LocationSelector } from '@/features/assistance/components/LocationSelector'
import { DataSourceBadge } from '@/features/assistance/components/DataSourceBadge'
import { AssistanceRequestModal } from '@/features/assistance/components/AssistanceRequestModal'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'

const jobCategories = [
  'All',
  'Full-Time Jobs',
  'Part-Time Jobs',
  'Work From Home',
  'Remote Jobs',
  'Government Jobs',
  'Private Sector Jobs',
  'Internships',
  'Freshers Jobs',
  'Experienced Jobs',
  'Freelance Opportunities',
  'Apprenticeships',
  'Skill Development Programs',
]

const employerJobSchema = z.object({
  title: z.string().trim().min(3, 'Job title is required'),
  companyName: z.string().trim().min(2, 'Company name is required'),
  location: z.string().trim().min(2, 'Location is required'),
  salaryRange: z.string().trim().optional(),
  experienceRequired: z.string().trim().min(1, 'Experience requirement is required'),
  employmentType: z.string().trim().min(1),
  workMode: z.enum(['REMOTE', 'ON_SITE', 'HYBRID']),
  industry: z.string().trim().min(2, 'Industry is required'),
  skillsRequired: z.string().trim().min(2, 'Skills are required'),
})

type EmployerJobValues = z.infer<typeof employerJobSchema>

export function EmploymentExplorerPage() {
  const [searchParams] = useSearchParams()
  const { location, setLocation } = useUserLocation()
  const { isSaved, toggleSave } = useSavedOpportunities()

  const [category, setCategory] = useState('All')
  const [workMode, setWorkMode] = useState('')
  const [query, setQuery] = useState(searchParams.get('q') ?? '')
  const [applyJobTitle, setApplyJobTitle] = useState<string | null>(null)
  const [employerModalOpen, setEmployerModalOpen] = useState(false)
  const [employerSuccess, setEmployerSuccess] = useState(false)
  const [employerError, setEmployerError] = useState<string | null>(null)

  const { data: jobs, isLoading, isError, refetch } = useJobs({
    category: category === 'All' ? undefined : category,
    workMode: workMode || undefined,
    location: location?.city,
    q: query || undefined,
  })

  const publishJob = usePublishJob()
  const employerForm = useForm<EmployerJobValues>({
    resolver: zodResolver(employerJobSchema),
    defaultValues: { employmentType: 'Full-Time Jobs', workMode: 'ON_SITE' },
  })

  async function onPublishJob(values: EmployerJobValues) {
    setEmployerError(null)
    try {
      await publishJob.mutateAsync(values)
      setEmployerSuccess(true)
      employerForm.reset()
    } catch {
      setEmployerError(
        'Unable to publish vacancy — employer job submission endpoint is unavailable.',
      )
    }
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="flex flex-col justify-between gap-4 border-b border-border pb-6 lg:flex-row lg:items-end">
        <div>
          <span className="inline-flex items-center gap-1.5 text-xs font-semibold uppercase tracking-widest text-gold-hover">
            <Briefcase className="h-3.5 w-3.5" />
            <span>GoldenLife Employment Assistance</span>
          </span>
          <h1 className="mt-1.5 font-display text-3xl font-bold tracking-tight text-foreground">
            Job &amp; Career Discovery Portal
          </h1>
          <p className="mt-1.5 max-w-2xl text-sm text-muted-foreground">
            Explore verified full-time, part-time, remote, government, fresher, and internship opportunities, or submit openings via the employer portal.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <LocationSelector location={location} onChange={setLocation} />
          <Button
            className="gap-1.5 rounded-xl"
            onClick={() => {
              setEmployerSuccess(false)
              setEmployerError(null)
              setEmployerModalOpen(true)
            }}
          >
            <Plus className="h-4 w-4" />
            <span>Post a Job (Employer)</span>
          </Button>
        </div>
      </div>

      {/* Category Pills */}
      <div className="mt-6 flex flex-wrap gap-2">
        {jobCategories.map((cat) => (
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

      {/* Search & Work Mode */}
      <div className="mt-5 flex flex-col gap-3 sm:flex-row">
        <div className="relative flex-1">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <input
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search job title, company, skills..."
            className="h-10 w-full rounded-xl border border-input bg-card pl-9 pr-3 text-xs focus:border-primary focus:outline-none"
          />
        </div>
        <select
          value={workMode}
          onChange={(e) => setWorkMode(e.target.value)}
          className="h-10 rounded-xl border border-input bg-card px-3 text-xs focus:border-primary focus:outline-none"
        >
          <option value="">All Work Modes</option>
          <option value="ON_SITE">On-Site</option>
          <option value="REMOTE">Remote</option>
          <option value="HYBRID">Hybrid</option>
        </select>
      </div>

      {/* Results */}
      <div className="mt-8">
        {isLoading ? (
          <LoadingGridSkeleton count={3} columnsClass="grid-cols-1 md:grid-cols-2" />
        ) : isError || !jobs ? (
          <UnavailableState
            title="Job Feed Unavailable"
            description="Verified employer vacancies and job feeds will populate once connected to /api/assistance/jobs. Authorized employers can submit openings using 'Post a Job'."
            onRetry={() => refetch()}
          />
        ) : jobs.length === 0 ? (
          <EmptyState
            title="No Job Openings Found"
            description="No verified job openings matched your current filters."
          />
        ) : (
          <div className="grid gap-6 md:grid-cols-2">
            {jobs.map((job) => (
              <article
                key={job.id}
                className="gl-card-luxury flex flex-col justify-between rounded-2xl p-6"
              >
                <div>
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-xs font-semibold text-primary">
                      {job.companyName}
                    </span>
                    <DataSourceBadge status={job.sourceStatus} />
                  </div>
                  <h3 className="mt-2 font-display text-lg font-bold text-foreground">
                    {job.title}
                  </h3>
                  <p className="mt-1 flex items-center gap-1.5 text-xs text-muted-foreground">
                    <MapPin className="h-3.5 w-3.5 text-primary" />
                    <span>
                      {job.location} · {job.workMode.replace('_', '-')} · {job.employmentType}
                    </span>
                  </p>
                  {job.salaryRange && (
                    <p className="mt-2 text-xs font-semibold text-foreground">
                      Salary: {job.salaryRange}
                    </p>
                  )}
                  <p className="mt-1 text-xs text-muted-foreground">
                    Experience: {job.experienceRequired}
                  </p>

                  {job.skillsRequired.length > 0 && (
                    <div className="mt-3 flex flex-wrap gap-1.5">
                      {job.skillsRequired.map((s) => (
                        <span
                          key={s}
                          className="rounded-md border border-border bg-surface px-2 py-0.5 text-[11px]"
                        >
                          {s}
                        </span>
                      ))}
                    </div>
                  )}
                </div>

                <div className="mt-5 flex items-center gap-2 border-t border-border pt-4">
                  <Button
                    size="sm"
                    className="flex-1"
                    disabled={job.applicationStatus === 'APPLIED'}
                    onClick={() => setApplyJobTitle(`Apply: ${job.title} at ${job.companyName}`)}
                  >
                    {job.applicationStatus === 'APPLIED' ? 'Applied' : 'Apply Now'}
                  </Button>
                  <Button
                    variant="outline"
                    size="icon"
                    aria-label={`Save ${job.title}`}
                    onClick={() =>
                      toggleSave({
                        id: job.id,
                        domain: 'employment',
                        title: job.title,
                        subtitle: `${job.companyName} · ${job.location}`,
                        href: '/assistance/employment',
                      })
                    }
                  >
                    <Bookmark
                      className={`h-4 w-4 ${isSaved(job.id) ? 'fill-current text-gold-hover' : ''}`}
                    />
                  </Button>
                </div>
              </article>
            ))}
          </div>
        )}
      </div>

      {/* Job Application Modal */}
      <AssistanceRequestModal
        open={applyJobTitle !== null}
        domain="employment"
        title="Apply for Position"
        defaultSubject={applyJobTitle ?? ''}
        onClose={() => setApplyJobTitle(null)}
      />

      {/* Employer Vacancy Submission Modal */}
      {employerModalOpen && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
          aria-label="Post a job vacancy"
        >
          <div
            className="fixed inset-0 bg-foreground/45 backdrop-blur-xs"
            onClick={() => setEmployerModalOpen(false)}
          />
          <div className="relative z-10 max-h-[90vh] w-full max-w-xl overflow-y-auto rounded-2xl border border-border bg-card p-6 shadow-xl">
            <div className="flex items-center justify-between border-b border-border pb-3">
              <h2 className="font-display text-lg font-bold text-foreground">
                Employer Vacancy Submission
              </h2>
              <button
                type="button"
                onClick={() => setEmployerModalOpen(false)}
                className="rounded-md p-1 text-muted-foreground hover:bg-surface"
                aria-label="Close modal"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            {employerSuccess ? (
              <div className="py-8 text-center">
                <CheckCircle2 className="mx-auto h-10 w-10 text-primary" />
                <h3 className="mt-3 font-display text-base font-bold text-foreground">
                  Vacancy Submitted for Verification
                </h3>
                <Button className="mt-5" size="sm" onClick={() => setEmployerModalOpen(false)}>
                  Done
                </Button>
              </div>
            ) : (
              <form
                onSubmit={employerForm.handleSubmit(onPublishJob)}
                className="mt-4 space-y-3.5"
              >
                <div className="grid gap-3 sm:grid-cols-2">
                  <div>
                    <label className="block text-xs font-semibold">Job Title</label>
                    <input
                      {...employerForm.register('title')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold">Company Name</label>
                    <input
                      {...employerForm.register('companyName')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    />
                  </div>
                </div>

                <div className="grid gap-3 sm:grid-cols-3">
                  <div>
                    <label className="block text-xs font-semibold">Location</label>
                    <input
                      {...employerForm.register('location')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold">Work Mode</label>
                    <select
                      {...employerForm.register('workMode')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    >
                      <option value="ON_SITE">On-Site</option>
                      <option value="REMOTE">Remote</option>
                      <option value="HYBRID">Hybrid</option>
                    </select>
                  </div>
                  <div>
                    <label className="block text-xs font-semibold">Experience</label>
                    <input
                      {...employerForm.register('experienceRequired')}
                      placeholder="e.g. 0-2 years"
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    />
                  </div>
                </div>

                <div className="grid gap-3 sm:grid-cols-2">
                  <div>
                    <label className="block text-xs font-semibold">Industry</label>
                    <input
                      {...employerForm.register('industry')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold">
                      Salary Range (Optional)
                    </label>
                    <input
                      {...employerForm.register('salaryRange')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    />
                  </div>
                </div>

                <div>
                  <label className="block text-xs font-semibold">Skills Required</label>
                  <input
                    {...employerForm.register('skillsRequired')}
                    placeholder="Comma-separated skills"
                    className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                  />
                </div>

                {employerError && <p className="text-xs text-destructive">{employerError}</p>}

                <div className="flex justify-end gap-2 pt-2">
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    onClick={() => setEmployerModalOpen(false)}
                  >
                    Cancel
                  </Button>
                  <Button type="submit" size="sm" disabled={publishJob.isPending}>
                    {publishJob.isPending ? 'Submitting...' : 'Submit Vacancy'}
                  </Button>
                </div>
              </form>
            )}
          </div>
        </div>
      )}
    </div>
  )
}
