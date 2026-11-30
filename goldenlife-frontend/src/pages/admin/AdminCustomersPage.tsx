import { useMemo, useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Download, Eye, Search, UserCheck, UserX, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { apiClient } from '@/services/api/client'
import { adminEnterpriseService } from '@/services/admin/adminEnterpriseService'
import { hasModulePermission, useMyAdminProfile } from '@/hooks/useAdminEnterprise'
import { formatCurrency } from '@/utils/format'
import { exportToCsv } from '@/utils/exportEngine'

interface AdminCustomerRow {
  id: string
  fullName: string
  email: string
  mobileNumber: string
  status: string
}

export function AdminCustomersPage() {
  const qc = useQueryClient()
  const { data: profile } = useMyAdminProfile()
  const canEdit = hasModulePermission(profile, 'CUSTOMERS', 'edit')
  const canExport = profile?.superAdmin || hasModulePermission(profile, 'CUSTOMERS', 'export')

  const [q, setQ] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [selectedProfile, setSelectedProfile] = useState<Record<string, unknown> | null>(null)

  const { data: customers, isLoading } = useQuery({
    queryKey: ['admin', 'customers'],
    queryFn: async () => {
      const { data } = await apiClient.get<AdminCustomerRow[]>('/api/admin/customers')
      return data
    },
  })

  const filtered = useMemo(() => {
    const query = q.trim().toLowerCase()
    return (customers ?? []).filter((c) => {
      const matchQuery =
        !query ||
        c.fullName.toLowerCase().includes(query) ||
        (c.email || '').toLowerCase().includes(query) ||
        (c.mobileNumber || '').includes(query)
      const matchStatus = !statusFilter || c.status === statusFilter
      return matchQuery && matchStatus
    })
  }, [customers, q, statusFilter])

  const openProfile = async (id: string) => {
    const data = await adminEnterpriseService.getCustomerProfile(id)
    setSelectedProfile(data)
  }

  const toggleStatus = async (c: AdminCustomerRow) => {
    await adminEnterpriseService.toggleCustomerStatus(c.id, c.status !== 'ACTIVE')
    void qc.invalidateQueries({ queryKey: ['admin', 'customers'] })
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-start justify-between gap-4 border-b border-border pb-4">
        <div>
          <h1 className="font-display text-2xl font-bold tracking-tight text-foreground">
            Customers Directory
          </h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Search customers, inspect order &amp; membership history, and manage account status.
          </p>
        </div>

        {canExport && (
          <Button
            size="sm"
            variant="outline"
            onClick={() =>
              exportToCsv(
                'goldenlife-customers',
                [
                  { header: 'ID', accessor: (r: AdminCustomerRow) => r.id },
                  { header: 'Name', accessor: (r: AdminCustomerRow) => r.fullName },
                  { header: 'Email', accessor: (r: AdminCustomerRow) => r.email },
                  { header: 'Mobile', accessor: (r: AdminCustomerRow) => r.mobileNumber },
                  { header: 'Status', accessor: (r: AdminCustomerRow) => r.status },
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
            placeholder="Search by name, email, or mobile…"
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
          <option value="INACTIVE">INACTIVE</option>
        </select>
      </div>

      {isLoading ? (
        <p className="text-sm text-muted-foreground">Loading customers...</p>
      ) : filtered.length === 0 ? (
        <div className="rounded-lg border border-border bg-card p-6 text-sm text-muted-foreground">
          No customers match your filter.
        </div>
      ) : (
        <div className="overflow-x-auto rounded-lg border border-border bg-card">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-border bg-surface text-xs uppercase text-muted-foreground">
              <tr>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Email</th>
                <th className="px-4 py-3">Mobile</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border">
              {filtered.map((c) => (
                <tr key={c.id} className="hover:bg-surface/40">
                  <td className="px-4 py-3 font-semibold">{c.fullName}</td>
                  <td className="px-4 py-3">{c.email}</td>
                  <td className="px-4 py-3">{c.mobileNumber}</td>
                  <td className="px-4 py-3">
                    <span
                      className={`rounded-full px-2 py-0.5 text-xs font-semibold ${
                        c.status === 'ACTIVE'
                          ? 'bg-primary/10 text-primary'
                          : 'bg-destructive/15 text-destructive'
                      }`}
                    >
                      {c.status}
                    </span>
                  </td>
                  <td className="px-4 py-3 text-right">
                    <div className="inline-flex gap-1.5">
                      <Button size="sm" variant="outline" onClick={() => openProfile(c.id)}>
                        <Eye className="mr-1 h-3.5 w-3.5" />
                        Profile
                      </Button>
                      {canEdit && (
                        <Button size="sm" variant="outline" onClick={() => toggleStatus(c)}>
                          {c.status === 'ACTIVE' ? (
                            <UserX className="h-3.5 w-3.5 text-destructive" />
                          ) : (
                            <UserCheck className="h-3.5 w-3.5 text-primary" />
                          )}
                        </Button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selectedProfile && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
          <div className="max-h-[85vh] w-full max-w-2xl overflow-y-auto rounded-2xl border border-border bg-card p-6 shadow-xl">
            <div className="flex items-start justify-between border-b border-border pb-3">
              <div>
                <h2 className="font-display text-lg font-bold">
                  {String(selectedProfile.fullName)}
                </h2>
                <p className="text-xs text-muted-foreground">
                  {String(selectedProfile.email)} · {String(selectedProfile.mobileNumber)}
                </p>
              </div>
              <Button size="sm" variant="ghost" onClick={() => setSelectedProfile(null)}>
                <X className="h-4 w-4" />
              </Button>
            </div>

            <div className="mt-4 grid grid-cols-3 gap-3 text-xs">
              <div className="rounded-lg border border-border bg-surface p-3">
                <p className="text-muted-foreground">Total Orders</p>
                <p className="mt-1 text-lg font-bold">{String(selectedProfile.totalOrders ?? 0)}</p>
              </div>
              <div className="rounded-lg border border-border bg-surface p-3">
                <p className="text-muted-foreground">Total Spend</p>
                <p className="mt-1 text-lg font-bold text-primary">
                  {formatCurrency(Number(selectedProfile.totalSpend ?? 0), 'INR')}
                </p>
              </div>
              <div className="rounded-lg border border-border bg-surface p-3">
                <p className="text-muted-foreground">Membership</p>
                <p className="mt-1 text-lg font-bold">
                  {String(selectedProfile.membershipStatus ?? 'NONE')}
                </p>
              </div>
            </div>

            <h3 className="mt-5 font-display text-sm font-bold">Order History</h3>
            <div className="mt-2 space-y-2">
              {((selectedProfile.orders as Record<string, unknown>[]) ?? []).length === 0 ? (
                <p className="text-xs text-muted-foreground">No orders placed yet.</p>
              ) : (
                ((selectedProfile.orders as Record<string, unknown>[]) ?? []).map((o) => (
                  <div
                    key={String(o.id)}
                    className="flex items-center justify-between rounded-lg border border-border bg-surface px-3 py-2 text-xs"
                  >
                    <span className="font-mono font-semibold">{String(o.orderNumber)}</span>
                    <span>{String(o.status)}</span>
                    <span className="font-bold">
                      {formatCurrency(Number(o.grandTotal ?? 0), 'INR')}
                    </span>
                  </div>
                ))
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
