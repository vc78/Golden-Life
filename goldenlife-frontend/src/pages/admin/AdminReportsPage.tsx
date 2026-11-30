import { useState } from 'react'
import { Download, FileSpreadsheet, FileText } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useEnterpriseAnalytics } from '@/hooks/useAdminEnterprise'
import { formatCurrency } from '@/utils/format'
import { exportToCsv, exportToExcel, exportToPdfReport } from '@/utils/exportEngine'

const RANGES = [
  { id: 'TODAY', label: 'Daily (Today)' },
  { id: 'LAST_7_DAYS', label: 'Weekly (7 Days)' },
  { id: 'THIS_MONTH', label: 'Monthly' },
  { id: 'THIS_YEAR', label: 'Yearly' },
  { id: 'CUSTOM', label: 'Custom Range' },
]

export function AdminReportsPage() {
  const [range, setRange] = useState('LAST_30_DAYS')
  const [fromDate, setFromDate] = useState('')
  const [toDate, setToDate] = useState('')

  const { data: analytics, isLoading } = useEnterpriseAnalytics(
    range,
    range === 'CUSTOM' ? fromDate : undefined,
    range === 'CUSTOM' ? toDate : undefined,
  )

  const series = analytics?.revenueSeries ?? []
  const maxRev = Math.max(1, ...series.map((s) => Number(s.revenue || 0)))

  const categoryEntries = Object.entries(analytics?.categorySales ?? {})
  const maxCat = Math.max(1, ...categoryEntries.map(([, v]) => Number(v || 0)))

  const statusEntries = Object.entries(analytics?.orderStatusDistribution ?? {})
  const paymentEntries = Object.entries(analytics?.paymentMethodDistribution ?? {})

  const summaryItems = [
    { label: 'Total Revenue', value: formatCurrency(analytics?.totalRevenue ?? 0, 'INR') },
    { label: 'Total Orders', value: analytics?.totalOrders ?? 0 },
    { label: 'Customers', value: analytics?.totalCustomers ?? 0 },
    { label: 'Active Memberships', value: analytics?.activeMemberships ?? 0 },
    {
      label: 'Membership Revenue',
      value: formatCurrency(analytics?.totalMembershipRevenue ?? 0, 'INR'),
    },
  ]

  const columns = [
    { header: 'Date', accessor: (r: { date: string; revenue: number; orders: number }) => r.date },
    { header: 'Orders', accessor: (r: { date: string; revenue: number; orders: number }) => r.orders },
    {
      header: 'Revenue (INR)',
      accessor: (r: { date: string; revenue: number; orders: number }) =>
        Number(r.revenue).toFixed(2),
    },
  ]

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-start justify-between gap-4 border-b border-border pb-4">
        <div>
          <h1 className="font-display text-2xl font-bold tracking-tight text-foreground">
            Reports &amp; Business Analytics
          </h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Interactive charts and downloadable PDF, Excel, and CSV reports powered by live
            database records.
          </p>
        </div>

        <div className="flex flex-wrap gap-2">
          <Button
            size="sm"
            variant="outline"
            onClick={() => exportToCsv(`goldenlife-analytics-${range}`, columns, series)}
          >
            <Download className="mr-1.5 h-3.5 w-3.5" />
            Export CSV
          </Button>
          <Button
            size="sm"
            variant="outline"
            onClick={() =>
              exportToExcel(
                `goldenlife-analytics-${range}`,
                'Revenue & Orders Report',
                columns,
                series,
                summaryItems,
              )
            }
          >
            <FileSpreadsheet className="mr-1.5 h-3.5 w-3.5" />
            Export Excel
          </Button>
          <Button
            size="sm"
            onClick={() =>
              exportToPdfReport(
                'Revenue & Business Analytics Report',
                `${analytics?.startDate ?? ''} to ${analytics?.endDate ?? ''}`,
                columns,
                series,
                summaryItems,
              )
            }
          >
            <FileText className="mr-1.5 h-3.5 w-3.5" />
            Download PDF Report
          </Button>
        </div>
      </div>

      {/* Filters */}
      <div className="flex flex-wrap items-center gap-2 rounded-xl border border-border bg-card p-3">
        {RANGES.map((r) => (
          <button
            key={r.id}
            type="button"
            onClick={() => setRange(r.id)}
            className={`rounded-lg px-3 py-1.5 text-xs font-medium ${
              range === r.id
                ? 'bg-primary text-primary-foreground'
                : 'bg-surface text-foreground hover:bg-surface/80'
            }`}
          >
            {r.label}
          </button>
        ))}
        {range === 'CUSTOM' && (
          <div className="ml-auto flex items-center gap-2">
            <input
              type="date"
              value={fromDate}
              onChange={(e) => setFromDate(e.target.value)}
              className="h-8 rounded-md border border-border bg-background px-2 text-xs"
            />
            <span className="text-xs">to</span>
            <input
              type="date"
              value={toDate}
              onChange={(e) => setToDate(e.target.value)}
              className="h-8 rounded-md border border-border bg-background px-2 text-xs"
            />
          </div>
        )}
      </div>

      {isLoading ? (
        <p className="text-sm text-muted-foreground">Compiling analytics…</p>
      ) : (
        <div className="grid gap-6 lg:grid-cols-2">
          {/* 1. Revenue Line / Bar Chart */}
          <div className="rounded-xl border border-border bg-card p-5">
            <h2 className="font-display text-base font-bold">Daily / Monthly Revenue</h2>
            <div className="mt-4 flex h-44 items-end gap-2 border-b border-border pb-2">
              {series.length === 0 ? (
                <p className="w-full self-center text-center text-xs text-muted-foreground">
                  No revenue data in selected period.
                </p>
              ) : (
                series.map((s) => (
                  <div key={s.date} className="flex flex-1 flex-col items-center gap-1">
                    <div
                      className="w-full max-w-[32px] rounded-t bg-primary"
                      style={{ height: `${Math.max(8, (Number(s.revenue) / maxRev) * 100)}%` }}
                    />
                    <span className="text-[10px] text-muted-foreground">{s.date.slice(5)}</span>
                  </div>
                ))
              )}
            </div>
          </div>

          {/* 2. Category-Wise Sales */}
          <div className="rounded-xl border border-border bg-card p-5">
            <h2 className="font-display text-base font-bold">Category-Wise Sales</h2>
            <div className="mt-4 space-y-3">
              {categoryEntries.length === 0 ? (
                <p className="py-10 text-center text-xs text-muted-foreground">
                  No category sales recorded yet.
                </p>
              ) : (
                categoryEntries.map(([cat, val]) => (
                  <div key={cat} className="space-y-1">
                    <div className="flex justify-between text-xs">
                      <span className="font-medium">{cat}</span>
                      <span className="font-semibold text-primary">
                        {formatCurrency(Number(val), 'INR')}
                      </span>
                    </div>
                    <div className="h-2 w-full overflow-hidden rounded-full bg-surface">
                      <div
                        className="h-full bg-amber-500"
                        style={{ width: `${Math.max(5, (Number(val) / maxCat) * 100)}%` }}
                      />
                    </div>
                  </div>
                ))
              )}
            </div>
          </div>

          {/* 3. Order Status Distribution */}
          <div className="rounded-xl border border-border bg-card p-5">
            <h2 className="font-display text-base font-bold">Order Status Distribution</h2>
            <div className="mt-4 grid grid-cols-2 gap-3 sm:grid-cols-3">
              {statusEntries.length === 0 ? (
                <p className="col-span-full py-8 text-center text-xs text-muted-foreground">
                  No orders in selected period.
                </p>
              ) : (
                statusEntries.map(([st, count]) => (
                  <div key={st} className="rounded-lg border border-border bg-surface p-3">
                    <p className="text-[11px] font-medium text-muted-foreground">{st}</p>
                    <p className="mt-1 font-display text-xl font-bold text-foreground">{count}</p>
                  </div>
                ))
              )}
            </div>
          </div>

          {/* 4. Payment Method Distribution */}
          <div className="rounded-xl border border-border bg-card p-5">
            <h2 className="font-display text-base font-bold">Payment Method Distribution</h2>
            <div className="mt-4 space-y-2.5">
              {paymentEntries.length === 0 ? (
                <p className="py-8 text-center text-xs text-muted-foreground">
                  No payment records available.
                </p>
              ) : (
                paymentEntries.map(([method, count]) => (
                  <div
                    key={method}
                    className="flex items-center justify-between rounded-lg border border-border bg-surface px-3 py-2 text-xs"
                  >
                    <span className="font-semibold">{method}</span>
                    <span className="rounded-full bg-primary/10 px-2.5 py-0.5 font-bold text-primary">
                      {count} transactions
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
