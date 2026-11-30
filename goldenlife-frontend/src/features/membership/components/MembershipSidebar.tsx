import { useState } from 'react'
import { Link, NavLink } from 'react-router-dom'
import {
  Award,
  Briefcase,
  Building2,
  ChevronDown,
  ChevronRight,
  ClipboardList,
  Crown,
  FileText,
  Gift,
  GraduationCap,
  HeartPulse,
  HelpCircle,
  History,
  LayoutDashboard,
  Share2,
  Shield,
  Store,
  User,
  Users,
  Wallet,
  X,
} from 'lucide-react'
import { cn } from '@/lib/utils'
import { GoldenLifeLogo } from '@/components/common/GoldenLifeLogo'
import { useBenefitCategories } from '@/hooks/useMembership'
import type { BenefitCategory } from '@/types/membership'

const fallbackBenefitNav: Pick<BenefitCategory, 'slug' | 'name' | 'iconKey'>[] = [
  { slug: 'insurance-assistance', name: 'Insurance Assistance', iconKey: 'shield' },
  { slug: 'real-estate-assistance', name: 'Real Estate Assistance', iconKey: 'building' },
  { slug: 'education-assistance', name: 'Education Assistance', iconKey: 'graduation' },
  { slug: 'healthcare-assistance', name: 'Healthcare Assistance', iconKey: 'heart' },
  { slug: 'small-business-support', name: 'Small Business Support', iconKey: 'wallet' },
  { slug: 'employment-assistance', name: 'Employment Assistance', iconKey: 'briefcase' },
]

function getBenefitIcon(slug: string, iconKey?: string) {
  const key = (iconKey || slug).toLowerCase()
  if (key.includes('insurance') || key.includes('shield')) return Shield
  if (key.includes('real') || key.includes('building')) return Building2
  if (key.includes('education') || key.includes('graduation')) return GraduationCap
  if (key.includes('health') || key.includes('heart')) return HeartPulse
  if (key.includes('business') || key.includes('wallet')) return Wallet
  if (key.includes('employ') || key.includes('job') || key.includes('briefcase')) return Briefcase
  return Award
}

interface MembershipSidebarProps {
  onNavigate?: () => void
  onCloseMobile?: () => void
}

export function MembershipSidebar({ onNavigate, onCloseMobile }: MembershipSidebarProps) {
  const { data: backendBenefits } = useBenefitCategories()
  const [benefitsExpanded, setBenefitsExpanded] = useState(true)
  const [referralsExpanded, setReferralsExpanded] = useState(true)

  const benefitLinks =
    backendBenefits && backendBenefits.length > 0 ? backendBenefits : fallbackBenefitNav

  const linkClass = ({ isActive }: { isActive: boolean }) =>
    cn(
      'flex items-center gap-2.5 rounded-lg px-3 py-2 text-sm font-medium transition-colors',
      isActive
        ? 'bg-primary text-primary-foreground shadow-xs'
        : 'text-foreground/80 hover:bg-surface hover:text-primary',
    )

  return (
    <div className="flex h-full flex-col bg-card">
      {/* Brand Header */}
      <div className="flex h-16 items-center justify-between border-b border-border px-4">
        <div className="flex items-center gap-2" onClick={onNavigate}>
          <GoldenLifeLogo to="/membership" size="sm" />
        </div>

        {onCloseMobile && (
          <button
            type="button"
            onClick={onCloseMobile}
            aria-label="Close membership menu"
            className="rounded-md p-1.5 text-muted-foreground hover:bg-surface lg:hidden"
          >
            <X className="h-5 w-5" />
          </button>
        )}
      </div>

      {/* Scrollable 17-Item Navigation */}
      <nav className="flex-1 space-y-5 overflow-y-auto px-3 py-4" aria-label="Membership navigation">
        {/* Core Membership */}
        <div className="space-y-1">
          <p className="px-3 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
            Membership
          </p>
          <NavLink to="/membership" end className={linkClass} onClick={onNavigate}>
            <LayoutDashboard className="h-4 w-4 shrink-0" />
            <span>Overview</span>
          </NavLink>
          <NavLink to="/membership/status" className={linkClass} onClick={onNavigate}>
            <Crown className="h-4 w-4 shrink-0" />
            <span>Membership Status</span>
          </NavLink>
          <NavLink to="/membership/benefits" end className={linkClass} onClick={onNavigate}>
            <Award className="h-4 w-4 shrink-0" />
            <span>Membership Benefits</span>
          </NavLink>
        </div>

        {/* Expandable Benefit Categories */}
        <div className="space-y-1 border-t border-border pt-3">
          <button
            type="button"
            onClick={() => setBenefitsExpanded((prev) => !prev)}
            className="flex w-full items-center justify-between px-3 py-1 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground hover:text-foreground"
          >
            <span>Benefit Assistance</span>
            {benefitsExpanded ? (
              <ChevronDown className="h-3.5 w-3.5" />
            ) : (
              <ChevronRight className="h-3.5 w-3.5" />
            )}
          </button>

          {benefitsExpanded && (
            <div className="space-y-1">
              {benefitLinks.map((benefit) => {
                const Icon = getBenefitIcon(benefit.slug, benefit.iconKey)
                return (
                  <NavLink
                    key={benefit.slug}
                    to={`/membership/benefits/${benefit.slug}`}
                    className={linkClass}
                    onClick={onNavigate}
                  >
                    <Icon className="h-4 w-4 shrink-0" />
                    <span className="truncate">{benefit.name}</span>
                  </NavLink>
                )
              })}
            </div>
          )}
        </div>

        {/* Requests & Documents */}
        <div className="space-y-1 border-t border-border pt-3">
          <p className="px-3 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
            Requests &amp; Files
          </p>
          <NavLink to="/membership/requests" className={linkClass} onClick={onNavigate}>
            <ClipboardList className="h-4 w-4 shrink-0" />
            <span>My Service Requests</span>
          </NavLink>
          <NavLink to="/membership/documents" className={linkClass} onClick={onNavigate}>
            <FileText className="h-4 w-4 shrink-0" />
            <span>My Documents</span>
          </NavLink>
        </div>

        {/* Expandable Referrals & Rewards */}
        <div className="space-y-1 border-t border-border pt-3">
          <button
            type="button"
            onClick={() => setReferralsExpanded((prev) => !prev)}
            className="flex w-full items-center justify-between px-3 py-1 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground hover:text-foreground"
          >
            <span>Referrals &amp; Rewards</span>
            {referralsExpanded ? (
              <ChevronDown className="h-3.5 w-3.5" />
            ) : (
              <ChevronRight className="h-3.5 w-3.5" />
            )}
          </button>

          {referralsExpanded && (
            <div className="space-y-1">
              <NavLink to="/membership/refer-earn" className={linkClass} onClick={onNavigate}>
                <Share2 className="h-4 w-4 shrink-0" />
                <span>Refer &amp; Earn</span>
              </NavLink>
              <NavLink to="/membership/referrals" className={linkClass} onClick={onNavigate}>
                <Users className="h-4 w-4 shrink-0" />
                <span>Referral Dashboard</span>
              </NavLink>
              <NavLink to="/membership/referral-history" className={linkClass} onClick={onNavigate}>
                <History className="h-4 w-4 shrink-0" />
                <span>Referral History</span>
              </NavLink>
              <NavLink to="/membership/rewards" className={linkClass} onClick={onNavigate}>
                <Gift className="h-4 w-4 shrink-0" />
                <span>Rewards &amp; Transactions</span>
              </NavLink>
            </div>
          )}
        </div>

        {/* Account & Support */}
        <div className="space-y-1 border-t border-border pt-3">
          <p className="px-3 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
            Account
          </p>
          <NavLink to="/membership/profile" className={linkClass} onClick={onNavigate}>
            <User className="h-4 w-4 shrink-0" />
            <span>My Profile</span>
          </NavLink>
          <NavLink to="/membership/support" className={linkClass} onClick={onNavigate}>
            <HelpCircle className="h-4 w-4 shrink-0" />
            <span>Help &amp; Support</span>
          </NavLink>
        </div>
      </nav>

      {/* Storefront Return Link */}
      <div className="border-t border-border p-3">
        <Link
          to="/shop"
          onClick={onNavigate}
          className="flex items-center gap-2.5 rounded-lg border border-gold-border bg-gold-soft px-3 py-2 text-xs font-semibold text-gold-foreground transition-colors hover:bg-gold/15"
        >
          <Store className="h-4 w-4 text-gold" />
          <span>Back to Golden Life Store</span>
        </Link>
      </div>
    </div>
  )
}
