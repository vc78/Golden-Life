import { useState } from 'react'
import { AlertTriangle, Boxes, Download, PackageCheck, Search } from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  hasModulePermission,
  useAdjustStock,
  useEnterpriseInventory,
  useMyAdminProfile,
} from '@/hooks/useAdminEnterprise'
import type { InventoryItemRow } from '@/services/admin/adminEnterpriseService'
import { formatCurrency } from '@/utils/format'
import { exportToCsv } from '@/utils/exportEngine'

export function AdminInventoryPage() {
  const { data: profile } = useMyAdminProfile()
  const [q, setQ] = useState('')
  const [stockFilter, setStockFilter] = useState('')
  const { data: inv, isLoading } = useEnterpriseInventory(q || undefined, stockFilter || undefined)
  const adjustStock = useAdjustStock()

  const canEdit = hasModulePermission(profile, 'INVENTORY', 'edit')
  const [selected, setSelected] = useState<InventoryItemRow | null>(null)
  const [delta, setDelta] = useState('10')
  const [reason, setReason] = useState('Restock delivery')
  const [feedback, setFeedback] = useState<string | null>(null)

  const handleAdjust = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!selected) return
    await adjustStock.mutateAsync({
      stockId: selected.stockId,
      delta: Number(delta) || 0,
      reason,
    })
    setFeedback(`Adjusted stock for ${selected.productName} (${selected.sku}) by ${delta}.`)
    setSelected(null)
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3 border-b border-border pb-4">
        <div>
          <h1 className="font-display text-2xl font-bold tracking-tight text-foreground">
            Inventory Management
          </h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Real-time stock valuation, low-stock alerts, and audited stock adjustments.
          </p>
        </div>

        <Button
          size="sm"
          variant="outline"
          onClick={() =>
            exportToCsv(
              'goldenlife-inventory',
              [
                { header: 'SKU', accessor: (r: InventoryItemRow) => r.sku },
                { header: 'Product', accessor: (r: InventoryItemRow) => r.productName },
                { header: 'Category', accessor: (r: InventoryItemRow) => r.categoryName },
                { header: 'Available', accessor: (r: InventoryItemRow) => r.availableQuantity },
                { header: 'Reserved', accessor: (r: InventoryItemRow) => r.reservedQuantity },
                { header: 'Status', accessor: (r: InventoryItemRow) => r.status },
              ],
              inv?.items ?? [],
            )
          }
        >
          <Download className="mr-1.5 h-3.5 w-3.5" />
          Export CSV
        </Button>
      </div>

      {feedback && (
        <div className="rounded-lg border border-primary/30 bg-primary/10 px-4 py-2.5 text-sm font-medium text-primary">
          {feedback}
        </div>
      )}

      {/* Metrics */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
        <div className="rounded-xl border border-border bg-card p-4">
          <p className="text-xs text-muted-foreground">Total Variants</p>
          <p className="mt-1 font-display text-2xl font-bold">{inv?.totalItems ?? 0}</p>
        </div>
        <div className="rounded-xl border border-border bg-card p-4">
          <p className="text-xs text-muted-foreground">Available Units</p>
          <p className="mt-1 font-display text-2xl font-bold text-primary">
            {inv?.availableStock ?? 0}
          </p>
        </div>
        <div className="rounded-xl border border-border bg-card p-4">
          <p className="text-xs text-muted-foreground">Low Stock Alerts</p>
          <p className="mt-1 font-display text-2xl font-bold text-amber-600">
            {inv?.lowStockCount ?? 0}
          </p>
        </div>
        <div className="rounded-xl border border-border bg-card p-4">
          <p className="text-xs text-muted-foreground">Out of Stock</p>
          <p className="mt-1 font-display text-2xl font-bold text-destructive">
            {inv?.outOfStockCount ?? 0}
          </p>
        </div>
        <div className="rounded-xl border border-border bg-card p-4">
          <p className="text-xs text-muted-foreground">Inventory Valuation</p>
          <p className="mt-1 font-display text-xl font-bold">
            {formatCurrency(inv?.inventoryValuation ?? 0, 'INR')}
          </p>
        </div>
      </div>

      {/* Filters */}
      <div className="flex flex-wrap items-center gap-3">
        <div className="relative flex-1 min-w-[220px]">
          <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
          <input
            value={q}
            onChange={(e) => setQ(e.target.value)}
            placeholder="Search by product name or SKU…"
            className="h-9 w-full rounded-md border border-border bg-card pl-9 pr-3 text-xs"
          />
        </div>
        <select
          value={stockFilter}
          onChange={(e) => setStockFilter(e.target.value)}
          className="h-9 rounded-md border border-border bg-card px-3 text-xs"
        >
          <option value="">All Stock Statuses</option>
          <option value="IN_STOCK">In Stock</option>
          <option value="LOW_STOCK">Low Stock (&le; 10)</option>
          <option value="OUT_OF_STOCK">Out of Stock</option>
        </select>
      </div>

      {isLoading ? (
        <p className="text-sm text-muted-foreground">Loading inventory…</p>
      ) : (
        <div className="overflow-x-auto rounded-xl border border-border bg-card">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-border bg-surface text-muted-foreground">
              <tr>
                <th className="px-4 py-3 font-semibold">Product &amp; SKU</th>
                <th className="px-4 py-3 font-semibold">Category</th>
                <th className="px-4 py-3 font-semibold">Available</th>
                <th className="px-4 py-3 font-semibold">Reserved</th>
                <th className="px-4 py-3 font-semibold">Status</th>
                {canEdit && <th className="px-4 py-3 font-semibold text-right">Adjust</th>}
              </tr>
            </thead>
            <tbody className="divide-y divide-border">
              {(inv?.items ?? []).map((item) => (
                <tr key={item.stockId} className="hover:bg-surface/50">
                  <td className="px-4 py-3">
                    <p className="font-semibold text-foreground">{item.productName}</p>
                    <p className="font-mono text-[11px] text-muted-foreground">
                      {item.sku} · {item.variantName}
                    </p>
                  </td>
                  <td className="px-4 py-3">{item.categoryName}</td>
                  <td className="px-4 py-3 font-bold">{item.availableQuantity}</td>
                  <td className="px-4 py-3 text-muted-foreground">{item.reservedQuantity}</td>
                  <td className="px-4 py-3">
                    <span
                      className={`inline-flex items-center gap-1 rounded-full px-2 py-0.5 text-[10px] font-semibold ${
                        item.status === 'OUT_OF_STOCK'
                          ? 'bg-destructive/15 text-destructive'
                          : item.status === 'LOW_STOCK'
                            ? 'bg-amber-500/15 text-amber-800'
                            : 'bg-primary/10 text-primary'
                      }`}
                    >
                      {item.status === 'IN_STOCK' ? (
                        <PackageCheck className="h-3 w-3" />
                      ) : (
                        <AlertTriangle className="h-3 w-3" />
                      )}
                      {item.status}
                    </span>
                  </td>
                  {canEdit && (
                    <td className="px-4 py-3 text-right">
                      <Button size="sm" variant="outline" onClick={() => setSelected(item)}>
                        <Boxes className="mr-1 h-3.5 w-3.5" />
                        Adjust
                      </Button>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selected && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
          <form
            onSubmit={handleAdjust}
            className="w-full max-w-md space-y-4 rounded-2xl border border-border bg-card p-6 shadow-xl"
          >
            <h3 className="font-display text-lg font-bold">Adjust Stock — {selected.productName}</h3>
            <p className="text-xs text-muted-foreground">
              Current available: {selected.availableQuantity} units (SKU: {selected.sku})
            </p>
            <div>
              <label className="mb-1 block text-xs font-medium">
                Quantity Change (+ to add, - to reduce)
              </label>
              <input
                type="number"
                required
                value={delta}
                onChange={(e) => setDelta(e.target.value)}
                className="h-9 w-full rounded-md border border-border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-medium">Modification Reason *</label>
              <input
                required
                value={reason}
                onChange={(e) => setReason(e.target.value)}
                className="h-9 w-full rounded-md border border-border bg-background px-3 text-sm"
              />
            </div>
            <div className="flex justify-end gap-2">
              <Button type="button" variant="outline" onClick={() => setSelected(null)}>
                Cancel
              </Button>
              <Button type="submit" disabled={adjustStock.isPending}>
                Save Adjustment
              </Button>
            </div>
          </form>
        </div>
      )}
    </div>
  )
}
