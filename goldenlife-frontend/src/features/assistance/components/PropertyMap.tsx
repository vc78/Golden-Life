import { useState } from 'react'
import { Link } from 'react-router-dom'
import { MapPin } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { ProductImage } from '@/components/common/ProductImage'
import { formatCurrency } from '@/utils/format'
import type { PropertyListing } from '@/types/assistance'

interface PropertyMapProps {
  properties: PropertyListing[]
}

export function PropertyMap({ properties }: PropertyMapProps) {
  const geoListings = properties.filter(
    (p) => typeof p.latitude === 'number' && typeof p.longitude === 'number',
  )
  const [selectedId, setSelectedId] = useState<string | null>(geoListings[0]?.id ?? null)

  const selected = geoListings.find((p) => p.id === selectedId) ?? geoListings[0] ?? null

  if (geoListings.length === 0) {
    return (
      <div className="rounded-2xl border border-border bg-card p-8 text-center">
        <MapPin className="mx-auto h-10 w-10 text-gold" />
        <h3 className="mt-3 font-display text-lg font-bold text-foreground">
          Interactive Property Map Ready
        </h3>
        <p className="mx-auto mt-2 max-w-lg text-sm text-muted-foreground">
          Verified property markers and map clustering will display here once geocoded listings are returned by the GoldenLife real estate service. No synthetic coordinates are plotted.
        </p>
      </div>
    )
  }

  return (
    <div className="grid gap-6 lg:grid-cols-12">
      {/* Interactive Coordinate Canvas */}
      <div className="relative min-h-[380px] overflow-hidden rounded-2xl border border-border bg-surface p-5 lg:col-span-7">
        <div className="mb-3 flex items-center justify-between text-xs text-muted-foreground">
          <span>Showing {geoListings.length} geocoded listings</span>
          <span>Click a marker to inspect</span>
        </div>

        <div className="grid gap-2.5 sm:grid-cols-2">
          {geoListings.map((prop) => {
            const isSelected = selected?.id === prop.id
            return (
              <button
                key={prop.id}
                type="button"
                onClick={() => setSelectedId(prop.id)}
                className={`flex items-start gap-2.5 rounded-xl border p-3 text-left transition-colors ${
                  isSelected
                    ? 'border-primary bg-accent text-primary'
                    : 'border-border bg-card text-foreground hover:border-gold'
                }`}
              >
                <MapPin className="mt-0.5 h-4 w-4 shrink-0 text-gold-hover" />
                <div className="min-w-0">
                  <p className="truncate text-xs font-bold">{prop.title}</p>
                  <p className="truncate text-[11px] text-muted-foreground">
                    {prop.location} ({prop.latitude?.toFixed(4)}, {prop.longitude?.toFixed(4)})
                  </p>
                </div>
              </button>
            )
          })}
        </div>
      </div>

      {/* Selected Marker Card */}
      <div className="lg:col-span-5">
        {selected && (
          <div className="overflow-hidden rounded-2xl border border-gold-border bg-card shadow-sm">
            <div className="aspect-[16/10] bg-surface">
              <ProductImage src={selected.imageUrls[0]} alt={selected.title} fit="cover" />
            </div>
            <div className="p-5">
              <span className="text-[11px] font-semibold uppercase text-gold-hover">
                {selected.propertyType}
              </span>
              <h3 className="mt-1 font-display text-lg font-bold text-foreground">
                {selected.title}
              </h3>
              <p className="mt-1 text-xs text-muted-foreground">
                {selected.location}, {selected.city}
              </p>
              <p className="mt-3 font-display text-xl font-bold text-primary">
                {selected.listingType === 'RENT' && typeof selected.rentalAmount === 'number'
                  ? `${formatCurrency(selected.rentalAmount, selected.currency)} / mo`
                  : typeof selected.price === 'number'
                    ? formatCurrency(selected.price, selected.currency)
                    : 'Price on Request'}
              </p>
              <Link to={`/assistance/real-estate/${selected.id}`} className="mt-4 block">
                <Button className="w-full" size="sm">
                  View Details
                </Button>
              </Link>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
