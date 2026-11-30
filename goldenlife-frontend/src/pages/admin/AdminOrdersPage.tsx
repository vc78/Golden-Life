import { useMemo, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Download, Eye, FileSpreadsheet, FileText, Printer, Search, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { apiClient } from '@/services/api/client'
import { adminEnterpriseService } from '@/services/admin/adminEnterpriseService'
import { hasModulePermission, useMyAdminProfile } from '@/hooks/useAdminEnterprise'
import { formatCurrency } from '@/utils/format'
import { exportToCsv, exportToExcel, exportToPdfReport } from '@/utils/exportEngine'

interface AdminOrderRow {
  id: string
  orderNumber: string
  customerName: string
  customerEmail: string
  status: string
  payableTotal: number
  currency: string
  placedAt?: string | null
}

const ORDER_STATUSES = [
  'PENDING_CONFIRMATION',
  'CONFIRMED',
  'PROCESSING',
  'PARTIALLY_SHIPPED',
  'SHIPPED',
  'DELIVERED',
  'CANCELLED',
  'RETURNED',
  'CLOSED',
]

export function AdminOrdersPage() {
  const queryClient = useQueryClient()
  const { data: profile } = useMyAdminProfile()
  const canEdit = hasModulePermission(profile, 'ORDERS', 'edit')
  const canExport = profile?.superAdmin || hasModulePermission(profile, 'ORDERS', 'export')

  const [q, setQ] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [detailOrder, setDetailOrder] = useState<Record<string, unknown> | null>(null)
  const [loadingDetail, setLoadingDetail] = useState(false)

  const { data: orders, isLoading } = useQuery({
    queryKey: ['admin', 'orders'],
    queryFn: async () => {
      const { data } = await apiClient.get<AdminOrderRow[]>('/api/admin/orders')
      return data
    },
  })

  const statusMutation = useMutation({
    mutationFn: async ({ id, status }: { id: string; status: string }) => {
      await apiClient.patch(`/api/admin/orders/${encodeURIComponent(id)}/status`, { status })
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['admin', 'orders'] })
    },
  })

  const filtered = useMemo(() => {
    const query = q.trim().toLowerCase()
    return (orders ?? []).filter((o) => {
      const matchQuery =
        !query ||
        o.orderNumber.toLowerCase().includes(query) ||
        o.customerName.toLowerCase().includes(query) ||
        (o.customerEmail || '').toLowerCase().includes(query)
      const matchStatus = !statusFilter || o.status === statusFilter
      return matchQuery && matchStatus
    })
  }, [orders, q, statusFilter])

  const openDetail = async (id: string) => {
    setLoadingDetail(true)
    try {
      const data = await adminEnterpriseService.getOrderDetail(id)
      setDetailOrder(data)
    } finally {
      setLoadingDetail(false)
    }
  }

  const exportCols = [
    { header: 'Order #', accessor: (r: AdminOrderRow) => r.orderNumber },
    { header: 'Customer', accessor: (r: AdminOrderRow) => r.customerName },
    { header: 'Email', accessor: (r: AdminOrderRow) => r.customerEmail },
    { header: 'Status', accessor: (r: AdminOrderRow) => r.status },
    { header: 'Total (INR)', accessor: (r: AdminOrderRow) => r.payableTotal },
    { header: 'Placed At', accessor: (r: AdminOrderRow) => r.placedAt ?? '' },
  ]

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-start justify-between gap-4 border-b border-border pb-4">
        <div>
          <h1 className="font-display text-2xl font-bold tracking-tight text-foreground">
            Orders Management
          </h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Search, inspect full order details, print invoices, and update fulfillment statuses.
          </p>
        </div>

        {canExport && (
          <div className="flex flex-wrap gap-2">
            <Button
              size="sm"
              variant="outline"
              onClick={() => exportToCsv('goldenlife-orders', exportCols, filtered)}
            >
              <Download className="mr-1.5 h-3.5 w-3.5" />
              CSV
            </Button>
            <Button
              size="sm"
              variant="outline"
              onClick={() =>
                exportToExcel('goldenlife-orders', 'Orders Report', exportCols, filtered)
              }
            >
              <FileSpreadsheet className="mr-1.5 h-3.5 w-3.5" />
              Excel
            </Button>
            <Button
              size="sm"
              onClick={() =>
                exportToPdfReport('Complete Orders Report', 'Filtered Orders', exportCols, filtered)
              }
            >
              <FileText className="mr-1.5 h-3.5 w-3.5" />
              PDF
            </Button>
          </div>
        )}
      </div>

      {/* Filters */}
      <div className="flex flex-wrap items-center gap-3">
        <div className="relative min-w-[240px] flex-1">
          <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
          <input
            value={q}
            onChange={(e) => setQ(e.target.value)}
            placeholder="Search by Order #, customer name, or email…"
            className="h-9 w-full rounded-md border border-border bg-card pl-9 pr-3 text-xs"
          />
        </div>
        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          className="h-9 rounded-md border border-border bg-card px-3 text-xs"
        >
          <option value="">All Statuses</option>
          {ORDER_STATUSES.map((st) => (
            <option key={st} value={st}>
              {st}
            </option>
          ))}
        </select>
      </div>

      {isLoading ? (
        <p className="text-sm text-muted-foreground">Loading orders...</p>
      ) : filtered.length === 0 ? (
        <div className="rounded-lg border border-border bg-card p-6 text-sm text-muted-foreground">
          No customer orders match your filters.
        </div>
      ) : (
        <div className="overflow-x-auto rounded-lg border border-border bg-card">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-border bg-surface text-xs uppercase text-muted-foreground">
              <tr>
                <th className="px-4 py-3">Order #</th>
                <th className="px-4 py-3">Customer</th>
                <th className="px-4 py-3">Placed</th>
                <th className="px-4 py-3">Total</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border">
              {filtered.map((o) => (
                <tr key={o.id} className="hover:bg-surface/40">
                  <td className="px-4 py-3 font-mono text-xs font-semibold text-primary">
                    {o.orderNumber}
                  </td>
                  <td className="px-4 py-3">
                    <div className="font-medium">{o.customerName}</div>
                    <div className="text-xs text-muted-foreground">{o.customerEmail}</div>
                  </td>
                  <td className="px-4 py-3 text-xs text-muted-foreground">
                    {o.placedAt ? new Date(o.placedAt).toLocaleString() : '—'}
                  </td>
                  <td className="px-4 py-3 font-semibold">
                    {formatCurrency(o.payableTotal, o.currency || 'INR')}
                  </td>
                  <td className="px-4 py-3">
                    {canEdit ? (
                      <select
                        value={o.status}
                        onChange={(e) =>
                          statusMutation.mutate({ id: o.id, status: e.target.value })
                        }
                        className="h-8 rounded-md border border-border bg-background px-2 text-xs font-medium"
                      >
                        {ORDER_STATUSES.map((st) => (
                          <option key={st} value={st}>
                            {st}
                          </option>
                        ))}
                      </select>
                    ) : (
                      <span className="rounded-full bg-surface px-2.5 py-0.5 text-xs font-semibold">
                        {o.status}
                      </span>
                    )}
                  </td>
                  <td className="px-4 py-3 text-right">
                    <Button
                      size="sm"
                      variant="outline"
                      disabled={loadingDetail}
                      onClick={() => openDetail(o.id)}
                    >
                      <Eye className="mr-1 h-3.5 w-3.5" />
                      View
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Full Order Detail Modal */}
      {detailOrder && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
          <div className="max-h-[88vh] w-full max-w-3xl overflow-y-auto rounded-2xl border border-border bg-card p-6 shadow-xl">
            <div className="flex items-start justify-between border-b border-border pb-4">
              <div>
                <h2 className="font-display text-xl font-bold text-foreground">
                  Order #{String(detailOrder.orderNumber)}
                </h2>
                <p className="text-xs text-muted-foreground">
                  Status: <span className="font-semibold text-primary">{String(detailOrder.status)}</span>
                  {detailOrder.placedAt
                    ? ` · Placed ${new Date(String(detailOrder.placedAt)).toLocaleString()}`
                    : ''}
                </p>
              </div>
              <div className="flex items-center gap-2">
                <Button size="sm" variant="outline" onClick={() => window.print()}>
                  <Printer className="mr-1 h-3.5 w-3.5" />
                  Print / Invoice
                </Button>
                <Button size="sm" variant="ghost" onClick={() => setDetailOrder(null)}>
                  <X className="h-4 w-4" />
                </Button>
              </div>
            </div>

            <div className="mt-4 grid gap-4 sm:grid-cols-2 text-xs">
              <div className="rounded-xl border border-border bg-surface p-3.5">
                <p className="font-semibold text-foreground">Customer Information</p>
                <p className="mt-1">
                  {String((detailOrder.customer as Record<string, unknown>)?.fullName ?? '')}
                </p>
                <p className="text-muted-foreground">
                  {String((detailOrder.customer as Record<string, unknown>)?.email ?? '')}
                </p>
                <p className="text-muted-foreground">
                  {String((detailOrder.customer as Record<string, unknown>)?.mobileNumber ?? '')}
                </p>
              </div>

              <div className="rounded-xl border border-border bg-surface p-3.5">
                <p className="font-semibold text-foreground">Payment Summary</p>
                <p className="mt-1">
                  Provider:{' '}
                  <strong>
                    {String((detailOrder.payment as Record<string, unknown>)?.provider ?? '—')}
                  </strong>
                </p>
                <p>
                  Status:{' '}
                  <strong>
                    {String((detailOrder.payment as Record<string, unknown>)?.status ?? '—')}
                  </strong>
                </p>
                <p className="font-mono text-[11px] text-muted-foreground">
                  Ref: {String((detailOrder.payment as Record<string, unknown>)?.reference ?? '—')}
                </p>
              </div>
            </div>

            {((detailOrder.addresses as Record<string, unknown>[]) ?? []).map((addr, idx) => (
              <div key={idx} className="mt-3 rounded-xl border border-border bg-surface p-3.5 text-xs">
                <p className="font-semibold text-foreground">
                  {String(addr.type)} Address — {String(addr.recipientName)} (
                  {String(addr.recipientPhone)})
                </p>
                <p className="mt-1 text-muted-foreground">
                  {String(addr.addressLine1)}
                  {addr.addressLine2 ? `, ${String(addr.addressLine2)}` : ''}, {String(addr.city)},{' '}
                  {String(addr.state)} {String(addr.postalCode)}
                </p>
              </div>
            ))}

            <div className="mt-4 overflow-x-auto rounded-xl border border-border">
              <table className="w-full text-left text-xs">
                <thead className="border-b border-border bg-surface">
                  <tr>
                    <th className="px-3 py-2">Product</th>
                    <th className="px-3 py-2">Qty</th>
                    <th className="px-3 py-2">Unit Price</th>
                    <th className="px-3 py-2">Line Total</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-border">
                  {((detailOrder.items as Record<string, unknown>[]) ?? []).map((it, idx) => (
                    <tr key={idx}>
                      <td className="px-3 py-2">
                        <p className="font-semibold">{String(it.productName)}</p>
                        <p className="text-[11px] text-muted-foreground">
                          {String(it.variantName)} · {String(it.sku)}
                        </p>
                      </td>
                      <td className="px-3 py-2">{String(it.quantity)}</td>
                      <td className="px-3 py-2">
                        {formatCurrency(Number(it.unitPrice ?? 0), 'INR')}
                      </td>
                      <td className="px-3 py-2 font-semibold">
                        {formatCurrency(Number(it.lineTotal ?? 0), 'INR')}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="mt-4 flex flex-col items-end space-y-1 text-xs">
              <p>Subtotal: {formatCurrency(Number(detailOrder.subtotal ?? 0), 'INR')}</p>
              <p>Tax: {formatCurrency(Number(detailOrder.taxTotal ?? 0), 'INR')}</p>
              <p>Shipping: {formatCurrency(Number(detailOrder.shippingFee ?? 0), 'INR')}</p>
              <p className="text-base font-bold text-primary">
                Grand Total: {formatCurrency(Number(detailOrder.grandTotal ?? 0), 'INR')}
              </p>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
