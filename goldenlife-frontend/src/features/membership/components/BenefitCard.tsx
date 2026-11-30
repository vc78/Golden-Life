import { Link } from 'react-router-dom'
import {
  ArrowRight,
  Award,
  Briefcase,
  Building2,
  GraduationCap,
  HeartPulse,
  Shield,
  Wallet,
} from 'lucide-react'
import type { BenefitCategory } from '@/types/membership'

function BenefitIcon({ slug, iconKey }: { slug: string; iconKey?: string }) {
  const key = (iconKey || slug).toLowerCase()
  if (key.includes('insurance') || key.includes('shield')) return <Shield className="h-5 w-5" />
  if (key.includes('real') || key.includes('building')) return <Building2 className="h-5 w-5" />
  if (key.includes('education') || key.includes('graduation'))
    return <GraduationCap className="h-5 w-5" />
  if (key.includes('health') || key.includes('heart')) return <HeartPulse className="h-5 w-5" />
  if (key.includes('business') || key.includes('wallet')) return <Wallet className="h-5 w-5" />
  if (key.includes('employ') || key.includes('job') || key.includes('briefcase'))
    return <Briefcase className="h-5 w-5" />
  return <Award className="h-5 w-5" />
}

interface BenefitCardProps {
  benefit: Pick<BenefitCategory, 'slug' | 'name' | 'shortDescription' | 'iconKey' | 'configured'>
}

export function BenefitCard({ benefit }: BenefitCardProps) {
  return (
    <Link
      to={`/membership/benefits/${benefit.slug}`}
      className="group flex flex-col justify-between rounded-xl border border-border bg-card p-6 transition-colors hover:border-secondary"
    >
      <div>
        <div className="flex items-start justify-between gap-2">
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-accent text-primary">
            <BenefitIcon slug={benefit.slug} iconKey={benefit.iconKey} />
          </div>
          {!benefit.configured && (
            <span className="rounded-full border border-gold-border bg-gold-soft px-2.5 py-0.5 text-[10px] font-semibold text-gold-foreground">
              Configuration Pending
            </span>
          )}
        </div>

        <h2 className="mt-4 font-display text-lg font-bold text-foreground group-hover:text-primary">
          {benefit.name}
        </h2>
        <p className="mt-2 text-sm leading-relaxed text-muted-foreground">
          {benefit.shortDescription}
        </p>
      </div>

      <span className="mt-5 inline-flex items-center gap-1.5 text-xs font-semibold text-primary">
        <span>View Benefit &amp; Eligibility</span>
        <ArrowRight className="h-3.5 w-3.5 transition-transform group-hover:translate-x-0.5" />
      </span>
    </Link>
  )
}
