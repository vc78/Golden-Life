import { Link } from 'react-router-dom'
import {
  ArrowRight,
  Briefcase,
  Building2,
  GraduationCap,
  HeartPulse,
  Shield,
  Wallet,
} from 'lucide-react'
import { useServiceCategories } from '@/hooks/useMembership'

const defaultServiceVisuals = [
  {
    slug: 'insurance-support',
    name: 'Insurance Support',
    description: 'Guided assistance for household and personal insurance inquiries.',
    icon: Shield,
  },
  {
    slug: 'real-estate-ventures',
    name: 'Real Estate Ventures',
    description: 'Property and venture support coordinated through verified partners.',
    icon: Building2,
  },
  {
    slug: 'education-assistance',
    name: 'Education Assistance',
    description: 'Academic guidance and member education support workflows.',
    icon: GraduationCap,
  },
  {
    slug: 'healthcare-support',
    name: 'Healthcare Support',
    description: 'Coordinated healthcare assistance and service requests.',
    icon: HeartPulse,
  },
  {
    slug: 'small-business-financial-support',
    name: 'Small Business Financial Support',
    description: 'Structured financial assistance requests for small enterprises.',
    icon: Wallet,
  },
  {
    slug: 'job-assistance',
    name: 'Job Assistance',
    description: 'Career and placement support services for active members.',
    icon: Briefcase,
  },
]

const iconBySlug = new Map(defaultServiceVisuals.map((s) => [s.slug, s.icon]))

export function ServicesPage() {
  const { data: backendServices } = useServiceCategories()

  const servicesToShow =
    backendServices && backendServices.length > 0
      ? backendServices.filter((s) => s.active)
      : defaultServiceVisuals

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8 lg:py-12">
      <div className="border-b border-border pb-6">
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          Golden Life Member Services
        </h1>
        <p className="mt-2 max-w-2xl text-sm text-muted-foreground">
          Explore all six Golden Life service categories, check eligibility, submit requests, and track partner progress.
        </p>
      </div>

      <div className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
        {servicesToShow.map((service) => {
          const Icon = iconBySlug.get(service.slug) ?? Shield
          return (
            <Link
              key={service.slug}
              to={`/services/${service.slug}`}
              className="group flex flex-col justify-between rounded-xl border border-border bg-card p-6 transition-colors hover:border-secondary"
            >
              <div>
                <div className="flex h-11 w-11 items-center justify-center rounded-lg bg-accent text-primary">
                  <Icon className="h-5 w-5" />
                </div>
                <h2 className="mt-4 font-display text-lg font-bold text-foreground group-hover:text-primary">
                  {service.name}
                </h2>
                <p className="mt-2 text-sm leading-relaxed text-muted-foreground">
                  {service.description}
                </p>
              </div>

              <span className="mt-5 inline-flex items-center gap-1.5 text-xs font-semibold text-primary">
                <span>Open Service Workflow</span>
                <ArrowRight className="h-3.5 w-3.5 transition-transform group-hover:translate-x-0.5" />
              </span>
            </Link>
          )
        })}
      </div>
    </div>
  )
}
