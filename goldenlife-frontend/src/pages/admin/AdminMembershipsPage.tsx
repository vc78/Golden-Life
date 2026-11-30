import { useMemo, useState } from 'react'
import { Crown, Download, Search } from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  hasModulePermission,
  useEnterpriseMemberships,
  useMyAdminProfile,
} from '@/hooks/useAdminEnterprise'
import { formatCurrency } from '@/utils/format'
import { exportToCsv } from '@/utils/exportEngine'

export function AdminMembershipsPage() {
  const { data: profile } = useMyAdminProfile()
  const { data: memberships, isLoading } = useEnterpriseMemberships()
  const [q, setQ] = useState('')
  const [statusFilter, setStatusFilter] = useState('')

  const canExport = profile?.superAdmin || hasModulePermission(profile, 'MEMBERSHIPS', 'export')

  const filtered = useMemo(() => {
    const query = q.trim().toLowerCase()
    return (memberships ?? []).filter((m) => {
      const matchQuery =
        !query ||
        String(m.memberName ?? '').toLowerCase().includes(query) ||
        String(m.email ?? '').toLowerCase().includes(query) ||
        String(m.membershipNumber ?? '').toLowerCase().includes(query) ||
        String(m.referralCode ?? '').toLowerCase().includes(query)
      const matchStatus = !statusFilter || String(m.status) === statusFilter
      return matchQuery && matchStatus
    })
  }, [memberships, q, statusFilter])

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-start justify-between gap-4 border-b border-border pb-4">
        <div>
          <h1 className="font-display text-2xl font-bold tracking-tight text-foreground">
            Memberships &amp; Referral Tracking
          </h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Track active membership holders, plan revenues, referral codes, and commissions.
          </p>
        </div>

        {canExport && (
          <Button
            size="sm"
            variant="outline"
            onClick={() =>
              exportToCsv(
                'goldenlife-memberships',
                [
                  { header: 'Membership #', accessor: (r) => String(r.membershipNumber ?? '') },
                  { header: 'Member', accessor: (r) => String(r.memberName ?? '') },
                  { header: 'Email', accessor: (r) => String(r.email ?? '') },
                  { header: 'Plan', accessor: (r) => String(r.planName ?? '') },
                  { header: 'Status', accessor: (r) => String(r.status ?? '') },
                  { header: 'Referral Code', accessor: (r) => String(r.referralCode ?? '') },
                ],
                filtered,
              )
            }
          >
            <Download className="mr-1.5 h-3.5 w-3.5" />
            Export CSV
          </Button>
        )}
      </div>

      <div className="flex flex-wrap items-center gap-3">
        <div className="relative min-w-[220px] flex-1">
          <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
          <input
            value={q}
            onChange={(e) => setQ(e.target.value)}
            placeholder="Search member, email, or referral code…"
            className="h-9 w-full rounded-md border border-border bg-card pl-9 pr-3 text-xs"
          />
        </div>
        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          className="h-9 rounded-md border border-border bg-card px-3 text-xs"
        >
          <option value="">All Statuses</option>
          <option value="ACTIVE">ACTIVE</option>
          <option value="EXPIRED">EXPIRED</option>
          <option value="PENDING_PAYMENT">PENDING_PAYMENT</option>
        </select>
      </div>

      {isLoading ? (
        <p className="text-sm text-muted-foreground">Loading memberships…</p>
      ) : filtered.length === 0 ? (
        <div className="rounded-xl border border-border bg-card p-8 text-center text-sm text-muted-foreground">
          <Crown className="mx-auto mb-2 h-6 w-6 text-primary" />
          No membership records match your filter.
        </div>
      ) : (
        <div className="overflow-x-auto rounded-xl border border-border bg-card">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-border bg-surface text-muted-foreground">
              <tr>
                <th className="px-4 py-3 font-semibold">Member</th>
                <th className="px-4 py-3 font-semibold">Plan &amp; Fee</th>
                <th className="px-4 py-3 font-semibold">Validity</th>
                <th className="px-4 py-3 font-semibold">Referral Code</th>
                <th className="px-4 py-3 font-semibold">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border">
              {filtered.map((m) => (
                <tr key={String(m.membershipId)} className="hover:bg-surface/40">
                  <td className="px-4 py-3">
                    <p className="font-semibold">{String(m.memberName ?? '')}</p>
                    <p className="text-[11px] text-muted-foreground">
                      {String(m.email ?? '')} · {String(m.mobileNumber ?? '')}
                    </p>
                  </td>
                  <td className="px-4 py-3">
                    <p className="font-semibold">{String(m.planName ?? '')}</p>
                    <p className="text-[11px] text-primary">
                      {formatCurrency(Number(m.planAmount ?? 0), 'INR')}
                    </p>
                  </td>
                  <td className="px-4 py-3 text-muted-foreground">
                    {String(m.startDate ?? '—')} → {String(m.expiryDate ?? 'Lifetime')}
                  </td>
                  <td className="px-4 py-3 font-mono font-semibold text-primary">
                    {String(m.referralCode ?? '—')}
                  </td>
                  <td className="px-4 py-3">
                    <span className="rounded-full bg-primary/10 px-2 py-0.5 text-[10px] font-semibold text-primary">
                      {String(m.status ?? '')}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
