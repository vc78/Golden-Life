import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Pencil, Plus, Tag, Trash2 } from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  hasModulePermission,
  useAdminCoupons,
  useDeleteCoupon,
  useMyAdminProfile,
  useSaveCoupon,
} from '@/hooks/useAdminEnterprise'
import type { CouponItem } from '@/services/admin/adminEnterpriseService'
import { formatCurrency } from '@/utils/format'

export function AdminCouponsPage() {
  const { data: profile } = useMyAdminProfile()
  const { data: coupons, isLoading } = useAdminCoupons()
  const saveCoupon = useSaveCoupon()
  const deleteCoupon = useDeleteCoupon()

  const canCreate = hasModulePermission(profile, 'COUPONS', 'create')
  const canEdit = hasModulePermission(profile, 'COUPONS', 'edit')
  const canDelete = hasModulePermission(profile, 'COUPONS', 'delete')

  const [editingId, setEditingId] = useState<number | undefined>()
  const [code, setCode] = useState('')
  const [description, setDescription] = useState('')
  const [discountType, setDiscountType] = useState<'PERCENTAGE' | 'FIXED'>('PERCENTAGE')
  const [discountValue, setDiscountValue] = useState('10')
  const [minOrderAmount, setMinOrderAmount] = useState('299')
  const [maxDiscountAmount, setMaxDiscountAmount] = useState('')
  const [applicableScope, setApplicableScope] = useState('ALL')
  const [active, setActive] = useState(true)
  const [message, setMessage] = useState<string | null>(null)

  const resetForm = () => {
    setEditingId(undefined)
    setCode('')
    setDescription('')
    setDiscountType('PERCENTAGE')
    setDiscountValue('10')
    setMinOrderAmount('299')
    setMaxDiscountAmount('')
    setApplicableScope('ALL')
    setActive(true)
  }

  const startEdit = (c: CouponItem) => {
    setEditingId(c.id)
    setCode(c.couponCode)
    setDescription(c.description ?? '')
    setDiscountType((c.discountType as 'PERCENTAGE' | 'FIXED') || 'PERCENTAGE')
    setDiscountValue(String(c.discountValue))
    setMinOrderAmount(String(c.minOrderAmount ?? 0))
    setMaxDiscountAmount(c.maxDiscountAmount ? String(c.maxDiscountAmount) : '')
    setApplicableScope(c.applicableScope || 'ALL')
    setActive(c.active)
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setMessage(null)
    await saveCoupon.mutateAsync({
      id: editingId,
      payload: {
        couponCode: code,
        description,
        discountType,
        discountValue: Number(discountValue) || 0,
        minOrderAmount: Number(minOrderAmount) || 0,
        maxDiscountAmount: maxDiscountAmount ? Number(maxDiscountAmount) : undefined,
        applicableScope,
        active,
      },
    })
    setMessage(editingId ? `Updated coupon ${code.toUpperCase()}.` : `Created coupon ${code.toUpperCase()}.`)
    resetForm()
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3 border-b border-border pb-4">
        <div>
          <h1 className="font-display text-2xl font-bold tracking-tight text-foreground">
            Coupons &amp; Promotions
          </h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Manage discount coupons and promotional campaigns across GoldenLife.
          </p>
        </div>
        {profile?.superAdmin && (
          <Link to="/admin/settings">
            <Button variant="outline" size="sm">
              Manage Promotional Banners →
            </Button>
          </Link>
        )}
      </div>

      {message && (
        <div className="rounded-lg border border-primary/30 bg-primary/10 px-4 py-2.5 text-sm font-medium text-primary">
          {message}
        </div>
      )}

      <div className="grid gap-6 lg:grid-cols-12">
        {(canCreate || (editingId && canEdit)) && (
          <form
            onSubmit={handleSubmit}
            className="space-y-4 rounded-xl border border-border bg-card p-5 lg:col-span-4"
          >
            <h2 className="font-display text-base font-bold text-foreground">
              {editingId ? 'Edit Coupon' : 'Create Coupon'}
            </h2>
            <div>
              <label className="mb-1 block text-xs font-medium">Coupon Code *</label>
              <input
                required
                value={code}
                onChange={(e) => setCode(e.target.value)}
                placeholder="SAVE20"
                className="h-9 w-full rounded-md border border-border bg-background px-3 text-sm uppercase"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-medium">Description</label>
              <input
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="20% off on fresh groceries"
                className="h-9 w-full rounded-md border border-border bg-background px-3 text-sm"
              />
            </div>
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="mb-1 block text-xs font-medium">Discount Type</label>
                <select
                  value={discountType}
                  onChange={(e) => setDiscountType(e.target.value as 'PERCENTAGE' | 'FIXED')}
                  className="h-9 w-full rounded-md border border-border bg-background px-2 text-sm"
                >
                  <option value="PERCENTAGE">Percentage (%)</option>
                  <option value="FIXED">Fixed (INR)</option>
                </select>
              </div>
              <div>
                <label className="mb-1 block text-xs font-medium">Value</label>
                <input
                  type="number"
                  required
                  value={discountValue}
                  onChange={(e) => setDiscountValue(e.target.value)}
                  className="h-9 w-full rounded-md border border-border bg-background px-3 text-sm"
                />
              </div>
            </div>
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="mb-1 block text-xs font-medium">Min Order (INR)</label>
                <input
                  type="number"
                  value={minOrderAmount}
                  onChange={(e) => setMinOrderAmount(e.target.value)}
                  className="h-9 w-full rounded-md border border-border bg-background px-3 text-sm"
                />
              </div>
              <div>
                <label className="mb-1 block text-xs font-medium">Max Discount</label>
                <input
                  type="number"
                  value={maxDiscountAmount}
                  onChange={(e) => setMaxDiscountAmount(e.target.value)}
                  placeholder="Optional"
                  className="h-9 w-full rounded-md border border-border bg-background px-3 text-sm"
                />
              </div>
            </div>
            <div>
              <label className="mb-1 block text-xs font-medium">Applicable Scope</label>
              <select
                value={applicableScope}
                onChange={(e) => setApplicableScope(e.target.value)}
                className="h-9 w-full rounded-md border border-border bg-background px-2 text-sm"
              >
                <option value="ALL">All Orders</option>
                <option value="MEMBERSHIP">Membership Holders</option>
                <option value="CATEGORY">Category-Specific</option>
                <option value="PRODUCT">Product-Specific</option>
                <option value="CUSTOMER">Customer-Specific</option>
              </select>
            </div>
            <label className="flex items-center gap-2 text-xs font-medium">
              <input
                type="checkbox"
                checked={active}
                onChange={(e) => setActive(e.target.checked)}
              />
              Active Coupon
            </label>
            <div className="flex gap-2">
              <Button type="submit" className="flex-1 gap-1.5" disabled={saveCoupon.isPending}>
                <Plus className="h-4 w-4" />
                {editingId ? 'Save Changes' : 'Create Coupon'}
              </Button>
              {editingId && (
                <Button type="button" variant="outline" onClick={resetForm}>
                  Cancel
                </Button>
              )}
            </div>
          </form>
        )}

        <div className={`space-y-3 ${canCreate || editingId ? 'lg:col-span-8' : 'lg:col-span-12'}`}>
          {isLoading ? (
            <p className="text-sm text-muted-foreground">Loading coupons…</p>
          ) : (coupons?.length ?? 0) === 0 ? (
            <div className="rounded-xl border border-border bg-card p-8 text-center text-sm text-muted-foreground">
              No coupons configured yet.
            </div>
          ) : (
            <div className="overflow-x-auto rounded-xl border border-border bg-card">
              <table className="w-full text-left text-xs">
                <thead className="border-b border-border bg-surface text-muted-foreground">
                  <tr>
                    <th className="px-4 py-3 font-semibold">Code</th>
                    <th className="px-4 py-3 font-semibold">Discount</th>
                    <th className="px-4 py-3 font-semibold">Min Order</th>
                    <th className="px-4 py-3 font-semibold">Scope</th>
                    <th className="px-4 py-3 font-semibold">Status</th>
                    <th className="px-4 py-3 font-semibold text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-border">
                  {(coupons ?? []).map((c) => (
                    <tr key={c.id} className="hover:bg-surface/50">
                      <td className="px-4 py-3">
                        <div className="flex items-center gap-2 font-mono font-bold text-primary">
                          <Tag className="h-3.5 w-3.5" />
                          {c.couponCode}
                        </div>
                        {c.description && (
                          <p className="mt-0.5 text-[11px] text-muted-foreground">{c.description}</p>
                        )}
                      </td>
                      <td className="px-4 py-3 font-semibold">
                        {c.discountType === 'PERCENTAGE'
                          ? `${c.discountValue}%`
                          : formatCurrency(c.discountValue, 'INR')}
                      </td>
                      <td className="px-4 py-3">
                        {formatCurrency(c.minOrderAmount ?? 0, 'INR')}
                      </td>
                      <td className="px-4 py-3">{c.applicableScope}</td>
                      <td className="px-4 py-3">
                        <span
                          className={`rounded-full px-2 py-0.5 text-[10px] font-semibold ${
                            c.active
                              ? 'bg-primary/10 text-primary'
                              : 'bg-muted text-muted-foreground'
                          }`}
                        >
                          {c.active ? 'ACTIVE' : 'INACTIVE'}
                        </span>
                      </td>
                      <td className="px-4 py-3 text-right">
                        <div className="inline-flex gap-1.5">
                          {canEdit && (
                            <Button size="sm" variant="outline" onClick={() => startEdit(c)}>
                              <Pencil className="h-3.5 w-3.5" />
                            </Button>
                          )}
                          {canDelete && (
                            <Button
                              size="sm"
                              variant="outline"
                              onClick={() => deleteCoupon.mutate(c.id)}
                            >
                              <Trash2 className="h-3.5 w-3.5 text-destructive" />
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
        </div>
      </div>
    </div>
  )
}
