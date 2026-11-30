import { useState } from 'react'
import { Link, Outlet } from 'react-router-dom'
import { Crown, Menu, ShoppingBag } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { MembershipSidebar } from '@/features/membership/components/MembershipSidebar'
import { useCart } from '@/hooks/useCart'

export function MembershipLayout() {
  const [mobileOpen, setMobileOpen] = useState(false)
  const { data: cart } = useCart()

  return (
    <div className="flex min-h-screen bg-background text-foreground">
      {/* Persistent Left-Side Navigation Panel (Desktop) */}
      <aside className="hidden w-72 shrink-0 border-r border-border lg:block">
        <div className="sticky top-0 h-screen">
          <MembershipSidebar />
        </div>
      </aside>

      {/* Mobile Navigation Drawer */}
      {mobileOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden">
          <div
            className="fixed inset-0 bg-foreground/35 backdrop-blur-xs"
            onClick={() => setMobileOpen(false)}
          />
          <aside className="relative z-10 h-full w-72 max-w-[85vw] border-r border-border bg-card shadow-xl">
            <MembershipSidebar
              onNavigate={() => setMobileOpen(false)}
              onCloseMobile={() => setMobileOpen(false)}
            />
          </aside>
        </div>
      )}

      {/* Main Membership Portal Content */}
      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-border bg-card/95 px-4 backdrop-blur-sm sm:px-6">
          <div className="flex items-center gap-3">
            <Button
              variant="ghost"
              size="icon"
              className="lg:hidden"
              onClick={() => setMobileOpen(true)}
              aria-label="Open membership navigation"
            >
              <Menu className="h-5 w-5" />
            </Button>

            <div className="flex items-center gap-2">
              <span className="inline-flex h-7 w-7 items-center justify-center rounded-md bg-gold-soft text-gold">
                <Crown className="h-4 w-4" />
              </span>
              <div>
                <span className="font-display text-sm font-bold text-foreground">
                  Golden Life Membership &amp; Referral Portal
                </span>
                <p className="hidden text-[11px] text-muted-foreground sm:block">
                  FMCG | Shop | Membership | Services
                </p>
              </div>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <Link to="/cart">
              <Button variant="outline" size="sm" className="gap-1.5">
                <ShoppingBag className="h-4 w-4 text-primary" />
                <span className="hidden sm:inline">Cart</span>
                <span className="inline-flex h-5 min-w-5 items-center justify-center rounded-full bg-primary px-1.5 text-[11px] font-semibold text-primary-foreground">
                  {cart?.itemCount ?? 0}
                </span>
              </Button>
            </Link>
            <Link to="/shop">
              <Button variant="default" size="sm">
                Shop Storefront
              </Button>
            </Link>
          </div>
        </header>

        <main className="flex-1 p-4 sm:p-6 lg:p-8">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
