import { EmptyState } from '@/components/common/StateFeedback'
import type { ReferralRecord } from '@/types/membership'

interface ReferralTrackingTableProps {
  records: ReferralRecord[]
}

export function ReferralTrackingTable({ records }: ReferralTrackingTableProps) {
  if (records.length === 0) {
    return (
      <EmptyState
        title="No Referral Records"
        description="No referrals match the selected status filter."
      />
    )
  }

  return (
    <div className="overflow-x-auto rounded-xl border border-border bg-card">
      <table className="w-full text-left text-sm">
        <thead className="border-b border-border bg-surface text-[11px] uppercase tracking-wider text-muted-foreground">
          <tr>
            <th className="px-4 py-3">Reference</th>
            <th className="px-4 py-3">Referred Customer</th>
            <th className="px-4 py-3">Registration Date</th>
            <th className="px-4 py-3">Registration</th>
            <th className="px-4 py-3">Membership</th>
            <th className="px-4 py-3">Eligible Purchase</th>
            <th className="px-4 py-3">Reward Status</th>
            <th className="px-4 py-3">Last Update</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-border text-xs">
          {records.map((row) => (
            <tr key={row.id} className="hover:bg-surface/50">
              <td className="px-4 py-3 font-semibold text-foreground">
                {row.referralReference}
              </td>
              <td className="px-4 py-3 text-foreground">{row.referredDisplayName}</td>
              <td className="px-4 py-3 text-muted-foreground">
                {row.registrationDate
                  ? new Date(row.registrationDate).toLocaleDateString()
                  : '—'}
              </td>
              <td className="px-4 py-3 text-foreground">{row.registrationStatus}</td>
              <td className="px-4 py-3 text-foreground">{row.membershipStatus}</td>
              <td className="px-4 py-3 text-foreground">{row.eligiblePurchaseStatus}</td>
              <td className="px-4 py-3">
                <span className="inline-block rounded-full border border-gold-border bg-gold-soft px-2.5 py-0.5 text-[10px] font-semibold text-gold-foreground">
                  {row.rewardStatus.replace(/_/g, ' ')}
                </span>
              </td>
              <td className="px-4 py-3 text-muted-foreground">
                {new Date(row.lastStatusUpdate).toLocaleDateString()}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
