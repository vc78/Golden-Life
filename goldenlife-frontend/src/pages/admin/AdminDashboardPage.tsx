import { useState } from 'react'
import {
  AlertTriangle,
  CheckCircle2,
  Clock,
  Crown,
  DollarSign,
  Download,
  FileSpreadsheet,
  FileText,
  Headset,
  Package,
  ShoppingBag,
  TrendingUp,
  Users,
  XCircle,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  hasModulePermission,
  useEnterpriseAnalytics,
  useMyAdminProfile,
} from '@/hooks/useAdminEnterprise'
import { formatCurrency } from '@/utils/format'
import { exportToCsv, exportToExcel, exportToPdfReport } from '@/utils/exportEngine'

const DATE_RANGES = [
  { id: 'TODAY', label: 'Today' },
  { id: 'YESTERDAY', label: 'Yesterday' },
  { id: 'LAST_7_DAYS', label: 'Last 7 Days' },
  { id: 'LAST_30_DAYS', label: 'Last 30 Days' },
  { id: 'THIS_MONTH', label: 'This Month' },
  { id: 'PREVIOUS_MONTH', label: 'Previous Month' },
  { id: 'THIS_YEAR', label: 'This Year' },
  { id: 'CUSTOM', label: 'Custom Range' },
]

export function AdminDashboardPage() {
  const { data: profile } = useMyAdminProfile()
  const [range, setRange] = useState('LAST_30_DAYS')
  const [fromDate, setFromDate] = useState('')
  const [toDate, setToDate] = useState('')

  const { data: analytics, isLoading } = useEnterpriseAnalytics(
    range,
    range === 'CUSTOM' ? fromDate : undefined,
    range === 'CUSTOM' ? toDate : undefined,
  )

  const canOrders = hasModulePermission(profile, 'ORDERS', 'view')
  const canCustomers = hasModulePermission(profile, 'CUSTOMERS', 'view')
  const canProducts = hasModulePermission(profile, 'PRODUCTS', 'view')
  const canInventory = hasModulePermission(profile, 'INVENTORY', 'view')
  const canMemberships = hasModulePermission(profile, 'MEMBERSHIPS', 'view')
  const canAssistance = hasModulePermission(profile, 'ASSISTANCE', 'view')
  const canExport =
    profile?.superAdmin || hasModulePermission(profile, 'REPORTS', 'export')

  const kpiCards = [
    canOrders && {
      label: 'Total Revenue',
      value: formatCurrency(analytics?.totalRevenue ?? 0, analytics?.currency ?? 'INR'),
      sub: `${analytics?.revenueGrowthPct ?? 0}% vs prior period`,
      icon: DollarSign,
    },
    canOrders && {
      label: 'Total Orders',
      value: analytics?.totalOrders ?? 0,
      icon: ShoppingBag,
    },
    canCustomers && {
      label: 'Total Customers',
      value: analytics?.totalCustomers ?? 0,
      sub: `${analytics?.activeCustomers ?? 0} active`,
      icon: Users,
    },
    canProducts && {
      label: 'Total Products',
      value: analytics?.totalProducts ?? 0,
      sub: `${analytics?.activeProducts ?? 0} active`,
      icon: Package,
    },
    canMemberships && {
      label: 'Active Memberships',
      value: analytics?.activeMemberships ?? 0,
      icon: Crown,
    },
    canOrders && {
      label: 'Pending Orders',
      value: analytics?.pendingOrders ?? 0,
      icon: Clock,
    },
    canOrders && {
      label: 'Completed Orders',
      value: analytics?.completedOrders ?? 0,
      icon: CheckCircle2,
    },
    canOrders && {
      label: 'Cancelled Orders',
      value: analytics?.cancelledOrders ?? 0,
      icon: XCircle,
    },
    canMemberships && {
      label: 'Membership Revenue',
      value: formatCurrency(analytics?.totalMembershipRevenue ?? 0, 'INR'),
      icon: TrendingUp,
    },
    canMemberships && {
      label: 'Referral Revenue',
      value: formatCurrency(analytics?.totalReferralRevenue ?? 0, 'INR'),
      icon: TrendingUp,
    },
    canAssistance && {
      label: 'Total Enquiries',
      value: analytics?.totalEnquiries ?? 0,
      sub: `${analytics?.openEnquiries ?? 0} open`,
      icon: Headset,
    },
    (canInventory || canProducts) && {
      label: 'Low Stock Products',
      value: analytics?.lowStockProducts ?? 0,
      sub: `${analytics?.outOfStockProducts ?? 0} out of stock`,
      icon: AlertTriangle,
    },
  ].filter(Boolean) as {
    label: string
    value: string | number
    sub?: string
    icon: React.ComponentType<{ className?: string }>
  }[]

  const series = analytics?.revenueSeries ?? []
  const maxRev = Math.max(1, ...series.map((s) => Number(s.revenue || 0)))

  const exportSummary = kpiCards.map((k) => ({ label: k.label, value: k.value }))
  const exportColumns = [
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
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 className="font-display text-2xl font-bold tracking-tight text-foreground">
            {profile?.superAdmin ? 'Super Admin Dashboard' : 'Admin Dashboard'}
          </h1>
          <p className="mt-1 text-sm text-muted-foreground">
            {profile?.superAdmin
              ? 'Complete real-time business intelligence across all GoldenLife modules.'
              : 'Live operational overview for your assigned GoldenLife modules.'}
          </p>
        </div>

        {canExport && (
          <div className="flex flex-wrap items-center gap-2">
            <Button
              size="sm"
              variant="outline"
              onClick={() =>
                exportToCsv(`goldenlife-report-${range.toLowerCase()}`, exportColumns, series)
              }
            >
              <Download className="mr-1.5 h-3.5 w-3.5" />
              CSV
            </Button>
            <Button
              size="sm"
              variant="outline"
              onClick={() =>
                exportToExcel(
                  `goldenlife-report-${range.toLowerCase()}`,
                  `Business Report (${range})`,
                  exportColumns,
                  series,
                  exportSummary,
                )
              }
            >
              <FileSpreadsheet className="mr-1.5 h-3.5 w-3.5" />
              Excel
            </Button>
            <Button
              size="sm"
              onClick={() =>
                exportToPdfReport(
                  `Business Report (${range})`,
                  `${analytics?.startDate ?? ''} to ${analytics?.endDate ?? ''}`,
                  exportColumns,
                  series,
                  exportSummary,
                )
              }
            >
              <FileText className="mr-1.5 h-3.5 w-3.5" />
              PDF Report
            </Button>
          </div>
        )}
      </div>

      {/* Date Filters */}
      <div className="flex flex-wrap items-center gap-2 rounded-xl border border-border bg-card p-3">
        {DATE_RANGES.map((d) => (
          <button
            key={d.id}
            type="button"
            onClick={() => setRange(d.id)}
            className={`rounded-lg px-3 py-1.5 text-xs font-medium transition-colors ${
              range === d.id
                ? 'bg-primary text-primary-foreground'
                : 'bg-surface text-foreground hover:bg-surface/80'
            }`}
          >
            {d.label}
          </button>
        ))}

        {range === 'CUSTOM' && (
          <div className="ml-auto flex flex-wrap items-center gap-2">
            <input
              type="date"
              value={fromDate}
              onChange={(e) => setFromDate(e.target.value)}
              className="h-8 rounded-md border border-border bg-background px-2 text-xs"
            />
            <span className="text-xs text-muted-foreground">to</span>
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
        <p className="text-sm text-muted-foreground">Loading live metrics…</p>
      ) : (
        <>
          {/* KPI Cards */}
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {kpiCards.map((c) => {
              const Icon = c.icon
              return (
                <div key={c.label} className="rounded-xl border border-border bg-card p-5">
                  <div className="flex items-center justify-between">
                    <p className="text-xs font-medium text-muted-foreground">{c.label}</p>
                    <Icon className="h-4 w-4 text-primary" />
                  </div>
                  <p className="mt-2 font-display text-2xl font-bold text-foreground">{c.value}</p>
                  {c.sub && <p className="mt-1 text-[11px] text-muted-foreground">{c.sub}</p>}
                </div>
              )
            })}
          </div>

          {/* Charts Grid (Only shown if Orders/Reports permitted) */}
          {canOrders && (
            <div className="grid gap-6 lg:grid-cols-12">
              <div className="rounded-xl border border-border bg-card p-5 lg:col-span-8">
                <h2 className="font-display text-base font-bold text-foreground">
                  Revenue Trend ({analytics?.startDate} → {analytics?.endDate})
                </h2>
                {series.length === 0 ? (
                  <p className="py-12 text-center text-xs text-muted-foreground">
                    No order revenue recorded in this date window.
                  </p>
                ) : (
                  <div className="mt-4 flex h-48 items-end gap-2 border-b border-border pb-2">
                    {series.map((pt) => {
                      const pct = Math.max(8, Math.round((Number(pt.revenue) / maxRev) * 100))
                      return (
                        <div
                          key={pt.date}
                          className="flex flex-1 flex-col items-center gap-1"
                          title={`${pt.date}: ${formatCurrency(pt.revenue, 'INR')} (${pt.orders} orders)`}
                        >
                          <div
                            className="w-full max-w-[36px] rounded-t-md bg-primary transition-all hover:bg-primary/80"
                            style={{ height: `${pct}%` }}
                          />
                          <span className="truncate text-[10px] text-muted-foreground">
                            {pt.date.slice(5)}
                          </span>
                        </div>
                      )
                    })}
                  </div>
                )}
              </div>

              <div className="rounded-xl border border-border bg-card p-5 lg:col-span-4">
                <h2 className="font-display text-base font-bold text-foreground">
                  Top-Selling Products
                </h2>
                {(analytics?.topProducts?.length ?? 0) === 0 ? (
                  <p className="py-12 text-center text-xs text-muted-foreground">
                    No product sales in this period.
                  </p>
                ) : (
                  <div className="mt-4 space-y-3">
                    {(analytics?.topProducts ?? []).slice(0, 5).map((tp) => (
                      <div key={tp.name} className="space-y-1">
                        <div className="flex justify-between text-xs">
                          <span className="truncate font-medium text-foreground">{tp.name}</span>
                          <span className="font-semibold text-primary">
                            {formatCurrency(tp.revenue, 'INR')}
                          </span>
                        </div>
                        <div className="h-1.5 w-full overflow-hidden rounded-full bg-surface">
                          <div className="h-full bg-amber-500" style={{ width: '75%' }} />
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          )}
        </>
      )}
    </div>
  )
}
