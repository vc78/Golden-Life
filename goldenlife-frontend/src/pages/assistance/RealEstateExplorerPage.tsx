import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import {
  Building2,
  CheckCircle2,
  LayoutGrid,
  List,
  Map as MapIcon,
  Plus,
  Search,
  X,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  useProperties,
  useSavedOpportunities,
  useSubmitProperty,
  useUserLocation,
} from '@/hooks/useAssistance'
import { PropertyCard } from '@/features/assistance/components/PropertyCard'
import { PropertyMap } from '@/features/assistance/components/PropertyMap'
import { LocationSelector } from '@/features/assistance/components/LocationSelector'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'

const propertyCategories = [
  'Residential Plots',
  'Agricultural Land',
  'Independent Houses',
  'Apartments',
  'Commercial Buildings',
  'Shops',
  'Office Spaces',
  'Warehouses',
  'Buildings for Rent',
  'Houses for Rent',
  'Commercial Properties for Rent',
  'Properties for Sale',
]

const propertySubmitSchema = z.object({
  title: z.string().trim().min(5, 'Property title is required'),
  propertyType: z.string().trim().min(2, 'Select property type'),
  listingType: z.enum(['SALE', 'RENT']),
  sector: z.enum(['RESIDENTIAL', 'COMMERCIAL', 'AGRICULTURAL']),
  city: z.string().trim().min(2, 'City is required'),
  location: z.string().trim().min(3, 'Locality/address is required'),
  areaValue: z.coerce.number().positive('Area must be positive'),
  areaUnit: z.enum(['SQ_FT', 'SQ_YD', 'ACRES']),
  price: z.coerce.number().optional(),
  rentalAmount: z.coerce.number().optional(),
  bedrooms: z.coerce.number().int().min(0).optional(),
  bathrooms: z.coerce.number().int().min(0).optional(),
  description: z.string().trim().min(10, 'Description is required'),
  contactName: z.string().trim().min(2, 'Owner or agent name is required'),
  contactPhone: z.string().trim().min(8, 'Contact phone is required'),
})

type PropertySubmitValues = z.infer<typeof propertySubmitSchema>

export function RealEstateExplorerPage() {
  const [searchParams] = useSearchParams()
  const { location, setLocation } = useUserLocation()
  const { isSaved, toggleSave } = useSavedOpportunities()

  const [viewMode, setViewMode] = useState<'grid' | 'list' | 'map'>('grid')
  const [query, setQuery] = useState(searchParams.get('q') ?? '')
  const [listingType, setListingType] = useState<string>('')
  const [sector, setSector] = useState<string>('')
  const [propertyType, setPropertyType] = useState<string>('')
  const [minPrice, setMinPrice] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [bedrooms, setBedrooms] = useState('')
  const [availableOnly, setAvailableOnly] = useState(true)
  const [submitModalOpen, setSubmitModalOpen] = useState(false)
  const [submitSuccess, setSubmitSuccess] = useState(false)
  const [submitError, setSubmitError] = useState<string | null>(null)

  const { data: properties, isLoading, isError, refetch } = useProperties({
    q: query || undefined,
    listingType: listingType || undefined,
    sector: sector || undefined,
    propertyType: propertyType || undefined,
    city: location?.city,
    minPrice: minPrice ? Number(minPrice) : undefined,
    maxPrice: maxPrice ? Number(maxPrice) : undefined,
    bedrooms: bedrooms ? Number(bedrooms) : undefined,
    availableOnly,
  })

  const submitProperty = useSubmitProperty()
  const form = useForm<PropertySubmitValues>({
    resolver: zodResolver(propertySubmitSchema) as never,
    defaultValues: {
      listingType: 'SALE',
      sector: 'RESIDENTIAL',
      areaUnit: 'SQ_FT',
    },
  })

  async function onSubmitProperty(values: PropertySubmitValues) {
    setSubmitError(null)
    try {
      await submitProperty.mutateAsync(values)
      setSubmitSuccess(true)
      form.reset()
    } catch {
      setSubmitError(
        'Unable to submit property listing — backend real estate submission endpoint is unavailable.',
      )
    }
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      {/* Header */}
      <div className="flex flex-col justify-between gap-4 border-b border-border pb-6 lg:flex-row lg:items-end">
        <div>
          <span className="inline-flex items-center gap-1.5 text-xs font-semibold uppercase tracking-widest text-gold-hover">
            <Building2 className="h-3.5 w-3.5" />
            <span>GoldenLife Real Estate Assistance</span>
          </span>
          <h1 className="mt-1.5 font-display text-3xl font-bold tracking-tight text-foreground">
            Property Discovery Platform
          </h1>
          <p className="mt-1.5 max-w-2xl text-sm text-muted-foreground">
            Explore residential plots, agricultural land, houses, apartments, and commercial properties with owner/agent contacts and map view.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <LocationSelector location={location} onChange={setLocation} />
          <Button
            className="gap-1.5 rounded-xl"
            onClick={() => {
              setSubmitSuccess(false)
              setSubmitError(null)
              setSubmitModalOpen(true)
            }}
          >
            <Plus className="h-4 w-4" />
            <span>List Your Property</span>
          </Button>
        </div>
      </div>

      {/* 12 Property Category Pills */}
      <div className="mt-6 flex flex-wrap gap-2">
        <button
          type="button"
          onClick={() => setPropertyType('')}
          className={`rounded-full border px-3 py-1.5 text-xs font-medium transition-colors ${
            propertyType === ''
              ? 'border-primary bg-primary text-primary-foreground'
              : 'border-border bg-card text-muted-foreground hover:bg-surface'
          }`}
        >
          All Categories
        </button>
        {propertyCategories.map((cat) => (
          <button
            key={cat}
            type="button"
            onClick={() => setPropertyType(cat)}
            className={`rounded-full border px-3 py-1.5 text-xs font-medium transition-colors ${
              propertyType === cat
                ? 'border-primary bg-primary text-primary-foreground'
                : 'border-border bg-card text-muted-foreground hover:bg-surface'
            }`}
          >
            {cat}
          </button>
        ))}
      </div>

      {/* Advanced Filters & View Switcher */}
      <div className="mt-6 grid gap-3 rounded-2xl border border-border bg-card p-4 sm:grid-cols-2 lg:grid-cols-6">
        <div className="relative lg:col-span-2">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <input
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search locality, title, landmark..."
            className="h-9 w-full rounded-lg border border-input bg-background pl-9 pr-3 text-xs focus:border-primary focus:outline-none"
          />
        </div>

        <select
          value={listingType}
          onChange={(e) => setListingType(e.target.value)}
          className="h-9 rounded-lg border border-input bg-background px-3 text-xs focus:border-primary focus:outline-none"
        >
          <option value="">Buy &amp; Rent</option>
          <option value="SALE">Buy / Sale</option>
          <option value="RENT">Rent</option>
        </select>

        <select
          value={sector}
          onChange={(e) => setSector(e.target.value)}
          className="h-9 rounded-lg border border-input bg-background px-3 text-xs focus:border-primary focus:outline-none"
        >
          <option value="">All Sectors</option>
          <option value="RESIDENTIAL">Residential</option>
          <option value="COMMERCIAL">Commercial</option>
          <option value="AGRICULTURAL">Agricultural</option>
        </select>

        <div className="grid grid-cols-2 gap-2">
          <input
            type="number"
            value={minPrice}
            onChange={(e) => setMinPrice(e.target.value)}
            placeholder="Min Price"
            className="h-9 rounded-lg border border-input bg-background px-2.5 text-xs focus:border-primary focus:outline-none"
          />
          <input
            type="number"
            value={maxPrice}
            onChange={(e) => setMaxPrice(e.target.value)}
            placeholder="Max Price"
            className="h-9 rounded-lg border border-input bg-background px-2.5 text-xs focus:border-primary focus:outline-none"
          />
        </div>

        <div className="flex items-center justify-between gap-2">
          <select
            value={bedrooms}
            onChange={(e) => setBedrooms(e.target.value)}
            className="h-9 flex-1 rounded-lg border border-input bg-background px-2.5 text-xs focus:border-primary focus:outline-none"
          >
            <option value="">Beds</option>
            <option value="1">1+ BHK</option>
            <option value="2">2+ BHK</option>
            <option value="3">3+ BHK</option>
            <option value="4">4+ BHK</option>
          </select>

          <div className="flex rounded-lg border border-border bg-surface p-0.5">
            <button
              type="button"
              onClick={() => setViewMode('grid')}
              aria-label="Grid view"
              className={`rounded-md p-1.5 ${viewMode === 'grid' ? 'bg-card text-primary shadow-2xs' : 'text-muted-foreground'}`}
            >
              <LayoutGrid className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => setViewMode('list')}
              aria-label="List view"
              className={`rounded-md p-1.5 ${viewMode === 'list' ? 'bg-card text-primary shadow-2xs' : 'text-muted-foreground'}`}
            >
              <List className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => setViewMode('map')}
              aria-label="Map view"
              className={`rounded-md p-1.5 ${viewMode === 'map' ? 'bg-card text-primary shadow-2xs' : 'text-muted-foreground'}`}
            >
              <MapIcon className="h-4 w-4" />
            </button>
          </div>
        </div>
      </div>

      <div className="mt-3 flex items-center gap-2">
        <label className="flex cursor-pointer items-center gap-2 text-xs text-muted-foreground">
          <input
            type="checkbox"
            checked={availableOnly}
            onChange={(e) => setAvailableOnly(e.target.checked)}
            className="h-3.5 w-3.5 accent-primary"
          />
          <span>Show verified available listings only</span>
        </label>
      </div>

      {/* Results */}
      <div className="mt-8">
        {isLoading ? (
          <LoadingGridSkeleton count={6} columnsClass="grid-cols-1 sm:grid-cols-2 lg:grid-cols-3" />
        ) : isError || !properties ? (
          viewMode === 'map' ? (
            <PropertyMap properties={[]} />
          ) : (
            <UnavailableState
              title="Real Estate Listings Unavailable"
              description="Verified property listings, owner/agent contacts, and interactive map coordinates will load here once connected to /api/assistance/real-estate. You can still submit a property listing above."
              onRetry={() => refetch()}
            />
          )
        ) : properties.length === 0 ? (
          <EmptyState
            title="No Properties Found"
            description="No verified properties matched your current filters."
          />
        ) : viewMode === 'map' ? (
          <PropertyMap properties={properties} />
        ) : (
          <div
            className={
              viewMode === 'list'
                ? 'space-y-4'
                : 'grid gap-6 sm:grid-cols-2 lg:grid-cols-3'
            }
          >
            {properties.map((prop) => (
              <PropertyCard
                key={prop.id}
                property={prop}
                layout={viewMode}
                saved={isSaved(prop.id)}
                onToggleSave={(p) =>
                  toggleSave({
                    id: p.id,
                    domain: 'real-estate',
                    title: p.title,
                    subtitle: `${p.propertyType} · ${p.location}`,
                    href: `/assistance/real-estate/${p.id}`,
                  })
                }
              />
            ))}
          </div>
        )}
      </div>

      {/* Owner / Authorized Agent Property Submission Modal */}
      {submitModalOpen && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
          aria-label="List your property"
        >
          <div
            className="fixed inset-0 bg-foreground/45 backdrop-blur-xs"
            onClick={() => setSubmitModalOpen(false)}
          />
          <div className="relative z-10 max-h-[90vh] w-full max-w-2xl overflow-y-auto rounded-2xl border border-border bg-card p-6 shadow-xl">
            <div className="flex items-center justify-between border-b border-border pb-3">
              <h2 className="font-display text-lg font-bold text-foreground">
                Submit Property Listing
              </h2>
              <button
                type="button"
                onClick={() => setSubmitModalOpen(false)}
                className="rounded-md p-1 text-muted-foreground hover:bg-surface"
                aria-label="Close modal"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            {submitSuccess ? (
              <div className="py-8 text-center">
                <CheckCircle2 className="mx-auto h-10 w-10 text-primary" />
                <h3 className="mt-3 font-display text-base font-bold text-foreground">
                  Property Submitted for Verification
                </h3>
                <p className="mt-1 text-xs text-muted-foreground">
                  Your listing will appear on the portal once reviewed by GoldenLife administrators.
                </p>
                <Button className="mt-5" size="sm" onClick={() => setSubmitModalOpen(false)}>
                  Done
                </Button>
              </div>
            ) : (
              <form
                onSubmit={form.handleSubmit(onSubmitProperty)}
                className="mt-4 space-y-3.5"
              >
                <div className="grid gap-3 sm:grid-cols-2">
                  <div>
                    <label className="block text-xs font-semibold">Property Title</label>
                    <input
                      {...form.register('title')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold">Property Type</label>
                    <select
                      {...form.register('propertyType')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    >
                      {propertyCategories.map((c) => (
                        <option key={c} value={c}>
                          {c}
                        </option>
                      ))}
                    </select>
                  </div>
                </div>

                <div className="grid gap-3 sm:grid-cols-3">
                  <div>
                    <label className="block text-xs font-semibold">Listing Type</label>
                    <select
                      {...form.register('listingType')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    >
                      <option value="SALE">For Sale</option>
                      <option value="RENT">For Rent</option>
                    </select>
                  </div>
                  <div>
                    <label className="block text-xs font-semibold">Sector</label>
                    <select
                      {...form.register('sector')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    >
                      <option value="RESIDENTIAL">Residential</option>
                      <option value="COMMERCIAL">Commercial</option>
                      <option value="AGRICULTURAL">Agricultural</option>
                    </select>
                  </div>
                  <div>
                    <label className="block text-xs font-semibold">City</label>
                    <input
                      {...form.register('city')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    />
                  </div>
                </div>

                <div className="grid gap-3 sm:grid-cols-3">
                  <div>
                    <label className="block text-xs font-semibold">Area / Locality</label>
                    <input
                      {...form.register('location')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold">Area Value</label>
                    <input
                      type="number"
                      {...form.register('areaValue')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold">Unit</label>
                    <select
                      {...form.register('areaUnit')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    >
                      <option value="SQ_FT">Sq. Ft.</option>
                      <option value="SQ_YD">Sq. Yd.</option>
                      <option value="ACRES">Acres</option>
                    </select>
                  </div>
                </div>

                <div className="grid gap-3 sm:grid-cols-2">
                  <div>
                    <label className="block text-xs font-semibold">Owner / Agent Name</label>
                    <input
                      {...form.register('contactName')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-semibold">Contact Phone</label>
                    <input
                      {...form.register('contactPhone')}
                      className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-xs"
                    />
                  </div>
                </div>

                <div>
                  <label className="block text-xs font-semibold">Description</label>
                  <textarea
                    {...form.register('description')}
                    rows={3}
                    className="mt-1 w-full rounded-lg border border-input bg-background p-3 text-xs"
                  />
                </div>

                {submitError && <p className="text-xs text-destructive">{submitError}</p>}

                <div className="flex justify-end gap-2 pt-2">
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    onClick={() => setSubmitModalOpen(false)}
                  >
                    Cancel
                  </Button>
                  <Button type="submit" size="sm" disabled={submitProperty.isPending}>
                    {submitProperty.isPending ? 'Submitting...' : 'Submit Listing'}
                  </Button>
                </div>
              </form>
            )}
          </div>
        </div>
      )}
    </div>
  )
}
