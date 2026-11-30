import { History } from 'lucide-react'
import { useReferrals } from '@/hooks/useMembership'
import { ReferralTrackingTable } from '@/features/membership/components/ReferralTrackingTable'
import {
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'

export function ReferralHistoryPage() {
  const { data: records, isLoading, isError, refetch } = useReferrals()

  return (
    <div className="space-y-6">
      <div className="border-b border-border pb-5">
        <h1 className="flex items-center gap-2 font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          <History className="h-6 w-6 text-primary" />
          <span>Referral History</span>
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Complete chronological record of attributed referrals and lifecycle updates.
        </p>
      </div>

      {isLoading ? (
        <LoadingGridSkeleton count={2} columnsClass="grid-cols-1" />
      ) : isError || !records ? (
        <UnavailableState
          title="Referral History Unavailable"
          description="Detailed referral history will load here once connected to the Golden Life referral service."
          onRetry={() => refetch()}
        />
      ) : (
        <ReferralTrackingTable records={records} />
      )}
    </div>
  )
}
