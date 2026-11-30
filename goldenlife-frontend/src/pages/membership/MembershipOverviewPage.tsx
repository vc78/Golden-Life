import { Link } from 'react-router-dom'
import {
  ArrowRight,
  Award,
  CheckCircle2,
  ClipboardList,
  Crown,
  Gift,
  Share2,
  Users,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useMembershipOverview } from '@/hooks/useMembership'
import { MembershipStatusBadge } from '@/features/membership/components/MembershipStatusBadge'
import {
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'
import { formatCurrency } from '@/utils/format'

export function MembershipOverviewPage() {
  const { data: overview, isLoading, isError, refetch } = useMembershipOverview()

  if (isLoading) {
    return (
      <div className="space-y-6">
        <LoadingGridSkeleton count={4} columnsClass="grid-cols-1 sm:grid-cols-2 lg:grid-cols-4" />
      </div>
    )
  }

  if (isError || !overview) {
    return (
      <div className="space-y-6">
        <div className="rounded-2xl border border-gold-border bg-gradient-to-r from-primary to-primary-hover p-6 text-primary-foreground sm:p-8">
          <div className="inline-flex items-center gap-2 rounded-full bg-gold/20 px-3 py-1 text-xs font-semibold text-gold-soft">
            <Crown className="h-3.5 w-3.5 text-gold" />
            <span>Golden Life Member Portal</span>
          </div>
          <h1 className="mt-3 font-display text-2xl font-bold tracking-tight sm:text-3xl">
            Welcome to Golden Life Membership
          </h1>
          <p className="mt-2 max-w-2xl text-sm text-primary-foreground/85">
            Discover membership plans, six assistance verticals, protected benefit documents, and your referral &amp; reward tracker.
          </p>
          <div className="mt-5 flex flex-wrap gap-3">
            <Link to="/membership/benefits">
              <Button className="bg-gold text-foreground hover:bg-gold-hover">
                Explore Benefits
              </Button>
            </Link>
            <Link to="/membership/status">
              <Button
                variant="outline"
                className="border-white/30 bg-transparent text-primary-foreground hover:bg-white/10"
              >
                View Membership Plans
              </Button>
            </Link>
          </div>
        </div>

        <UnavailableState
          title="Membership Overview Unavailable"
          description="Your live subscription status, Customer ID, Membership ID, service request counts, and referral summary will populate once signed in and connected to the Golden Life membership API."
          onRetry={() => refetch()}
        />
      </div>
    )
  }

  return (
    <div className="space-y-8">
      {/* Welcome & Identity Card */}
      <section className="rounded-2xl border border-gold-border bg-gradient-to-r from-primary to-primary-hover p-6 text-primary-foreground sm:p-8">
        <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-start">
          <div>
            <div className="inline-flex items-center gap-2 rounded-full bg-white/12 px-3 py-1 text-xs font-semibold text-gold-soft">
              <Crown className="h-3.5 w-3.5 text-gold" />
              <span>{overview.planName || 'Golden Life Member'}</span>
            </div>
            <h1 className="mt-3 font-display text-2xl font-bold tracking-tight sm:text-3xl">
              Welcome back{overview.customerName ? `, ${overview.customerName}` : ''}
            </h1>
            <div className="mt-2 flex flex-wrap gap-x-5 gap-y-1 text-xs text-primary-foreground/80">
              {overview.customerId && <span>Customer ID: {overview.customerId}</span>}
              {overview.membershipId && <span>Membership ID: {overview.membershipId}</span>}
              {overview.activatedAt && (
                <span>Activated: {new Date(overview.activatedAt).toLocaleDateString()}</span>
              )}
              {overview.expiresAt && (
                <span>Expires: {new Date(overview.expiresAt).toLocaleDateString()}</span>
              )}
            </div>
          </div>

          <MembershipStatusBadge status={overview.status} />
        </div>
      </section>

      {/* Live Metrics Grid */}
      <section className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div className="rounded-xl border border-border bg-card p-5">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-muted-foreground">
              Available Benefits
            </span>
            <Award className="h-4 w-4 text-primary" />
          </div>
          <p className="mt-3 font-display text-2xl font-bold text-foreground">
            {overview.availableBenefitsCount}
          </p>
          {typeof overview.usedBenefitsCount === 'number' && (
            <p className="mt-1 text-xs text-muted-foreground">
              {overview.usedBenefitsCount} utilized
            </p>
          )}
        </div>

        <div className="rounded-xl border border-border bg-card p-5">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-muted-foreground">
              Pending Requests
            </span>
            <ClipboardList className="h-4 w-4 text-gold" />
          </div>
          <p className="mt-3 font-display text-2xl font-bold text-foreground">
            {overview.pendingServiceRequestsCount}
          </p>
          <p className="mt-1 text-xs text-muted-foreground">
            {overview.completedServiceRequestsCount} completed
          </p>
        </div>

        <div className="rounded-xl border border-border bg-card p-5">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-muted-foreground">
              Referrals
            </span>
            <Users className="h-4 w-4 text-primary" />
          </div>
          <p className="mt-3 font-display text-2xl font-bold text-foreground">
            {overview.totalReferralsCount}
          </p>
          <Link
            to="/membership/referrals"
            className="mt-1 inline-flex items-center gap-1 text-xs font-semibold text-primary hover:underline"
          >
            <span>Track referrals</span>
            <ArrowRight className="h-3 w-3" />
          </Link>
        </div>

        <div className="rounded-xl border border-gold-border bg-gold-soft/60 p-5">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-gold-foreground">
              Approved Rewards
            </span>
            <Gift className="h-4 w-4 text-gold" />
          </div>
          <p className="mt-3 font-display text-2xl font-bold text-foreground">
            {typeof overview.approvedRewardsAmount === 'number'
              ? formatCurrency(
                  overview.approvedRewardsAmount,
                  overview.rewardsCurrency || 'INR',
                )
              : '—'}
          </p>
          <Link
            to="/membership/rewards"
            className="mt-1 inline-flex items-center gap-1 text-xs font-semibold text-gold-foreground hover:underline"
          >
            <span>View transactions</span>
            <ArrowRight className="h-3 w-3" />
          </Link>
        </div>
      </section>

      {/* Quick Actions */}
      <section className="grid gap-4 md:grid-cols-3">
        <Link
          to="/membership/benefits"
          className="group rounded-xl border border-border bg-card p-5 transition-colors hover:border-secondary"
        >
          <CheckCircle2 className="h-5 w-5 text-primary" />
          <h2 className="mt-3 font-display text-base font-bold text-foreground group-hover:text-primary">
            Explore Benefit Categories
          </h2>
          <p className="mt-1 text-xs leading-relaxed text-muted-foreground">
            Review eligibility, terms, protected documents, and assistance workflows.
          </p>
        </Link>

        <Link
          to="/membership/requests"
          className="group rounded-xl border border-border bg-card p-5 transition-colors hover:border-secondary"
        >
          <ClipboardList className="h-5 w-5 text-primary" />
          <h2 className="mt-3 font-display text-base font-bold text-foreground group-hover:text-primary">
            Track Service Requests
          </h2>
          <p className="mt-1 text-xs leading-relaxed text-muted-foreground">
            Follow coordinator assignments, documentation, and partner progress.
          </p>
        </Link>

        <Link
          to="/membership/refer-earn"
          className="group rounded-xl border border-gold-border bg-card p-5 transition-colors hover:border-gold"
        >
          <Share2 className="h-5 w-5 text-gold" />
          <h2 className="mt-3 font-display text-base font-bold text-foreground group-hover:text-primary">
            Refer &amp; Earn
          </h2>
          <p className="mt-1 text-xs leading-relaxed text-muted-foreground">
            Access your unique referral link, sharing tools, and policy terms.
          </p>
        </Link>
      </section>
    </div>
  )
}
