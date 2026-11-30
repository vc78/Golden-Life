import { useState } from 'react'
import { ShieldCheck } from 'lucide-react'
import { useReferrals, useReferralSummary } from '@/hooks/useMembership'
import { ReferralTrackingTable } from '@/features/membership/components/ReferralTrackingTable'
import {
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'
import type { ReferralLifecycleStatus } from '@/types/membership'

const referralFilterOptions: Array<{
  label: string
  value: ReferralLifecycleStatus | 'ALL'
}> = [
  { label: 'All Referrals', value: 'ALL' },
  { label: 'Invited / Attributed', value: 'ATTRIBUTED' },
  { label: 'Registered', value: 'REGISTERED' },
  { label: 'Membership Active', value: 'MEMBERSHIP_ACTIVATED' },
  { label: 'Purchase Completed', value: 'PURCHASE_COMPLETED' },
  { label: 'Under Verification', value: 'VERIFICATION_PENDING' },
  { label: 'Reward Approved', value: 'APPROVED' },
  { label: 'Reward Paid', value: 'PAID' },
  { label: 'Held', value: 'HELD' },
  { label: 'Rejected', value: 'REJECTED' },
]

export function ReferralDashboardPage() {
  const [selectedFilter, setSelectedFilter] = useState<ReferralLifecycleStatus | 'ALL'>('ALL')

  const { data: summary } = useReferralSummary()
  const {
    data: records,
    isLoading,
    isError,
    refetch,
  } = useReferrals(selectedFilter === 'ALL' ? undefined : selectedFilter)

  const metrics = summary
    ? [
        { label: 'Total Referrals', value: summary.totalReferrals },
        ...(typeof summary.linkVisits === 'number'
          ? [{ label: 'Link Visits', value: summary.linkVisits }]
          : []),
        { label: 'Registrations', value: summary.registrationsCompleted },
        { label: 'Memberships Active', value: summary.membershipActivations },
        { label: 'Qualified Purchases', value: summary.qualifiedPurchases },
        { label: 'Pending Verification', value: summary.pendingVerification },
        { label: 'Approved Rewards', value: summary.approvedRewardsCount },
        { label: 'Paid Rewards', value: summary.paidRewardsCount },
        { label: 'Held / Rejected', value: summary.heldOrRejectedCount },
      ]
    : []

  return (
    <div className="space-y-8">
      <div className="border-b border-border pb-5">
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          Referral Dashboard
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Privacy-safe visibility into referral progress, membership activations, and reward verification stages.
        </p>
      </div>

      {metrics.length > 0 && (
        <section className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-5">
          {metrics.map((m) => (
            <div key={m.label} className="rounded-xl border border-border bg-card p-4">
              <span className="text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                {m.label}
              </span>
              <p className="mt-2 font-display text-2xl font-bold text-foreground">
                {m.value}
              </p>
            </div>
          ))}
        </section>
      )}

      {/* Filter Pills */}
      <div className="flex flex-wrap gap-2">
        {referralFilterOptions.map((opt) => (
          <button
            key={opt.value}
            type="button"
            onClick={() => setSelectedFilter(opt.value)}
            className={`rounded-full border px-3 py-1.5 text-xs font-medium transition-colors ${
              selectedFilter === opt.value
                ? 'border-primary bg-primary text-primary-foreground'
                : 'border-border bg-card text-muted-foreground hover:bg-surface hover:text-foreground'
            }`}
          >
            {opt.label}
          </button>
        ))}
      </div>

      {/* Tracking Table */}
      {isLoading ? (
        <LoadingGridSkeleton count={2} columnsClass="grid-cols-1" />
      ) : isError || !records ? (
        <UnavailableState
          title="Referral Tracking Unavailable"
          description="Your referral progress table and verification statuses will load here once connected to /api/referrals/tracking."
          onRetry={() => refetch()}
        />
      ) : (
        <ReferralTrackingTable records={records} />
      )}

      <div className="flex items-center gap-2 text-xs text-muted-foreground">
        <ShieldCheck className="h-4 w-4 text-primary" />
        <span>
          Referred customer contact, address, and private order details are protected and never exposed.
        </span>
      </div>
    </div>
  )
}
