import { useState } from 'react'
import { Link, Navigate, NavLink, Outlet } from 'react-router-dom'
import {
  ArrowLeft,
  BarChart3,
  Bell,
  Boxes,
  ClipboardList,
  Crown,
  FolderTree,
  Headset,
  LayoutDashboard,
  Leaf,
  LogOut,
  Menu,
  Package,
  Settings,
  ShieldCheck,
  Star,
  Tag,
  Users,
  X,
} from 'lucide-react'
import { cn } from '@/lib/utils'
import { Button } from '@/components/ui/button'
import { useAuth } from '@/hooks/useAuth'
import {
  hasModulePermission,
  useAdminNotifications,
  useMyAdminProfile,
} from '@/hooks/useAdminEnterprise'
import type { AdminModuleCode } from '@/services/admin/adminEnterpriseService'

interface AdminNavItem {
  label: string
  to: string
  moduleCode: AdminModuleCode
  icon: React.ComponentType<{ className?: string }>
  end?: boolean
}

const adminNavItems: AdminNavItem[] = [
  { label: 'Dashboard', to: '/admin/dashboard', moduleCode: 'DASHBOARD', icon: LayoutDashboard, end: true },
  { label: 'Products', to: '/admin/products', moduleCode: 'PRODUCTS', icon: Package },
  { label: 'Categories', to: '/admin/categories', moduleCode: 'CATEGORIES', icon: FolderTree },
  { label: 'Inventory', to: '/admin/inventory', moduleCode: 'INVENTORY', icon: Boxes },
  { label: 'Orders', to: '/admin/orders', moduleCode: 'ORDERS', icon: ClipboardList },
  { label: 'Customers', to: '/admin/customers', moduleCode: 'CUSTOMERS', icon: Users },
  { label: 'Memberships', to: '/admin/memberships', moduleCode: 'MEMBERSHIPS', icon: Crown },
  { label: 'Assistant Hub', to: '/admin/assistance', moduleCode: 'ASSISTANCE', icon: Headset },
  { label: 'Reports & Analytics', to: '/admin/reports', moduleCode: 'REPORTS', icon: BarChart3 },
  { label: 'Coupons & Promotions', to: '/admin/coupons', moduleCode: 'COUPONS', icon: Tag },
  { label: 'Reviews', to: '/admin/reviews', moduleCode: 'REVIEWS', icon: Star },
  { label: 'Settings', to: '/admin/settings', moduleCode: 'SETTINGS', icon: Settings },
]

export function AdminLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const [notifOpen, setNotifOpen] = useState(false)
  const { authenticated, isAdmin, user, logout } = useAuth()
  const { data: profile } = useMyAdminProfile()
  const { data: notifications } = useAdminNotifications()

  if (!authenticated || !isAdmin) {
    return <Navigate to="/admin/login" replace />
  }

  const visibleNavItems = adminNavItems.filter((item) =>
    profile ? hasModulePermission(profile, item.moduleCode, 'view') : item.moduleCode === 'DASHBOARD',
  )

  const sidebarContent = (
    <div className="flex h-full flex-col bg-card">
      <div className="flex h-16 items-center justify-between border-b border-border px-4">
        <Link to="/admin" className="flex items-center gap-2.5">
          <span className="flex h-8 w-8 items-center justify-center rounded-md bg-primary text-primary-foreground">
            <Leaf className="h-4 w-4" />
          </span>
          <div className="flex flex-col">
            <span className="font-display text-sm font-bold text-primary">GoldenLife</span>
            <span className="text-[11px] font-medium text-muted-foreground">
              {profile?.superAdmin ? 'Super Admin Console' : 'Admin Console'}
            </span>
          </div>
        </Link>
        <Button
          variant="ghost"
          size="icon"
          className="lg:hidden"
          onClick={() => setSidebarOpen(false)}
          aria-label="Close sidebar"
        >
          <X className="h-5 w-5" />
        </Button>
      </div>

      <nav className="flex-1 space-y-1 overflow-y-auto p-3" aria-label="Admin sidebar">
        {visibleNavItems.map((item) => {
          const Icon = item.icon
          return (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              onClick={() => setSidebarOpen(false)}
              className={({ isActive }) =>
                cn(
                  'flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium transition-colors',
                  isActive
                    ? 'bg-primary text-primary-foreground'
                    : 'text-muted-foreground hover:bg-surface hover:text-foreground',
                )
              }
            >
              <Icon className="h-4 w-4 shrink-0" />
              <span>{item.label}</span>
            </NavLink>
          )
        })}
      </nav>

      <div className="space-y-1 border-t border-border p-3">
        <Link
          to="/"
          className="flex items-center gap-2 rounded-md px-3 py-2 text-sm font-medium text-muted-foreground transition-colors hover:bg-surface hover:text-foreground"
        >
          <ArrowLeft className="h-4 w-4" />
          <span>Back to Storefront</span>
        </Link>
        <button
          type="button"
          onClick={() => void logout()}
          className="flex w-full items-center gap-2 rounded-md px-3 py-2 text-sm font-medium text-destructive transition-colors hover:bg-destructive/10"
        >
          <LogOut className="h-4 w-4" />
          <span>Sign Out</span>
        </button>
      </div>
    </div>
  )

  return (
    <div className="flex min-h-screen bg-surface text-foreground">
      <aside className="hidden w-64 shrink-0 border-r border-border lg:block">
        <div className="sticky top-0 h-screen">{sidebarContent}</div>
      </aside>

      {sidebarOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden">
          <div
            className="fixed inset-0 bg-foreground/30 backdrop-blur-xs"
            onClick={() => setSidebarOpen(false)}
          />
          <aside className="relative z-10 w-64 border-r border-border bg-card shadow-lg">
            {sidebarContent}
          </aside>
        </div>
      )}

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-border bg-card px-4 sm:px-6">
          <div className="flex items-center gap-3">
            <Button
              variant="ghost"
              size="icon"
              className="lg:hidden"
              onClick={() => setSidebarOpen(true)}
              aria-label="Open sidebar"
            >
              <Menu className="h-5 w-5" />
            </Button>
            <span className="font-display text-sm font-semibold text-foreground">
              Enterprise Administration
            </span>
          </div>

          <div className="flex items-center gap-3">
            {/* Live Notifications */}
            <div className="relative">
              <Button
                variant="ghost"
                size="icon"
                onClick={() => setNotifOpen((p) => !p)}
                aria-label="Admin notifications"
                className="relative"
              >
                <Bell className="h-4 w-4" />
                {(notifications?.length ?? 0) > 0 && (
                  <span className="absolute right-1.5 top-1.5 h-2 w-2 rounded-full bg-amber-500" />
                )}
              </Button>

              {notifOpen && (
                <div className="absolute right-0 mt-2 w-72 rounded-xl border border-border bg-card p-3 shadow-lg">
                  <p className="mb-2 text-xs font-bold text-foreground">Live Alerts</p>
                  {(notifications?.length ?? 0) === 0 ? (
                    <p className="text-xs text-muted-foreground">No pending alerts.</p>
                  ) : (
                    <div className="space-y-1.5">
                      {(notifications ?? []).map((n) => (
                        <Link
                          key={n.id}
                          to={n.to}
                          onClick={() => setNotifOpen(false)}
                          className="block rounded-lg border border-border bg-surface px-3 py-2 text-xs hover:border-primary/40"
                        >
                          <p className="font-semibold text-foreground">{n.title}</p>
                          <p className="text-[10px] text-muted-foreground">{n.module}</p>
                        </Link>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>

            {/* Role Badge */}
            <span
              className={`inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-[11px] font-bold ${
                profile?.superAdmin
                  ? 'bg-amber-500/15 text-amber-800'
                  : 'bg-primary/10 text-primary'
              }`}
            >
              <ShieldCheck className="h-3 w-3" />
              {profile?.superAdmin ? 'SUPER ADMIN' : 'ADMIN'}
            </span>

            <span className="hidden text-xs font-medium text-muted-foreground sm:inline">
              {profile?.fullName || user?.fullName}
            </span>
          </div>
        </header>

        <main className="flex-1 p-4 sm:p-6 lg:p-8">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
