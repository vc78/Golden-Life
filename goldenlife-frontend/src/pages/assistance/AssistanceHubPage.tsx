import { Link } from 'react-router-dom'
import {
  ArrowRight,
  Briefcase,
  Building2,
  ClipboardList,
  GraduationCap,
  HeartPulse,
  Shield,
  Sparkles,
  Wallet,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import { UniversalSearch } from '@/features/assistance/components/UniversalSearch'
import { LocationSelector } from '@/features/assistance/components/LocationSelector'
import { DataSourceBadge } from '@/features/assistance/components/DataSourceBadge'
import { useAssistanceHighlights, useUserLocation } from '@/hooks/useAssistance'

const assistanceDomains = [
  {
    slug: 'insurance',
    title: 'Insurance Assistance',
    description:
      'Compare Health, Life, Vehicle, Home, Business & Travel plans, request advisor callbacks, and track claims.',
    icon: Shield,
    to: '/assistance/insurance',
    accent: 'from-primary/10 to-accent',
  },
  {
    slug: 'real-estate',
    title: 'Real Estate Assistance',
    description:
      'Discover residential plots, houses, apartments, commercial buildings & rentals with interactive map search.',
    icon: Building2,
    to: '/assistance/real-estate',
    accent: 'from-gold-soft to-surface',
  },
  {
    slug: 'education',
    title: 'Education Assistance',
    description:
      'Find scholarships, government schemes, college admissions, courses, exams, and study abroad portals.',
    icon: GraduationCap,
    to: '/assistance/education',
    accent: 'from-accent to-surface',
  },
  {
    slug: 'healthcare',
    title: 'Healthcare Assistance',
    description:
      'Locate nearby hospitals, clinics, specialists, diagnostic labs, pharmacies, and emergency contacts.',
    icon: HeartPulse,
    to: '/assistance/healthcare',
    accent: 'from-primary/10 to-surface',
  },
  {
    slug: 'business',
    title: 'Small Business Support',
    description:
      'Explore MSME schemes, business loans, startup grants, GST registration, and consultant directories.',
    icon: Wallet,
    to: '/assistance/business',
    accent: 'from-gold-soft to-accent/40',
  },
  {
    slug: 'employment',
    title: 'Employment Assistance',
    description:
      'Search verified full-time, part-time, remote, government & fresher openings, or publish employer vacancies.',
    icon: Briefcase,
    to: '/assistance/employment',
    accent: 'from-accent to-gold-soft/50',
  },
]

export function AssistanceHubPage() {
  const { location, setLocation } = useUserLocation()
  const { data: highlights } = useAssistanceHighlights(location?.city)

  return (
    <div className="bg-background">
      {/* Main Hero Section */}
      <section className="gl-hero-mesh border-b border-border py-14 sm:py-20">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="max-w-3xl">
            <span className="inline-flex items-center gap-2 rounded-full border border-gold-border bg-gold-soft px-3.5 py-1 text-xs font-semibold text-gold-foreground">
              <Sparkles className="h-3.5 w-3.5 text-gold" />
              <span>GoldenLife Smart Benefit Assistance Hub</span>
            </span>

            <h1 className="gl-hero-title mt-5 font-display font-bold tracking-tight text-foreground">
              Your Needs. Our Assistance.{' '}
              <span className="text-primary">One GoldenLife.</span>
            </h1>

            <div className="gl-gold-divider mt-5" />

            <p className="mt-5 text-base leading-relaxed text-muted-foreground sm:text-lg">
              Discover trusted opportunities, explore essential services, and find the right assistance for every stage of life.
            </p>

            <div className="mt-7 flex flex-wrap items-center gap-3">
              <a href="#assistance-domains">
                <Button size="lg" className="gap-2 rounded-xl px-6">
                  <span>Explore Assistance</span>
                  <ArrowRight className="h-4 w-4" />
                </Button>
              </a>
              <Link to="/assistance/real-estate">
                <Button
                  variant="outline"
                  size="lg"
                  className="rounded-xl border-gold-border bg-card px-6 hover:bg-gold-soft"
                >
                  Find Services Near Me
                </Button>
              </Link>
              <Link to="/assistance/my-requests">
                <Button variant="ghost" size="lg" className="gap-2 rounded-xl">
                  <ClipboardList className="h-4 w-4 text-primary" />
                  <span>My Assistance</span>
                </Button>
              </Link>
            </div>
          </div>

          {/* Universal Search & Location Bar */}
          <div className="mt-10 flex flex-col gap-3 rounded-2xl border border-gold-border/70 bg-card p-3 shadow-sm sm:flex-row sm:items-center">
            <UniversalSearch city={location?.city} />
            <LocationSelector location={location} onChange={setLocation} />
          </div>
        </div>
      </section>

      {/* Six Interactive Assistance Platforms */}
      <section id="assistance-domains" className="mx-auto max-w-7xl px-4 py-14 sm:px-6 lg:px-8 lg:py-16">
        <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
          <div>
            <span className="text-xs font-semibold uppercase tracking-widest text-gold-hover">
              Six Specialized Platforms
            </span>
            <h2 className="mt-1.5 font-display text-3xl font-bold tracking-tight text-foreground">
              Assistance Categories
            </h2>
          </div>
        </div>

        <div className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {assistanceDomains.map((domain) => {
            const Icon = domain.icon
            return (
              <Link
                key={domain.slug}
                to={domain.to}
                className="gl-card-luxury group flex flex-col justify-between overflow-hidden rounded-2xl"
              >
                <div className={`bg-gradient-to-br ${domain.accent} p-6 pb-5`}>
                  <div className="flex h-12 w-12 items-center justify-center rounded-xl border border-gold-border/60 bg-card text-primary shadow-2xs">
                    <Icon className="h-6 w-6" />
                  </div>
                  <h3 className="mt-4 font-display text-xl font-bold text-foreground group-hover:text-primary">
                    {domain.title}
                  </h3>
                </div>

                <div className="flex flex-1 flex-col justify-between p-6 pt-4">
                  <p className="text-sm leading-relaxed text-muted-foreground">
                    {domain.description}
                  </p>
                  <span className="mt-5 inline-flex items-center gap-1.5 text-xs font-semibold text-primary">
                    <span>Explore Now</span>
                    <ArrowRight className="h-3.5 w-3.5 transition-transform group-hover:translate-x-0.5" />
                  </span>
                </div>
              </Link>
            )
          })}
        </div>
      </section>

      {/* Dynamic Dashboard Highlights (shown only when actual backend data is available) */}
      {highlights && (
        <section className="border-t border-border bg-surface/60 py-14">
          <div className="mx-auto max-w-7xl space-y-10 px-4 sm:px-6 lg:px-8">
            {highlights.featuredProperties.length > 0 && (
              <div>
                <div className="flex items-center justify-between">
                  <h2 className="font-display text-2xl font-bold text-foreground">
                    Featured Properties
                  </h2>
                  <Link
                    to="/assistance/real-estate"
                    className="text-xs font-semibold text-primary hover:underline"
                  >
                    View All
                  </Link>
                </div>
                <div className="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                  {highlights.featuredProperties.map((prop) => (
                    <Link
                      key={prop.id}
                      to={`/assistance/real-estate/${prop.id}`}
                      className="rounded-xl border border-border bg-card p-4"
                    >
                      <div className="flex items-center justify-between">
                        <span className="text-xs font-semibold text-primary">
                          {prop.propertyType}
                        </span>
                        <DataSourceBadge status={prop.sourceStatus} />
                      </div>
                      <h3 className="mt-2 font-display text-base font-bold text-foreground">
                        {prop.title}
                      </h3>
                      <p className="mt-1 text-xs text-muted-foreground">{prop.location}</p>
                    </Link>
                  ))}
                </div>
              </div>
            )}

            {highlights.latestJobs.length > 0 && (
              <div>
                <div className="flex items-center justify-between">
                  <h2 className="font-display text-2xl font-bold text-foreground">
                    Latest Job Opportunities
                  </h2>
                  <Link
                    to="/assistance/employment"
                    className="text-xs font-semibold text-primary hover:underline"
                  >
                    View All
                  </Link>
                </div>
                <div className="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                  {highlights.latestJobs.map((job) => (
                    <div key={job.id} className="rounded-xl border border-border bg-card p-4">
                      <DataSourceBadge status={job.sourceStatus} />
                      <h3 className="mt-2 font-display text-base font-bold text-foreground">
                        {job.title}
                      </h3>
                      <p className="text-xs text-muted-foreground">
                        {job.companyName} · {job.location}
                      </p>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>
        </section>
      )}
    </div>
  )
}
