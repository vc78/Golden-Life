import { Link } from 'react-router-dom'
import {
  ArrowRight,
  Briefcase,
  Building2,
  Compass,
  Crown,
  GraduationCap,
  HeartPulse,
  Leaf,
  Shield,
  ShoppingBag,
  Wallet,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useHomepageConfig } from '@/hooks/useCatalogue'
import { HeroBannerCarousel } from '@/features/marketplace/components/HeroBannerCarousel'
import { DynamicSectionRenderer } from '@/features/marketplace/components/DynamicSectionRenderer'
import { UnavailableState } from '@/components/common/StateFeedback'
import { getCategoryImagePath } from '@/data/productImages'
import heroFmcgImg from '@/assets/hero-fmcg.jpg'

const ecosystemDomains = [
  {
    name: 'E-commerce & Everyday Essentials',
    description:
      'Shop across Beverages, Fruits, Oil, Pulses, Rice, Snacks & Biscuits, Spices, and Vegetables.',
    to: '/shop',
    icon: ShoppingBag,
    image: heroFmcgImg,
  },
  {
    name: 'Insurance Assistance',
    description:
      'Compare Health, Life, Vehicle, Home, Business & Travel plans and request advisor support.',
    to: '/assistance/insurance',
    icon: Shield,
  },
  {
    name: 'Real Estate Assistance',
    description:
      'Discover residential plots, houses, apartments, commercial spaces & rentals with map search.',
    to: '/assistance/real-estate',
    icon: Building2,
  },
  {
    name: 'Education Assistance',
    description:
      'Explore scholarships, government education schemes, admissions, courses, and exams.',
    to: '/assistance/education',
    icon: GraduationCap,
  },
  {
    name: 'Healthcare Assistance',
    description:
      'Locate nearby hospitals, clinics, specialists, diagnostic labs, pharmacies, and emergency care.',
    to: '/assistance/healthcare',
    icon: HeartPulse,
  },
  {
    name: 'Small Business Support',
    description:
      'Find MSME schemes, business loans, startup grants, GST support, and business consultants.',
    to: '/assistance/business',
    icon: Wallet,
  },
  {
    name: 'Employment Assistance',
    description:
      'Browse full-time, part-time, remote, government & fresher openings or post vacancies.',
    to: '/assistance/employment',
    icon: Briefcase,
  },
]

const eightCategories = [
  { slug: 'beverages', name: 'Beverages', subtitle: 'Teas, coffees & refreshments' },
  { slug: 'fruits', name: 'Fruits', subtitle: 'Fresh orchard selections' },
  { slug: 'oil', name: 'Oil', subtitle: 'Refined & cold-pressed oils' },
  { slug: 'pulses', name: 'Pulses', subtitle: 'Dals & whole legumes' },
  { slug: 'rice', name: 'Rice', subtitle: 'Basmati & daily staple grains' },
  { slug: 'snacks-biscuits', name: 'Snacks & Biscuits', subtitle: 'Biscuits, chips & namkeen' },
  { slug: 'spices', name: 'Spices', subtitle: 'Whole spices & masalas' },
  { slug: 'vegetables', name: 'Vegetables', subtitle: 'Daily kitchen produce' },
]

export function HomePage() {
  const { data: homepageConfig } = useHomepageConfig()

  const activeSections = (homepageConfig?.sections ?? [])
    .filter((s) => s.active)
    .sort((a, b) => a.displayOrder - b.displayOrder)

  return (
    <div className="bg-background">
      {/* Hero Section (Approved Reference Layout) */}
      <HeroBannerCarousel banners={homepageConfig?.banners} />

      {/* SECTION A: GOLDENLIFE ECOSYSTEM (7 Balanced Domains) */}
      <section className="mx-auto max-w-7xl px-4 py-16 sm:px-6 lg:px-8 lg:py-20">
        <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
          <div>
            <span className="text-xs font-semibold uppercase tracking-widest text-gold-hover">
              Unified Lifestyle Platform
            </span>
            <h2 className="mt-1.5 font-display text-3xl font-bold tracking-tight text-foreground sm:text-4xl">
              The GoldenLife Ecosystem
            </h2>
            <p className="mt-2 max-w-2xl text-sm text-muted-foreground sm:text-base">
              Seven integrated domains bringing everyday shopping, life opportunities, and verified assistance together.
            </p>
          </div>
          <Link
            to="/assistance"
            className="inline-flex items-center gap-1.5 text-sm font-semibold text-primary hover:underline"
          >
            <span>Open Assistance Hub</span>
            <ArrowRight className="h-4 w-4" />
          </Link>
        </div>

        <div className="mt-10 grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
          {ecosystemDomains.map((item) => {
            const Icon = item.icon
            return (
              <Link
                key={item.name}
                to={item.to}
                className="gl-card-luxury group flex flex-col justify-between overflow-hidden rounded-2xl p-6"
              >
                <div>
                  <div className="flex h-12 w-12 items-center justify-center rounded-xl border border-gold-border/70 bg-accent text-primary transition-colors group-hover:bg-primary group-hover:text-gold-luxury">
                    <Icon className="h-6 w-6" />
                  </div>
                  <h3 className="mt-4 font-display text-lg font-bold text-foreground group-hover:text-primary">
                    {item.name}
                  </h3>
                  <p className="mt-2 text-xs leading-relaxed text-muted-foreground">
                    {item.description}
                  </p>
                </div>

                <span className="mt-5 inline-flex items-center gap-1.5 text-xs font-semibold text-gold-hover">
                  <span>Explore</span>
                  <ArrowRight className="h-3.5 w-3.5 transition-transform group-hover:translate-x-0.5" />
                </span>
              </Link>
            )
          })}
        </div>
      </section>

      {/* SECTION B: SHOP BY CATEGORY (8 Categories with Real WebP Photography) */}
      <section className="border-t border-border bg-surface/60 py-16 lg:py-20">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
            <div>
              <span className="text-xs font-semibold uppercase tracking-widest text-gold-hover">
                Everyday Essentials
              </span>
              <h2 className="mt-1.5 font-display text-3xl font-bold tracking-tight text-foreground sm:text-4xl">
                Shop by Category
              </h2>
              <p className="mt-2 text-sm text-muted-foreground sm:text-base">
                Eight curated food and household categories with 96 product varieties.
              </p>
            </div>
            <Link
              to="/categories"
              className="inline-flex items-center gap-1.5 text-sm font-semibold text-primary hover:underline"
            >
              <span>All Categories</span>
              <ArrowRight className="h-4 w-4" />
            </Link>
          </div>

          <div className="mt-10 grid grid-cols-2 gap-4 sm:gap-6 md:grid-cols-3 lg:grid-cols-4">
            {eightCategories.map((cat) => (
              <Link
                key={cat.slug}
                to={`/categories/${cat.slug}`}
                className="gl-card-luxury group flex flex-col overflow-hidden rounded-2xl"
              >
                <div className="aspect-[4/3] w-full overflow-hidden bg-surface">
                  <img
                    src={getCategoryImagePath(cat.slug)}
                    alt={cat.name}
                    loading="lazy"
                    className="h-full w-full object-cover transition-transform duration-500 group-hover:scale-105"
                  />
                </div>
                <div className="flex flex-1 flex-col justify-between p-4 sm:p-5">
                  <div>
                    <h3 className="font-display text-base font-bold text-foreground group-hover:text-primary sm:text-lg">
                      {cat.name}
                    </h3>
                    <p className="mt-1 text-xs text-muted-foreground">{cat.subtitle}</p>
                  </div>
                  <span className="mt-3 inline-flex items-center gap-1 text-xs font-semibold text-gold-hover">
                    <span>12 Varieties</span>
                    <ArrowRight className="h-3.5 w-3.5 transition-transform group-hover:translate-x-0.5" />
                  </span>
                </div>
              </Link>
            ))}
          </div>
        </div>
      </section>

      {/* SECTION C: FEATURED PRODUCTS */}
      {activeSections.length > 0 ? (
        activeSections.map((section) => (
          <DynamicSectionRenderer key={section.id} section={section} />
        ))
      ) : (
        <section className="border-t border-border bg-card py-16">
          <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
            <UnavailableState
              title="Featured Products Unavailable"
              description="Featured products will populate here once connected to the GoldenLife product catalogue."
            />
          </div>
        </section>
      )}

      {/* SECTION D: ASSISTANCE HUB PROMOTION */}
      <section className="border-t border-border bg-surface/50 py-16">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="grid items-center gap-8 rounded-3xl border border-gold-border/80 bg-card p-8 shadow-xs sm:p-12 lg:grid-cols-12">
            <div className="lg:col-span-8">
              <span className="inline-flex items-center gap-2 text-xs font-semibold uppercase tracking-widest text-gold-hover">
                <Compass className="h-4 w-4" />
                <span>GoldenLife Assistance Hub</span>
              </span>
              <h2 className="mt-3 font-display text-3xl font-bold tracking-tight text-foreground sm:text-4xl">
                More Than Shopping. We&apos;re Here to Help You Grow.
              </h2>
              <p className="mt-3 max-w-2xl text-sm leading-relaxed text-muted-foreground sm:text-base">
                Discover essential services, trusted opportunities, and personalized assistance for every stage of life.
              </p>
            </div>
            <div className="flex lg:col-span-4 lg:justify-end">
              <Link to="/assistance">
                <Button size="lg" className="gap-2 rounded-full px-7">
                  <span>Explore Assistance Hub</span>
                  <ArrowRight className="h-4 w-4" />
                </Button>
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* SECTION E: MEMBERSHIP */}
      <section className="mx-auto max-w-7xl px-4 py-16 sm:px-6 lg:px-8">
        <div className="gl-green-luxury overflow-hidden rounded-3xl text-primary-foreground">
          <div className="grid items-center gap-8 p-8 sm:p-12 lg:grid-cols-12">
            <div className="lg:col-span-8">
              <div className="inline-flex items-center gap-2 rounded-full border border-gold/40 bg-white/10 px-3.5 py-1 text-xs font-semibold text-gold-luxury">
                <Crown className="h-3.5 w-3.5" />
                <span>GoldenLife Membership Portal</span>
              </div>
              <h2 className="mt-4 font-display text-2xl font-bold tracking-tight sm:text-3xl">
                Unlock Member Benefits, Kit Selection &amp; Referral Tracking
              </h2>
              <p className="mt-3 max-w-2xl text-sm leading-relaxed text-primary-foreground/85 sm:text-base">
                Access your membership status, eligible kit builder, protected benefit document library, service request tracker, and Refer &amp; Earn dashboard in one portal.
              </p>
            </div>
            <div className="flex flex-wrap gap-3 lg:col-span-4 lg:justify-end">
              <Link to="/membership">
                <Button size="lg" className="gl-btn-gold rounded-full px-7 font-semibold">
                  Open Membership Portal
                </Button>
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* SECTION F: BRAND STORY */}
      <section className="border-t border-border bg-card py-16 lg:py-20">
        <div className="mx-auto max-w-4xl px-4 text-center sm:px-6 lg:px-8">
          <span className="inline-flex items-center gap-1.5 text-xs font-semibold uppercase tracking-widest text-gold-hover">
            <Leaf className="h-3.5 w-3.5" />
            <span>The GoldenLife Vision</span>
          </span>
          <h2 className="mt-3 font-display text-3xl font-bold tracking-tight text-foreground sm:text-4xl">
            Bringing Everything That Matters, Together.
          </h2>
          <p className="mt-4 text-sm leading-relaxed text-muted-foreground sm:text-base">
            GoldenLife is designed around modern households—combining everyday pantry and household shopping with transparent membership plans and six specialized life-assistance platforms under one trusted roof.
          </p>
          <div className="mt-8 flex justify-center gap-3">
            <Link to="/support#about">
              <Button variant="outline" className="rounded-full px-6">
                About GoldenLife
              </Button>
            </Link>
            <Link to="/shop">
              <Button className="rounded-full px-6">Explore Storefront</Button>
            </Link>
          </div>
        </div>
      </section>
    </div>
  )
}
