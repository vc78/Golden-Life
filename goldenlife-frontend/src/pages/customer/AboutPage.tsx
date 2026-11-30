import { Link } from 'react-router-dom'
import {
  Briefcase,
  Building2,
  Crown,
  GraduationCap,
  HeartPulse,
  Leaf,
  Shield,
  ShoppingBag,
  Wallet,
} from 'lucide-react'
import { Button } from '@/components/ui/button'

const pillars = [
  {
    icon: ShoppingBag,
    title: '8 Everyday E-Commerce Categories',
    text: 'Beverages, Fruits, Oils, Pulses, Rice, Snacks & Biscuits, Spices, and Vegetables sourced with transparent pricing and quality checks.',
  },
  {
    icon: Shield,
    title: '6 Verified Assistance Domains',
    text: 'Dedicated discovery and request workflows across Insurance, Real Estate, Education, Healthcare, Small Business Support, and Employment.',
  },
  {
    icon: Crown,
    title: 'GoldenLife Membership',
    text: 'Annual and lifetime membership plans offering curated welcome kits, member benefits, and priority coordinator support.',
  },
]

const assistanceLinks = [
  { label: 'Insurance Assistance', to: '/assistance/insurance', icon: Shield },
  { label: 'Real Estate Assistance', to: '/assistance/real-estate', icon: Building2 },
  { label: 'Education Assistance', to: '/assistance/education', icon: GraduationCap },
  { label: 'Healthcare Assistance', to: '/assistance/healthcare', icon: HeartPulse },
  { label: 'Small Business Support', to: '/assistance/business', icon: Wallet },
  { label: 'Employment Assistance', to: '/assistance/employment', icon: Briefcase },
]

export function AboutPage() {
  return (
    <div className="mx-auto max-w-6xl px-4 py-12 sm:px-6 lg:px-8">
      <div className="border-b border-border pb-8">
        <span className="inline-flex items-center gap-1.5 text-xs font-semibold uppercase tracking-widest text-gold-hover">
          <Leaf className="h-3.5 w-3.5" />
          <span>About GoldenLife</span>
        </span>
        <h1 className="mt-2 font-display text-3xl font-bold tracking-tight text-foreground sm:text-4xl">
          One Trusted Ecosystem for Everyday Living &amp; Life Assistance
        </h1>
        <p className="mt-3 max-w-3xl text-sm leading-relaxed text-muted-foreground sm:text-base">
          GoldenLife brings together quality household essentials, structured membership benefits, and six specialized life-assistance verticals in a single, transparent platform.
        </p>
      </div>

      <div className="mt-10 grid gap-6 md:grid-cols-3">
        {pillars.map((p) => {
          const Icon = p.icon
          return (
            <div key={p.title} className="gl-card-luxury rounded-2xl p-6">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-accent text-primary">
                <Icon className="h-5 w-5" />
              </div>
              <h2 className="mt-4 font-display text-lg font-bold text-foreground">{p.title}</h2>
              <p className="mt-2 text-sm leading-relaxed text-muted-foreground">{p.text}</p>
            </div>
          )
        })}
      </div>

      <div className="mt-12 rounded-2xl border border-border bg-surface p-8">
        <h2 className="font-display text-xl font-bold text-foreground">
          Explore Our Six Assistance Domains
        </h2>
        <div className="mt-5 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {assistanceLinks.map((item) => {
            const Icon = item.icon
            return (
              <Link
                key={item.to}
                to={item.to}
                className="flex items-center gap-3 rounded-xl border border-border bg-card px-4 py-3 text-sm font-semibold text-foreground transition-colors hover:border-primary hover:text-primary"
              >
                <Icon className="h-4 w-4 text-primary" />
                <span>{item.label}</span>
              </Link>
            )
          })}
        </div>

        <div className="mt-8 flex flex-wrap gap-3">
          <Link to="/shop">
            <Button>Browse Marketplace</Button>
          </Link>
          <Link to="/assistance">
            <Button variant="outline">Open Assistance Hub</Button>
          </Link>
          <Link to="/support">
            <Button variant="ghost">Contact Support</Button>
          </Link>
        </div>
      </div>
    </div>
  )
}
