import { Link } from 'react-router-dom'
import { Bath, BedDouble, Bookmark, CheckCircle2, MapPin, Maximize2, Phone } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { ProductImage } from '@/components/common/ProductImage'
import { DataSourceBadge } from '@/features/assistance/components/DataSourceBadge'
import { formatCurrency } from '@/utils/format'
import type { PropertyListing } from '@/types/assistance'

interface PropertyCardProps {
  property: PropertyListing
  layout?: 'grid' | 'list'
  saved?: boolean
  onToggleSave?: (property: PropertyListing) => void
}

export function PropertyCard({
  property,
  layout = 'grid',
  saved = false,
  onToggleSave,
}: PropertyCardProps) {
  const displayPrice =
    property.listingType === 'RENT' && typeof property.rentalAmount === 'number'
      ? `${formatCurrency(property.rentalAmount, property.currency)} / mo`
      : typeof property.price === 'number'
        ? formatCurrency(property.price, property.currency)
        : 'Price on Request'

  return (
    <article
      className={`gl-card-luxury overflow-hidden rounded-2xl ${
        layout === 'list' ? 'grid sm:grid-cols-12' : 'flex flex-col'
      }`}
    >
      <div
        className={`relative bg-surface ${
          layout === 'list' ? 'aspect-[4/3] sm:col-span-4 sm:aspect-auto' : 'aspect-[16/10]'
        }`}
      >
        <Link to={`/assistance/real-estate/${property.id}`} className="block h-full w-full">
          <ProductImage src={property.imageUrls[0]} alt={property.title} fit="cover" />
        </Link>

        <div className="absolute left-3 top-3 flex flex-wrap gap-1.5">
          <span className="rounded-md bg-primary px-2.5 py-0.5 text-[10px] font-semibold uppercase text-primary-foreground">
            For {property.listingType === 'RENT' ? 'Rent' : 'Sale'}
          </span>
          {property.verified && (
            <span className="inline-flex items-center gap-1 rounded-md bg-gold px-2 py-0.5 text-[10px] font-bold text-foreground">
              <CheckCircle2 className="h-3 w-3" />
              <span>Verified</span>
            </span>
          )}
        </div>

        {onToggleSave && (
          <button
            type="button"
            onClick={() => onToggleSave(property)}
            aria-label={`Save ${property.title}`}
            className={`absolute right-3 top-3 flex h-8 w-8 items-center justify-center rounded-full border border-border bg-card/90 shadow-xs ${
              saved ? 'text-gold-hover' : 'text-foreground'
            }`}
          >
            <Bookmark className={`h-4 w-4 ${saved ? 'fill-current' : ''}`} />
          </button>
        )}
      </div>

      <div
        className={`flex flex-1 flex-col justify-between p-5 ${
          layout === 'list' ? 'sm:col-span-8' : ''
        }`}
      >
        <div>
          <div className="flex flex-wrap items-center justify-between gap-2">
            <span className="text-[11px] font-semibold uppercase tracking-wider text-gold-hover">
              {property.propertyType} · {property.sector}
            </span>
            <DataSourceBadge status={property.sourceStatus} />
          </div>

          <Link to={`/assistance/real-estate/${property.id}`}>
            <h3 className="mt-1.5 font-display text-lg font-bold text-foreground hover:text-primary">
              {property.title}
            </h3>
          </Link>

          <p className="mt-1 flex items-center gap-1 text-xs text-muted-foreground">
            <MapPin className="h-3.5 w-3.5 shrink-0 text-primary" />
            <span>
              {property.location}, {property.city}
            </span>
          </p>

          <div className="mt-3 flex flex-wrap gap-3 text-xs text-foreground">
            <span className="inline-flex items-center gap-1">
              <Maximize2 className="h-3.5 w-3.5 text-muted-foreground" />
              <span>
                {property.areaValue} {property.areaUnit.replace('_', ' ')}
              </span>
            </span>
            {typeof property.bedrooms === 'number' && (
              <span className="inline-flex items-center gap-1">
                <BedDouble className="h-3.5 w-3.5 text-muted-foreground" />
                <span>{property.bedrooms} Beds</span>
              </span>
            )}
            {typeof property.bathrooms === 'number' && (
              <span className="inline-flex items-center gap-1">
                <Bath className="h-3.5 w-3.5 text-muted-foreground" />
                <span>{property.bathrooms} Baths</span>
              </span>
            )}
          </div>
        </div>

        <div className="mt-4 flex flex-wrap items-center justify-between gap-3 border-t border-border pt-4">
          <div>
            <p className="font-display text-lg font-bold text-foreground tabular-nums">
              {displayPrice}
            </p>
            <p
              className={`text-[11px] font-semibold ${
                property.available ? 'text-success' : 'text-destructive'
              }`}
            >
              {property.available ? 'Available' : 'Unavailable'} · {property.contactName}
            </p>
          </div>

          <div className="flex items-center gap-2">
            {property.contactPhone && (
              <a href={`tel:${property.contactPhone}`}>
                <Button variant="outline" size="icon" aria-label="Call owner or agent">
                  <Phone className="h-4 w-4 text-primary" />
                </Button>
              </a>
            )}
            <Link to={`/assistance/real-estate/${property.id}`}>
              <Button size="sm">View Details</Button>
            </Link>
          </div>
        </div>
      </div>
    </article>
  )
}
