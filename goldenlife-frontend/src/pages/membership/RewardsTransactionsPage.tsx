import { Gift, ShieldCheck } from 'lucide-react'
import { useRewardTransactions } from '@/hooks/useMembership'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'
import { formatCurrency } from '@/utils/format'

export function RewardsTransactionsPage() {
  const { data: transactions, isLoading, isError, refetch } = useRewardTransactions()

  return (
    <div className="space-y-8">
      <div className="border-b border-border pb-5">
        <h1 className="flex items-center gap-2 font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          <Gift className="h-6 w-6 text-gold" />
          <span>Rewards &amp; Transactions</span>
        </h1>
        <p className="mt-1.5 max-w-2xl text-sm text-muted-foreground">
          Track reward verification, compliance review, authorized approval, finance processing, and settlement status.
        </p>
      </div>

      {isLoading ? (
        <LoadingGridSkeleton count={2} columnsClass="grid-cols-1" />
      ) : isError || !transactions ? (
        <UnavailableState
          title="Reward Transactions Unavailable"
          description="Reward calculations, approval stages, and finance settlement transactions will load here once connected to /api/rewards/transactions."
          onRetry={() => refetch()}
        />
      ) : transactions.length === 0 ? (
        <EmptyState
          title="No Reward Transactions"
          description="Approved and settled referral rewards will appear here."
        />
      ) : (
        <div className="overflow-x-auto rounded-xl border border-border bg-card">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-border bg-surface text-[11px] uppercase tracking-wider text-muted-foreground">
              <tr>
                <th className="px-4 py-3">Transaction Ref</th>
                <th className="px-4 py-3">Referral Ref</th>
                <th className="px-4 py-3">Amount</th>
                <th className="px-4 py-3">Lifecycle Status</th>
                <th className="px-4 py-3">Updated</th>
                <th className="px-4 py-3">Notes</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border text-xs">
              {transactions.map((tx) => (
                <tr key={tx.id}>
                  <td className="px-4 py-3 font-semibold text-foreground">{tx.reference}</td>
                  <td className="px-4 py-3 text-muted-foreground">
                    {tx.referralReference || '—'}
                  </td>
                  <td className="px-4 py-3 font-bold text-foreground">
                    {formatCurrency(tx.amount, tx.currency)}
                  </td>
                  <td className="px-4 py-3">
                    <span className="inline-block rounded-full border border-gold-border bg-gold-soft px-2.5 py-0.5 text-[10px] font-semibold text-gold-foreground">
                      {tx.status.replace(/_/g, ' ')}
                    </span>
                  </td>
                  <td className="px-4 py-3 text-muted-foreground">
                    {new Date(tx.updatedAt).toLocaleDateString()}
                  </td>
                  <td className="px-4 py-3 text-muted-foreground">{tx.notes || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <div className="flex items-start gap-2.5 rounded-xl border border-border bg-surface p-4 text-xs text-muted-foreground">
        <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-primary" />
        <span>
          Rewards are calculated strictly by backend business policy and require authorized approval and finance reconciliation before settlement.
        </span>
      </div>
    </div>
  )
}
