import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  ArrowRight,
  Briefcase,
  Building2,
  ChevronLeft,
  ChevronRight,
  GraduationCap,
  HeartPulse,
  LayoutGrid,
  Shield,
  Sparkles,
  Wallet,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import { env } from '@/config/env'
import type { PromoBanner } from '@/types/catalogue'

interface HeroBannerCarouselProps {
  banners?: PromoBanner[]
}

const ASSISTANCE_DOMAINS = [
  {
    title: 'Insurance Assistance',
    description: 'Health, life and asset protection',
    to: '/assistance/insurance',
    icon: Shield,
  },
  {
    title: 'Real Estate Assistance',
    description: 'Homes, plots & rentals',
    to: '/assistance/real-estate',
    icon: Building2,
  },
  {
    title: 'Education Assistance',
    description: 'Scholarships & admissions',
    to: '/assistance/education',
    icon: GraduationCap,
  },
  {
    title: 'Healthcare Assistance',
    description: 'Hospitals, clinics & labs',
    to: '/assistance/healthcare',
    icon: HeartPulse,
  },
  {
    title: 'Small Business Support',
    description: 'MSME loans & GST guidance',
    to: '/assistance/business',
    icon: Wallet,
  },
  {
    title: 'Employment Assistance',
    description: 'Verified jobs & careers',
    to: '/assistance/employment',
    icon: Briefcase,
  },
]

export function resolveMediaUrl(url?: string): string {
  if (!url || url.includes('hero-goldenlife-ecosystem')) {
    return '/images/hero-family-fullbleed.jpg'
  }
  if (url.startsWith('/api/')) return `${env.apiBaseUrl}${url}`
  return url
}

export function HeroBannerCarousel({ banners }: HeroBannerCarouselProps) {
  const activeBanners = (banners ?? [])
    .filter((b) => b.active && !b.deleted)
    .sort((a, b) => a.displayOrder - b.displayOrder)

  const [currentIndex, setCurrentIndex] = useState(0)

  useEffect(() => {
    if (activeBanners.length <= 1) return
    const timer = window.setInterval(() => {
      setCurrentIndex((prev) => (prev + 1) % activeBanners.length)
    }, 7000)
    return () => window.clearInterval(timer)
  }, [activeBanners.length])

  const safeIndex = activeBanners.length > 0 ? currentIndex % activeBanners.length : 0
  const currentBanner = activeBanners[safeIndex]

  const isCustomCmsBanner =
    Boolean(currentBanner?.imageUrl) &&
    !currentBanner!.imageUrl!.includes('hero-goldenlife-ecosystem')

  const desktopBg = isCustomCmsBanner
    ? resolveMediaUrl(currentBanner?.imageUrl)
    : '/images/hero-family-fullbleed.jpg'

  const mobileBg =
    isCustomCmsBanner && currentBanner?.mobileImageUrl
      ? resolveMediaUrl(currentBanner.mobileImageUrl)
      : isCustomCmsBanner
        ? resolveMediaUrl(currentBanner?.imageUrl)
        : '/images/hero-family-mobile.jpg'

  const eyebrow = currentBanner?.campaignName || 'YOUR COMPLETE LIFE COMPANION'
  const description =
    currentBanner?.subtitle ||
    'From fresh groceries to essential services — GoldenLife is here for every need, every dream.'

  return (
    <section
      aria-label="GoldenLife Hero"
      className="relative w-full overflow-hidden border-b border-gold-border/60 bg-[#FAF7EE]"
    >
      {/* Mobile-Only Unobstructed Family Photograph Band */}
      <div className="relative h-[300px] w-full overflow-hidden sm:h-[380px] md:hidden">
        <img
          src={mobileBg}
          alt={currentBanner?.altText || 'GoldenLife family with fresh everyday essentials'}
          className="h-full w-full object-cover object-[center_20%]"
        />
        <div
          aria-hidden="true"
          className="absolute inset-x-0 bottom-0 h-20 bg-gradient-to-t from-[#FAF7EE] to-transparent"
        />
      </div>

      {/* Tablet & Desktop Full-Width Family Background */}
      <div className="relative hidden md:block md:min-h-[680px] lg:min-h-[750px] xl:min-h-[780px]">
        <img
          src={desktopBg}
          alt={currentBanner?.altText || 'GoldenLife family with fresh everyday essentials'}
          className="absolute inset-0 h-full w-full object-cover object-[50%_20%]"
        />

        {/* Left Warm-Ivory Readability Gradient */}
        <div
          aria-hidden="true"
          className="absolute inset-0 bg-gradient-to-r from-[#FFFDF7] via-[#FFFDF7]/78 via-[32%] to-transparent to-[56%]"
        />

        {/* Right Deep Forest-Green Atmospheric Gradient for Benefit Assistance Hub */}
        <div
          aria-hidden="true"
          className="absolute inset-0 bg-gradient-to-l from-[#10311D]/96 via-[#143D26]/82 via-[28%] to-transparent to-[50%]"
        />
      </div>

      {/* Foreground Content Layer */}
      <div className="relative z-10 mx-auto flex max-w-7xl flex-col justify-center px-4 pb-10 pt-4 sm:px-6 md:absolute md:inset-0 md:py-12 lg:px-8">
        <div className="grid grid-cols-1 items-center gap-8 md:grid-cols-12 md:gap-6">
          {/* Left-Side Hero Content */}
          <div className="md:col-span-6 lg:col-span-5">
            <span className="inline-flex items-center gap-2 rounded-full border border-[#D9A321]/55 bg-[#FFFDF7]/95 px-3.5 py-1 text-[11px] font-semibold uppercase tracking-[0.14em] text-[#173F2B] shadow-2xs">
              <Sparkles className="h-3.5 w-3.5 text-[#D9A321]" />
              <span>{eyebrow}</span>
            </span>

            {isCustomCmsBanner && currentBanner?.title ? (
              <h1 className="mt-4 font-display text-3xl font-bold leading-[1.08] tracking-tight text-[#14532D] sm:text-4xl lg:text-[48px]">
                {currentBanner.title}
              </h1>
            ) : (
              <h1 className="mt-4 font-display text-3xl font-bold leading-[1.08] tracking-tight sm:text-4xl lg:text-[48px]">
                <span className="block text-[#173F2B]">Healthy Choices.</span>
                <span className="block text-[#D9A321]">Greater Opportunities.</span>
                <span className="block text-[#173F2B]">A Better Tomorrow.</span>
              </h1>
            )}

            <p className="mt-4 max-w-md text-sm leading-relaxed text-[#20251F]/85 sm:text-[15.5px]">
              {description}
            </p>

            <div className="mt-7 flex flex-wrap items-center gap-3.5">
              <Link to={currentBanner?.primaryCtaHref || '/shop'}>
                <Button
                  size="lg"
                  className="gap-2 rounded-full bg-[#174B2C] px-7 font-semibold text-[#FFFDF7] shadow-md transition-all hover:-translate-y-0.5 hover:bg-[#143D26]"
                >
                  <span>{currentBanner?.primaryCtaLabel || 'Shop Groceries'}</span>
                  <ArrowRight className="h-4 w-4" />
                </Button>
              </Link>
              <Link to={currentBanner?.secondaryCtaHref || '/assistance'}>
                <Button
                  variant="outline"
                  size="lg"
                  className="gap-2 rounded-full border-[#E9D9AD] bg-[#FFFDF7]/95 px-6 font-semibold text-[#173F2B] shadow-sm transition-all hover:bg-[#FFFFFF]"
                >
                  <LayoutGrid className="h-4 w-4 text-[#D9A321]" />
                  <span>{currentBanner?.secondaryCtaLabel || 'Explore Assistance Hub'}</span>
                </Button>
              </Link>
            </div>
          </div>

          {/* Open Center Stage for Unobstructed Family Faces & Basket */}
          <div className="hidden lg:col-span-3 lg:block" aria-hidden="true" />

          {/* Right-Side Benefit Assistance Hub (Floating Directly Over Dark Forest Gradient) */}
          <div className="md:col-span-6 lg:col-span-4 lg:pl-6">
            <div className="rounded-3xl bg-[#10311D]/90 p-5 md:bg-transparent md:p-0">
              <div className="mb-4">
                <h2 className="font-display text-xl font-bold tracking-tight text-[#D9A321] sm:text-2xl">
                  Benefit Assistance Hub
                </h2>
                <div className="mt-1.5 flex items-center justify-between gap-3">
                  <p className="text-xs font-medium text-white/90">
                    6 Essential Services
                  </p>
                  <Link
                    to="/assistance"
                    className="inline-flex items-center gap-1 rounded-full border border-white/25 bg-white/10 px-3 py-1 text-[11px] font-medium text-white backdrop-blur-xs transition-colors hover:border-[#D9A321]/70 hover:bg-white/20"
                  >
                    <span>View All</span>
                    <ArrowRight className="h-3 w-3" />
                  </Link>
                </div>
              </div>

              <nav aria-label="Assistance domains" className="space-y-2.5">
                {ASSISTANCE_DOMAINS.map((domain) => {
                  const Icon = domain.icon
                  return (
                    <Link
                      key={domain.to}
                      to={domain.to}
                      className="group flex items-center gap-3 rounded-full border border-[#D9A321]/45 bg-[#123621]/65 px-3.5 py-2 shadow-[0_4px_16px_rgba(0,0,0,0.16)] backdrop-blur-md transition-all duration-200 hover:border-[#D9A321] hover:bg-[#18482C]/85 hover:shadow-[0_8px_22px_rgba(0,0,0,0.24)] focus-visible:outline-2 focus-visible:outline-[#D9A321]"
                    >
                      <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full border border-[#D9A321]/55 bg-[#D9A321]/10 text-[#E9D9AD] transition-colors duration-200 group-hover:bg-[#D9A321] group-hover:text-[#143D26]">
                        <Icon className="h-4 w-4 stroke-[1.75]" />
                      </div>
                      <div className="min-w-0 flex-1">
                        <p className="text-[13px] font-semibold leading-tight text-white">
                          {domain.title}
                        </p>
                        <p className="mt-0.5 text-[11px] leading-tight text-white/75">
                          {domain.description}
                        </p>
                      </div>
                      <ArrowRight className="h-3.5 w-3.5 shrink-0 text-[#E9D9AD]/80 transition-transform duration-200 group-hover:translate-x-0.5 group-hover:text-[#D9A321]" />
                    </Link>
                  )
                })}
              </nav>
            </div>
          </div>
        </div>

        {/* Carousel Controls (Only shown when multiple CMS banners are active) */}
        {activeBanners.length > 1 && (
          <div className="mt-6 flex items-center justify-center gap-2 md:absolute md:bottom-5 md:left-1/2 md:-translate-x-1/2">
            {activeBanners.map((b, idx) => (
              <button
                key={b.id}
                type="button"
                onClick={() => setCurrentIndex(idx)}
                aria-label={`Go to banner ${idx + 1}`}
                className={`h-2 rounded-full transition-all ${
                  idx === safeIndex ? 'w-6 bg-[#D9A321]' : 'w-2 bg-[#14532D]/30 hover:bg-[#14532D]/60'
                }`}
              />
            ))}
            <button
              type="button"
              onClick={() =>
                setCurrentIndex(
                  (prev) => (prev - 1 + activeBanners.length) % activeBanners.length,
                )
              }
              aria-label="Previous banner"
              className="ml-1 rounded-full bg-white/80 p-1 text-[#14532D] shadow-xs hover:bg-white"
            >
              <ChevronLeft className="h-3.5 w-3.5" />
            </button>
            <button
              type="button"
              onClick={() => setCurrentIndex((prev) => (prev + 1) % activeBanners.length)}
              aria-label="Next banner"
              className="rounded-full bg-white/80 p-1 text-[#14532D] shadow-xs hover:bg-white"
            >
              <ChevronRight className="h-3.5 w-3.5" />
            </button>
          </div>
        )}
      </div>
    </section>
  )
}
