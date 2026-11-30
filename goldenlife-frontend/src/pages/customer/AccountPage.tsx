import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  Bookmark,
  Check,
  ClipboardList,
  Crown,
  Heart,
  KeyRound,
  LogOut,
  Package,
  Pencil,
  ShoppingBag,
  Sparkles,
  User,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useToast } from '@/components/common/ToastProvider'
import { useAuth } from '@/hooks/useAuth'
import { useCart } from '@/hooks/useCart'
import { useWishlist } from '@/hooks/useWishlist'
import { apiClient } from '@/services/api/client'
import { authService } from '@/services/auth/authService'
import { membershipService } from '@/services/membership/membershipService'
import { formatCurrency } from '@/utils/format'

interface OrderSummary {
  id: string
  orderNumber: string
  status: string
  payableTotal: number
  currency: string
  placedAt?: string | null
}

interface AssistanceRequestRow {
  id: string
  domain: string
  subject: string
  status: string
  createdAt: string
}

const GOLDENLIFE_DOMAINS = [
  { slug: 'groceries', label: 'Groceries and Everyday Essentials', to: '/shop' },
  { slug: 'insurance', label: 'Insurance Assistance', to: '/assistance/insurance' },
  { slug: 'real-estate', label: 'Real Estate Assistance', to: '/assistance/real-estate' },
  { slug: 'education', label: 'Education Assistance', to: '/assistance/education' },
  { slug: 'healthcare', label: 'Healthcare Assistance', to: '/assistance/healthcare' },
  { slug: 'business', label: 'Small Business Support', to: '/assistance/business' },
  { slug: 'employment', label: 'Employment Assistance', to: '/assistance/employment' },
]

export function AccountPage() {
  const queryClient = useQueryClient()
  const { showToast } = useToast()
  const { user, authenticated, logout } = useAuth()
  const { data: cart } = useCart()
  const { count: wishlistCount } = useWishlist()

  const [showChangePw, setShowChangePw] = useState(false)
  const [showEditProfile, setShowEditProfile] = useState(false)
  const [editName, setEditName] = useState('')
  const [editMobile, setEditMobile] = useState('')
  const [selectedDomains, setSelectedDomains] = useState<string[]>([])
  const [currentPw, setCurrentPw] = useState('')
  const [newPw, setNewPw] = useState('')
  const [pwMsg, setPwMsg] = useState<string | null>(null)
  const [pwErr, setPwErr] = useState<string | null>(null)

  const { data: profileData } = useQuery({
    queryKey: ['profile', 'me'],
    queryFn: async () => {
      const { data } = await apiClient.get<{
        fullName: string
        email: string
        mobileNumber: string
        avatarUrl?: string
        preferredDomains: string[]
      }>('/api/v1/profile/me')
      return data
    },
    enabled: authenticated,
  })

  useEffect(() => {
    if (profileData) {
      setEditName(profileData.fullName || '')
      setEditMobile(profileData.mobileNumber || '')
      setSelectedDomains(profileData.preferredDomains || [])
    }
  }, [profileData])

  const saveProfileMutation = useMutation({
    mutationFn: async (payload: {
      fullName?: string
      mobileNumber?: string
      preferredDomains?: string[]
    }) => {
      const { data } = await apiClient.put('/api/v1/profile/me', payload)
      return data
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['profile', 'me'] })
      showToast({
        title: 'Profile & Preferences Updated',
        description: 'Your GoldenLife profile and domain preferences have been saved.',
        variant: 'success',
      })
      setShowEditProfile(false)
    },
  })

  const toggleDomainPref = (slug: string) => {
    setSelectedDomains((prev) =>
      prev.includes(slug) ? prev.filter((s) => s !== slug) : [...prev, slug],
    )
  }

  const { data: orders = [] } = useQuery({
    queryKey: ['dashboard', 'orders'],
    queryFn: async () => {
      const { data } = await apiClient.get<OrderSummary[]>('/api/orders')
      return data
    },
    enabled: authenticated,
  })

  const { data: membership } = useQuery({
    queryKey: ['dashboard', 'membership'],
    queryFn: ({ signal }) => membershipService.getMyMembership(signal),
    enabled: authenticated,
  })

  const { data: assistanceRequests = [] } = useQuery({
    queryKey: ['dashboard', 'assistance-requests'],
    queryFn: async () => {
      const { data } = await apiClient.get<AssistanceRequestRow[]>('/api/assistance/requests/me')
      return data
    },
    enabled: authenticated,
  })

  async function handleChangePassword(e: React.FormEvent) {
    e.preventDefault()
    setPwMsg(null)
    setPwErr(null)
    try {
      const msg = await authService.changePassword(currentPw, newPw)
      setPwMsg(msg)
      setCurrentPw('')
      setNewPw('')
    } catch (err: unknown) {
      const apiErr = err as { message?: string }
      setPwErr(apiErr?.message || 'Unable to change password.')
    }
  }

  return (
    <div className="mx-auto max-w-6xl px-4 py-10 sm:px-6 lg:px-8 lg:py-12">
      <div className="flex flex-wrap items-center justify-between gap-4 border-b border-border pb-6">
        <div>
          <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
            {authenticated && user ? `Welcome, ${user.fullName}` : 'My Account'}
          </h1>
          <p className="mt-1.5 text-sm text-muted-foreground">
            Manage your profile, orders, cart, wishlist, membership, and assistance requests.
          </p>
        </div>
        {authenticated ? (
          <Button variant="outline" size="sm" className="gap-2" onClick={() => void logout()}>
            <LogOut className="h-4 w-4" />
            <span>Sign Out</span>
          </Button>
        ) : (
          <div className="flex gap-2">
            <Link to="/login">
              <Button size="sm">Sign In</Button>
            </Link>
            <Link to="/register">
              <Button variant="outline" size="sm">
                Create Account
              </Button>
            </Link>
          </div>
        )}
      </div>

      {/* Preferred Domains Section */}
      {authenticated && (
        <div id="preferences" className="mt-8 rounded-xl border border-border bg-card p-6">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-2">
              <Sparkles className="h-5 w-5 text-[#D9A321]" />
              <div>
                <h2 className="font-display text-lg font-bold text-foreground">
                  Preferred GoldenLife Domains
                </h2>
                <p className="text-xs text-muted-foreground">
                  Select multiple areas of interest to personalize your dashboard recommendations.
                  All domains remain accessible at all times.
                </p>
              </div>
            </div>
            <Button
              size="sm"
              disabled={saveProfileMutation.isPending}
              onClick={() =>
                saveProfileMutation.mutate({
                  preferredDomains: selectedDomains,
                })
              }
            >
              {saveProfileMutation.isPending ? 'Saving...' : 'Save Preferences'}
            </Button>
          </div>

          <div className="mt-4 grid gap-2.5 sm:grid-cols-2 lg:grid-cols-4">
            {GOLDENLIFE_DOMAINS.map((dom) => {
              const selected = selectedDomains.includes(dom.slug)
              return (
                <button
                  key={dom.slug}
                  type="button"
                  onClick={() => toggleDomainPref(dom.slug)}
                  className={`flex items-center justify-between gap-2 rounded-xl border px-3.5 py-2.5 text-left text-xs font-medium transition-all ${
                    selected
                      ? 'border-primary bg-primary/10 text-primary shadow-2xs'
                      : 'border-border bg-surface text-foreground hover:border-primary/40'
                  }`}
                >
                  <span>{dom.label}</span>
                  {selected && <Check className="h-4 w-4 shrink-0" />}
                </button>
              )
            })}
          </div>

          {selectedDomains.length > 0 && (
            <div className="mt-4 flex flex-wrap items-center gap-2 border-t border-border pt-3 text-xs">
              <span className="font-semibold text-muted-foreground">Recommended for you:</span>
              {GOLDENLIFE_DOMAINS.filter((d) => selectedDomains.includes(d.slug)).map((d) => (
                <Link
                  key={d.slug}
                  to={d.to}
                  className="rounded-full border border-[#D9A321]/50 bg-[#FFFDF7] px-3 py-1 font-medium text-[#14532D] hover:bg-primary hover:text-white"
                >
                  {d.label} →
                </Link>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Quick Summary Strip */}
      <div className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Link
          to="/orders"
          className="rounded-xl border border-border bg-card p-5 transition-colors hover:border-primary"
        >
          <Package className="h-5 w-5 text-primary" />
          <p className="mt-3 text-xs text-muted-foreground">Orders Placed</p>
          <p className="mt-1 font-display text-2xl font-bold text-foreground">
            {authenticated ? orders.length : '—'}
          </p>
        </Link>

        <Link
          to="/cart"
          className="rounded-xl border border-border bg-card p-5 transition-colors hover:border-primary"
        >
          <ShoppingBag className="h-5 w-5 text-primary" />
          <p className="mt-3 text-xs text-muted-foreground">Cart Items</p>
          <p className="mt-1 font-display text-2xl font-bold text-foreground">
            {cart?.itemCount ?? 0}
          </p>
        </Link>

        <Link
          to="/wishlist"
          className="rounded-xl border border-border bg-card p-5 transition-colors hover:border-primary"
        >
          <Heart className="h-5 w-5 text-primary" />
          <p className="mt-3 text-xs text-muted-foreground">Wishlist</p>
          <p className="mt-1 font-display text-2xl font-bold text-foreground">{wishlistCount}</p>
        </Link>

        <Link
          to="/assistance/my-requests"
          className="rounded-xl border border-border bg-card p-5 transition-colors hover:border-primary"
        >
          <ClipboardList className="h-5 w-5 text-primary" />
          <p className="mt-3 text-xs text-muted-foreground">Assistance Requests</p>
          <p className="mt-1 font-display text-2xl font-bold text-foreground">
            {authenticated ? assistanceRequests.length : '—'}
          </p>
        </Link>
      </div>

      <div className="mt-8 grid gap-6 lg:grid-cols-2">
        {/* Profile & Security */}
        <div className="rounded-xl border border-border bg-card p-6">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <User className="h-5 w-5 text-primary" />
              <h2 className="font-display text-base font-bold text-foreground">
                Profile &amp; Security
              </h2>
            </div>
            {authenticated && (
              <div className="flex flex-wrap gap-1.5">
                <Button
                  variant="ghost"
                  size="sm"
                  className="gap-1.5 text-xs"
                  onClick={() => setShowEditProfile((v) => !v)}
                >
                  <Pencil className="h-3.5 w-3.5" />
                  <span>Edit Profile</span>
                </Button>
                <Button
                  variant="ghost"
                  size="sm"
                  className="gap-1.5 text-xs"
                  onClick={() => setShowChangePw((v) => !v)}
                >
                  <KeyRound className="h-3.5 w-3.5" />
                  <span>Change Password</span>
                </Button>
              </div>
            )}
          </div>

          {authenticated && user ? (
            <div className="mt-3 space-y-1.5 text-sm text-muted-foreground">
              <p className="font-semibold text-foreground">
                {profileData?.fullName || user.fullName}
              </p>
              <p>{profileData?.email || user.email}</p>
              <p>{profileData?.mobileNumber || user.mobileNumber}</p>
              <p className="text-xs font-medium text-primary">
                Account Status: {user.accountStatus}
              </p>

              {showEditProfile && (
                <form
                  onSubmit={(e) => {
                    e.preventDefault()
                    saveProfileMutation.mutate({
                      fullName: editName,
                      mobileNumber: editMobile,
                      preferredDomains: selectedDomains,
                    })
                  }}
                  id="edit"
                  className="mt-4 space-y-3 rounded-lg border border-border bg-surface p-4"
                >
                  <input
                    type="text"
                    required
                    value={editName}
                    onChange={(e) => setEditName(e.target.value)}
                    placeholder="Full Name"
                    className="h-9 w-full rounded-md border border-input bg-background px-3 text-xs"
                  />
                  <input
                    type="text"
                    required
                    value={editMobile}
                    onChange={(e) => setEditMobile(e.target.value)}
                    placeholder="Mobile Number"
                    className="h-9 w-full rounded-md border border-input bg-background px-3 text-xs"
                  />
                  <Button type="submit" size="sm" disabled={saveProfileMutation.isPending}>
                    Save Profile
                  </Button>
                </form>
              )}

              {showChangePw && (
                <form
                  onSubmit={handleChangePassword}
                  className="mt-4 space-y-3 rounded-lg border border-border bg-surface p-4"
                >
                  <input
                    type="password"
                    required
                    value={currentPw}
                    onChange={(e) => setCurrentPw(e.target.value)}
                    placeholder="Current password"
                    className="h-9 w-full rounded-md border border-input bg-background px-3 text-xs"
                  />
                  <input
                    type="password"
                    required
                    minLength={8}
                    value={newPw}
                    onChange={(e) => setNewPw(e.target.value)}
                    placeholder="New password (min 8 chars)"
                    className="h-9 w-full rounded-md border border-input bg-background px-3 text-xs"
                  />
                  {pwErr && <p className="text-xs text-destructive">{pwErr}</p>}
                  {pwMsg && <p className="text-xs text-primary">{pwMsg}</p>}
                  <Button type="submit" size="sm">
                    Update Password
                  </Button>
                </form>
              )}
            </div>
          ) : (
            <p className="mt-2 text-sm text-muted-foreground">
              Sign in to view your profile, order history, and active assistance inquiries.
            </p>
          )}
        </div>

        {/* Membership Status */}
        <div className="rounded-xl border border-border bg-card p-6">
          <div className="flex items-center gap-2">
            <Crown className="h-5 w-5 text-primary" />
            <h2 className="font-display text-base font-bold text-foreground">
              GoldenLife Membership
            </h2>
          </div>
          {authenticated && membership ? (
            <div className="mt-3 space-y-1.5 text-sm">
              <p className="font-semibold text-foreground">{membership.planName}</p>
              <p className="text-xs font-medium text-primary">Status: {membership.status}</p>
              <Link to="/membership" className="mt-3 inline-block">
                <Button variant="outline" size="sm">
                  Open Membership Portal
                </Button>
              </Link>
            </div>
          ) : (
            <div className="mt-2">
              <p className="text-sm text-muted-foreground">
                No active membership yet. Unlock member savings and priority 6-domain assistance.
              </p>
              <Link to="/membership" className="mt-4 inline-block">
                <Button variant="outline" size="sm">
                  Explore Membership Plans
                </Button>
              </Link>
            </div>
          )}
        </div>

        {/* Recent Orders */}
        <div className="rounded-xl border border-border bg-card p-6">
          <div className="flex items-center justify-between">
            <h2 className="font-display text-base font-bold text-foreground">Recent Orders</h2>
            <Link to="/orders" className="text-xs font-semibold text-primary hover:underline">
              View All
            </Link>
          </div>
          {!authenticated ? (
            <p className="mt-2 text-sm text-muted-foreground">Sign in to view your orders.</p>
          ) : orders.length === 0 ? (
            <div className="mt-3">
              <p className="text-sm text-muted-foreground">
                No orders yet. Explore our products and discover your everyday essentials.
              </p>
              <Link to="/shop" className="mt-3 inline-block">
                <Button variant="outline" size="sm">
                  Browse Marketplace
                </Button>
              </Link>
            </div>
          ) : (
            <div className="mt-3 space-y-2.5">
              {orders.slice(0, 3).map((o) => (
                <div
                  key={o.id}
                  className="flex items-center justify-between rounded-lg border border-border bg-surface px-3 py-2 text-xs"
                >
                  <div>
                    <p className="font-semibold text-foreground">{o.orderNumber}</p>
                    <p className="text-muted-foreground">{o.status}</p>
                  </div>
                  <span className="font-bold text-foreground">
                    {formatCurrency(o.payableTotal, o.currency)}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Recent Assistance Requests */}
        <div className="rounded-xl border border-border bg-card p-6">
          <div className="flex items-center justify-between">
            <h2 className="font-display text-base font-bold text-foreground">
              Assistance Inquiries
            </h2>
            <Link
              to="/assistance/my-requests"
              className="text-xs font-semibold text-primary hover:underline"
            >
              Track Requests
            </Link>
          </div>
          {!authenticated ? (
            <p className="mt-2 text-sm text-muted-foreground">
              Sign in to track your assistance hub inquiries.
            </p>
          ) : assistanceRequests.length === 0 ? (
            <div className="mt-3">
              <p className="text-sm text-muted-foreground">
                No assistance requests submitted yet. Explore Insurance, Real Estate, Education, Healthcare, Business, or Employment.
              </p>
              <Link to="/assistance" className="mt-3 inline-block">
                <Button variant="outline" size="sm" className="gap-1.5">
                  <Bookmark className="h-3.5 w-3.5" />
                  <span>Explore Assistance Hub</span>
                </Button>
              </Link>
            </div>
          ) : (
            <div className="mt-3 space-y-2.5">
              {assistanceRequests.slice(0, 3).map((r) => (
                <div
                  key={r.id}
                  className="flex items-center justify-between rounded-lg border border-border bg-surface px-3 py-2 text-xs"
                >
                  <div>
                    <p className="font-semibold text-foreground">{r.subject}</p>
                    <p className="text-muted-foreground uppercase">{r.domain}</p>
                  </div>
                  <span className="font-semibold text-primary">{r.status}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
