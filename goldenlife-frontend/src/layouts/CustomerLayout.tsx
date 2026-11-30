import { useState, type FormEvent } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import {
  ChevronDown,
  Crown,
  Heart,
  Headset,
  LogOut,
  Menu,
  Package,
  Search,
  Settings,
  ShoppingBag,
  Sparkles,
  User,
  X,
} from 'lucide-react'
import { cn } from '@/lib/utils'
import { Button } from '@/components/ui/button'
import { GoldenLifeLogo } from '@/components/common/GoldenLifeLogo'
import { useAuth } from '@/hooks/useAuth'
import { useDomains } from '@/hooks/useCatalogue'
import { useCart } from '@/hooks/useCart'
import { useWishlist } from '@/hooks/useWishlist'
import { apiClient } from '@/services/api/client'

const CURRENT_YEAR = new Date().getFullYear()

const eightCategories = [
  { name: 'Beverages', slug: 'beverages' },
  { name: 'Fruits', slug: 'fruits' },
  { name: 'Oil', slug: 'oil' },
  { name: 'Pulses', slug: 'pulses' },
  { name: 'Rice', slug: 'rice' },
  { name: 'Snacks & Biscuits', slug: 'snacks-biscuits' },
  { name: 'Spices', slug: 'spices' },
  { name: 'Vegetables', slug: 'vegetables' },
]

export function CustomerLayout() {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false)
  const [searchOpen, setSearchOpen] = useState(false)
  const [categoriesDropdownOpen, setCategoriesDropdownOpen] = useState(false)
  const [profileMenuOpen, setProfileMenuOpen] = useState(false)
  const [searchQuery, setSearchQuery] = useState('')
  const navigate = useNavigate()

  const { authenticated, user, logout } = useAuth()
  const { data: profileData } = useQuery({
    queryKey: ['profile', 'me'],
    queryFn: async () => {
      const { data } = await apiClient.get<{ avatarUrl?: string; fullName?: string; email?: string }>(
        '/api/v1/profile/me',
      )
      return data
    },
    enabled: authenticated,
    retry: false,
  })
  const { data: domains = [] } = useDomains()
  const { data: cart } = useCart()
  const { count: wishlistCount } = useWishlist()

  const cartItemCount = cart?.itemCount ?? 0

  function handleSearchSubmit(e: FormEvent) {
    e.preventDefault()
    const trimmed = searchQuery.trim()
    setSearchOpen(false)
    setMobileMenuOpen(false)
    navigate(trimmed ? `/shop?q=${encodeURIComponent(trimmed)}` : '/shop')
  }

  const navLinkClass = ({ isActive }: { isActive: boolean }) =>
    cn(
      'rounded-full px-3.5 py-1.5 text-sm font-medium transition-colors',
      isActive
        ? 'bg-primary text-primary-foreground shadow-2xs'
        : 'text-foreground/85 hover:bg-surface hover:text-primary',
    )

  return (
    <div className="flex min-h-screen flex-col bg-background text-foreground">
      {/* Slim Premium Announcement Bar */}
      <div className="bg-primary text-primary-foreground">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-2 text-xs font-medium tracking-wide sm:px-6 lg:px-8">
          <span>
            Welcome to <span className="font-semibold text-gold-luxury">GoldenLife</span> — Nature&apos;s Finest Everyday Essentials &amp; Membership
          </span>
          <span className="hidden text-[11px] text-primary-foreground/80 md:inline">
            Live Better &bull; Live Smarter &bull; Live GoldenLife
          </span>
        </div>
      </div>

      {/* Sticky Main Navigation Header */}
      <header className="gl-glass-header sticky top-0 z-40 border-b border-border">
        <div className="mx-auto flex h-18 max-w-7xl items-center justify-between gap-4 px-4 sm:px-6 lg:px-8">
          {/* Left: Brand Logo */}
          <div className="flex items-center gap-3">
            <Button
              variant="ghost"
              size="icon"
              className="lg:hidden"
              onClick={() => setMobileMenuOpen((prev) => !prev)}
              aria-label="Toggle navigation menu"
            >
              {mobileMenuOpen ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
            </Button>

            <GoldenLifeLogo to="/" />
          </div>

          {/* Center: Navigation Links */}
          <nav className="hidden items-center gap-1 lg:flex" aria-label="Customer navigation">
            <NavLink to="/" end className={navLinkClass}>
              Home
            </NavLink>

            {/* Categories Dropdown */}
            <div
              className="relative"
              onMouseEnter={() => setCategoriesDropdownOpen(true)}
              onMouseLeave={() => setCategoriesDropdownOpen(false)}
            >
              <NavLink
                to="/categories"
                className={({ isActive }) =>
                  cn(
                    'inline-flex items-center gap-1 rounded-lg px-3 py-2 text-sm font-medium transition-colors',
                    isActive
                      ? 'bg-accent text-primary font-semibold'
                      : 'text-foreground/80 hover:bg-surface hover:text-primary',
                  )
                }
              >
                <span>Categories</span>
                <ChevronDown className="h-3.5 w-3.5 opacity-70" />
              </NavLink>

              {categoriesDropdownOpen && (
                <div className="absolute left-0 top-full z-50 w-64 pt-1.5">
                  <div className="rounded-xl border border-border bg-card p-2 shadow-lg">
                    <p className="px-3 py-1.5 text-[10px] font-semibold uppercase tracking-wider text-muted-foreground">
                      Product Categories
                    </p>
                    <div className="grid grid-cols-1 gap-0.5">
                      {eightCategories.map((cat) => (
                        <Link
                          key={cat.slug}
                          to={`/categories/${cat.slug}`}
                          onClick={() => setCategoriesDropdownOpen(false)}
                          className="rounded-lg px-3 py-2 text-sm text-foreground transition-colors hover:bg-accent hover:text-primary"
                        >
                          {cat.name}
                        </Link>
                      ))}
                    </div>
                    {domains.length > 0 && (
                      <div className="mt-1.5 border-t border-border pt-1.5">
                        <p className="px-3 py-1 text-[10px] font-semibold uppercase tracking-wider text-muted-foreground">
                          Live Domains
                        </p>
                        {domains.map((domain) => (
                          <Link
                            key={domain.id}
                            to={`/shop/${domain.slug}`}
                            onClick={() => setCategoriesDropdownOpen(false)}
                            className="block rounded-lg px-3 py-1.5 text-xs font-medium text-primary hover:bg-accent"
                          >
                            {domain.name}
                          </Link>
                        ))}
                      </div>
                    )}
                  </div>
                </div>
              )}
            </div>

            <NavLink to="/shop" className={navLinkClass}>
              Products
            </NavLink>
            <NavLink to="/assistance" className={navLinkClass}>
              Assistance Hub
            </NavLink>
            <NavLink to="/membership" className={navLinkClass}>
              Membership
            </NavLink>
            <NavLink to="/support#about" className={navLinkClass}>
              About Us
            </NavLink>
            <NavLink to="/support" end className={navLinkClass}>
              Contact
            </NavLink>
          </nav>

          {/* Right: Search, Wishlist, Cart, Account */}
          <div className="flex items-center gap-1 sm:gap-2">
            <Button
              variant="ghost"
              size="icon"
              onClick={() => setSearchOpen((prev) => !prev)}
              aria-label="Search products"
            >
              <Search className="h-5 w-5 text-foreground" />
            </Button>

            <Link to="/wishlist" aria-label="Wishlist">
              <Button variant="ghost" size="icon" className="relative">
                <Heart className="h-5 w-5 text-foreground" />
                {wishlistCount > 0 && (
                  <span className="absolute -right-0.5 -top-0.5 flex h-4 min-w-4 items-center justify-center rounded-full bg-gold px-1 text-[10px] font-bold text-foreground">
                    {wishlistCount}
                  </span>
                )}
              </Button>
            </Link>

            <Link to="/cart" aria-label="Shopping cart">
              <Button variant="outline" size="sm" className="relative gap-2 rounded-xl border-border">
                <ShoppingBag className="h-4 w-4 text-primary" />
                <span className="hidden sm:inline">Cart</span>
                <span className="tabular-nums inline-flex h-5 min-w-5 items-center justify-center rounded-full bg-primary px-1.5 text-[11px] font-semibold text-primary-foreground">
                  {cartItemCount}
                </span>
              </Button>
            </Link>

            {!authenticated ? (
              <div className="flex items-center gap-1.5">
                <Link to="/login">
                  <Button variant="ghost" size="sm" className="rounded-xl text-xs sm:text-sm">
                    Sign In
                  </Button>
                </Link>
                <Link to="/register">
                  <Button variant="default" size="sm" className="rounded-xl text-xs sm:text-sm">
                    Sign Up
                  </Button>
                </Link>
              </div>
            ) : (
              <div className="relative">
                <button
                  type="button"
                  onClick={() => setProfileMenuOpen((p) => !p)}
                  className="flex items-center gap-2 rounded-full border border-border bg-card py-1 pl-1.5 pr-3 text-xs font-semibold text-foreground transition-colors hover:border-primary/40 hover:bg-surface"
                >
                  {profileData?.avatarUrl ? (
                    <img
                      src={profileData.avatarUrl}
                      alt={user?.fullName || 'Profile'}
                      className="h-7 w-7 rounded-full object-cover"
                    />
                  ) : (
                    <span className="flex h-7 w-7 items-center justify-center rounded-full bg-primary text-xs font-bold text-primary-foreground">
                      {(user?.fullName || 'G').charAt(0).toUpperCase()}
                    </span>
                  )}
                  <span className="hidden max-w-[110px] truncate sm:inline">
                    {user?.fullName || 'Account'}
                  </span>
                  <ChevronDown className="h-3.5 w-3.5 text-muted-foreground" />
                </button>

                {profileMenuOpen && (
                  <div
                    className="absolute right-0 mt-2 w-64 overflow-hidden rounded-2xl border border-border bg-card shadow-xl z-50"
                    onMouseLeave={() => setProfileMenuOpen(false)}
                  >
                    <div className="border-b border-border bg-surface/60 px-4 py-3">
                      <p className="truncate text-sm font-bold text-foreground">
                        {profileData?.fullName || user?.fullName}
                      </p>
                      <p className="truncate text-xs text-muted-foreground">
                        {profileData?.email || user?.email}
                      </p>
                    </div>
                    <div className="p-1.5 text-xs">
                      <Link
                        to="/account"
                        onClick={() => setProfileMenuOpen(false)}
                        className="flex items-center gap-2.5 rounded-lg px-3 py-2 font-medium hover:bg-surface"
                      >
                        <User className="h-4 w-4 text-primary" />
                        My Account
                      </Link>
                      <Link
                        to="/orders"
                        onClick={() => setProfileMenuOpen(false)}
                        className="flex items-center gap-2.5 rounded-lg px-3 py-2 font-medium hover:bg-surface"
                      >
                        <Package className="h-4 w-4 text-primary" />
                        My Orders
                      </Link>
                      <Link
                        to="/membership"
                        onClick={() => setProfileMenuOpen(false)}
                        className="flex items-center gap-2.5 rounded-lg px-3 py-2 font-medium hover:bg-surface"
                      >
                        <Crown className="h-4 w-4 text-[#D9A321]" />
                        My Membership
                      </Link>
                      <Link
                        to="/wishlist"
                        onClick={() => setProfileMenuOpen(false)}
                        className="flex items-center gap-2.5 rounded-lg px-3 py-2 font-medium hover:bg-surface"
                      >
                        <Heart className="h-4 w-4 text-primary" />
                        My Wishlist
                      </Link>
                      <Link
                        to="/assistance/my-requests"
                        onClick={() => setProfileMenuOpen(false)}
                        className="flex items-center gap-2.5 rounded-lg px-3 py-2 font-medium hover:bg-surface"
                      >
                        <Headset className="h-4 w-4 text-primary" />
                        My Assistance Requests
                      </Link>
                      <Link
                        to="/account#preferences"
                        onClick={() => setProfileMenuOpen(false)}
                        className="flex items-center gap-2.5 rounded-lg px-3 py-2 font-medium hover:bg-surface"
                      >
                        <Sparkles className="h-4 w-4 text-[#D9A321]" />
                        Preferred Domains
                      </Link>
                      <Link
                        to="/account#edit"
                        onClick={() => setProfileMenuOpen(false)}
                        className="flex items-center gap-2.5 rounded-lg px-3 py-2 font-medium hover:bg-surface"
                      >
                        <Settings className="h-4 w-4 text-muted-foreground" />
                        Edit Profile
                      </Link>
                      <div className="my-1 border-t border-border" />
                      <button
                        type="button"
                        onClick={() => {
                          setProfileMenuOpen(false)
                          void logout()
                          navigate('/')
                        }}
                        className="flex w-full items-center gap-2.5 rounded-lg px-3 py-2 font-semibold text-destructive hover:bg-destructive/10"
                      >
                        <LogOut className="h-4 w-4" />
                        Logout
                      </button>
                    </div>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>

        {/* Expandable Search Bar */}
        {searchOpen && (
          <div className="border-t border-border bg-card px-4 py-3 sm:px-6 lg:px-8">
            <form
              onSubmit={handleSearchSubmit}
              className="mx-auto flex max-w-2xl items-center gap-2"
            >
              <div className="relative flex-1">
                <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                <input
                  type="search"
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  placeholder="Search beverages, pulses, rice, spices, oils..."
                  className="h-10 w-full rounded-xl border border-input bg-background pl-9 pr-3 text-sm text-foreground placeholder:text-muted-foreground focus:border-primary focus:outline-none"
                  autoFocus
                />
              </div>
              <Button type="submit" size="sm" className="rounded-xl">
                Search
              </Button>
              <Button
                type="button"
                variant="ghost"
                size="icon"
                onClick={() => setSearchOpen(false)}
                aria-label="Close search"
              >
                <X className="h-4 w-4" />
              </Button>
            </form>
          </div>
        )}

        {/* Mobile Collapsible Navigation */}
        {mobileMenuOpen && (
          <nav
            className="border-t border-border bg-card px-4 py-4 lg:hidden"
            aria-label="Mobile customer navigation"
          >
            <form onSubmit={handleSearchSubmit} className="mb-3 flex items-center gap-2">
              <input
                type="search"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search GoldenLife..."
                className="h-10 flex-1 rounded-xl border border-input bg-background px-3 text-sm text-foreground placeholder:text-muted-foreground focus:border-primary focus:outline-none"
              />
              <Button type="submit" size="sm" className="rounded-xl">
                Go
              </Button>
            </form>
            <div className="flex flex-col gap-1">
              {[
                { label: 'Home', to: '/' },
                { label: 'Categories', to: '/categories' },
                { label: 'Products', to: '/shop' },
                { label: 'Membership', to: '/membership' },
                { label: 'Wishlist', to: '/wishlist' },
                { label: 'About Us', to: '/support#about' },
                { label: 'Contact', to: '/support' },
              ].map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  end={item.to === '/'}
                  onClick={() => setMobileMenuOpen(false)}
                  className={navLinkClass}
                >
                  {item.label}
                </NavLink>
              ))}
            </div>
          </nav>
        )}
      </header>

      {/* Main Content */}
      <main className="flex-1">
        <Outlet />
      </main>

      {/* Multi-Column Luxury Brand Footer */}
      <footer className="border-t border-border bg-surface">
        <div className="mx-auto max-w-7xl px-4 py-14 sm:px-6 lg:px-8">
          <div className="grid gap-10 sm:grid-cols-2 lg:grid-cols-6">
            <div className="lg:col-span-2">
              <GoldenLifeLogo to="/" />
              <p className="mt-4 max-w-sm text-sm leading-relaxed text-muted-foreground">
                Carefully selected everyday essentials—bringing quality, freshness, and thoughtful membership services to modern households.
              </p>
            </div>

            <div>
              <h3 className="font-sans text-xs font-semibold uppercase tracking-wider text-foreground">
                Quick Links
              </h3>
              <ul className="mt-4 space-y-2.5 text-sm text-muted-foreground">
                <li>
                  <Link to="/" className="transition-colors hover:text-primary">
                    Home
                  </Link>
                </li>
                <li>
                  <Link to="/shop" className="transition-colors hover:text-primary">
                    All Products
                  </Link>
                </li>
                <li>
                  <Link to="/membership" className="transition-colors hover:text-primary">
                    Membership
                  </Link>
                </li>
                <li>
                  <Link to="/about" className="transition-colors hover:text-primary">
                    About Us
                  </Link>
                </li>
                <li>
                  <Link to="/wishlist" className="transition-colors hover:text-primary">
                    Wishlist
                  </Link>
                </li>
              </ul>
            </div>

            <div>
              <h3 className="font-sans text-xs font-semibold uppercase tracking-wider text-foreground">
                Product Categories
              </h3>
              <ul className="mt-4 grid grid-cols-1 gap-2 text-sm text-muted-foreground">
                {eightCategories.map((cat) => (
                  <li key={cat.slug}>
                    <Link
                      to={`/categories/${cat.slug}`}
                      className="transition-colors hover:text-primary"
                    >
                      {cat.name}
                    </Link>
                  </li>
                ))}
              </ul>
            </div>

            <div>
              <h3 className="font-sans text-xs font-semibold uppercase tracking-wider text-foreground">
                Assistance Services
              </h3>
              <ul className="mt-4 space-y-2 text-sm text-muted-foreground">
                <li>
                  <Link to="/assistance/insurance" className="transition-colors hover:text-primary">
                    Insurance Assistance
                  </Link>
                </li>
                <li>
                  <Link to="/assistance/real-estate" className="transition-colors hover:text-primary">
                    Real Estate Assistance
                  </Link>
                </li>
                <li>
                  <Link to="/assistance/education" className="transition-colors hover:text-primary">
                    Education Assistance
                  </Link>
                </li>
                <li>
                  <Link to="/assistance/healthcare" className="transition-colors hover:text-primary">
                    Healthcare Assistance
                  </Link>
                </li>
                <li>
                  <Link to="/assistance/business" className="transition-colors hover:text-primary">
                    Small Business Support
                  </Link>
                </li>
                <li>
                  <Link to="/assistance/employment" className="transition-colors hover:text-primary">
                    Employment Assistance
                  </Link>
                </li>
              </ul>
            </div>

            <div>
              <h3 className="font-sans text-xs font-semibold uppercase tracking-wider text-foreground">
                Customer Support
              </h3>
              <ul className="mt-4 space-y-2.5 text-sm text-muted-foreground">
                <li>
                  <Link to="/membership" className="transition-colors hover:text-primary">
                    Membership Portal
                  </Link>
                </li>
                <li>
                  <Link to="/support" className="transition-colors hover:text-primary">
                    Contact Us
                  </Link>
                </li>
                <li>
                  <Link to="/orders" className="transition-colors hover:text-primary">
                    Order Management
                  </Link>
                </li>
                <li>
                  <Link to="/support#privacy" className="transition-colors hover:text-primary">
                    Privacy &amp; Terms
                  </Link>
                </li>
              </ul>
            </div>
          </div>

          <div className="mt-12 flex flex-col items-start justify-between gap-4 border-t border-border pt-6 text-xs text-muted-foreground sm:flex-row sm:items-center">
            <p>&copy; {CURRENT_YEAR} GoldenLife. All rights reserved.</p>
            <p className="text-gold-hover font-medium">
              Nature&apos;s Finest. Quality in Every Choice.
            </p>
          </div>
        </div>
      </footer>
    </div>
  )
}
