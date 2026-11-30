import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { Calendar, ChevronRight, MapPin, MessageCircle, Phone } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { usePropertyDetail } from '@/hooks/useAssistance'
import { ProductImage } from '@/components/common/ProductImage'
import { DataSourceBadge } from '@/features/assistance/components/DataSourceBadge'
import { AssistanceRequestModal } from '@/features/assistance/components/AssistanceRequestModal'
import {
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'
import { formatCurrency } from '@/utils/format'

export function PropertyDetailPage() {
  const { id } = useParams()
  const { data: property, isLoading, isError, refetch } = usePropertyDetail(id)
  const [modalMode, setModalMode] = useState<'visit' | 'inquiry' | null>(null)

  if (isLoading) {
    return (
      <div className="mx-auto max-w-6xl px-4 py-10">
        <LoadingGridSkeleton count={2} columnsClass="grid-cols-1 md:grid-cols-2" />
      </div>
    )
  }

  if (isError || !property) {
    return (
      <div className="mx-auto max-w-4xl px-4 py-12">
        <UnavailableState
          title="Property Details Unavailable"
          description="Unable to load this property from /api/assistance/real-estate/{id}."
          onRetry={() => refetch()}
        />
      </div>
    )
  }

  return (
    <div className="mx-auto max-w-6xl px-4 py-10 sm:px-6 lg:px-8">
      <nav aria-label="Breadcrumb" className="flex items-center gap-1.5 text-xs text-muted-foreground">
        <Link to="/assistance" className="hover:text-primary">
          Assistance Hub
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <Link to="/assistance/real-estate" className="hover:text-primary">
          Real Estate
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <span className="font-medium text-foreground">{property.title}</span>
      </nav>

      <div className="mt-6 grid gap-8 lg:grid-cols-12">
        <div className="space-y-4 lg:col-span-7">
          <div className="aspect-[16/10] overflow-hidden rounded-2xl border border-border bg-surface">
            <ProductImage src={property.imageUrls[0]} alt={property.title} fit="cover" />
          </div>

          <div className="rounded-2xl border border-border bg-card p-6">
            <h2 className="font-display text-lg font-bold text-foreground">Description</h2>
            <p className="mt-2 text-sm leading-relaxed text-muted-foreground">
              {property.description}
            </p>

            {property.amenities.length > 0 && (
              <div className="mt-6 border-t border-border pt-4">
                <h3 className="text-xs font-semibold uppercase tracking-wider text-muted-foreground">
                  Amenities
                </h3>
                <div className="mt-2 flex flex-wrap gap-2">
                  {property.amenities.map((a) => (
                    <span
                      key={a}
                      className="rounded-full border border-border bg-surface px-3 py-1 text-xs font-medium"
                    >
                      {a}
                    </span>
                  ))}
                </div>
              </div>
            )}
          </div>
        </div>

        <aside className="space-y-4 lg:col-span-5">
          <div className="rounded-2xl border border-border bg-card p-6">
            <div className="flex items-center justify-between gap-2">
              <span className="text-xs font-semibold uppercase text-gold-hover">
                {property.propertyType}
              </span>
              <DataSourceBadge status={property.sourceStatus} />
            </div>

            <h1 className="mt-2 font-display text-2xl font-bold text-foreground">
              {property.title}
            </h1>

            <p className="mt-1.5 flex items-center gap-1.5 text-sm text-muted-foreground">
              <MapPin className="h-4 w-4 text-primary" />
              <span>
                {property.location}, {property.city}
              </span>
            </p>

            <p className="mt-4 font-display text-2xl font-bold text-primary">
              {property.listingType === 'RENT' && typeof property.rentalAmount === 'number'
                ? `${formatCurrency(property.rentalAmount, property.currency)} / month`
                : typeof property.price === 'number'
                  ? formatCurrency(property.price, property.currency)
                  : 'Price on Request'}
            </p>

            <div className="mt-6 space-y-2.5 border-t border-border pt-4">
              <p className="text-xs font-semibold text-foreground">
                Contact: {property.contactName}
              </p>

              <div className="grid grid-cols-2 gap-2">
                {property.contactPhone && (
                  <a href={`tel:${property.contactPhone}`}>
                    <Button variant="outline" size="sm" className="w-full gap-1.5">
                      <Phone className="h-3.5 w-3.5" />
                      <span>Call</span>
                    </Button>
                  </a>
                )}
                {property.whatsappNumber && (
                  <a
                    href={`https://wa.me/${property.whatsappNumber.replace(/\D/g, '')}`}
                    target="_blank"
                    rel="noopener noreferrer"
                  >
                    <Button variant="outline" size="sm" className="w-full gap-1.5">
                      <MessageCircle className="h-3.5 w-3.5" />
                      <span>WhatsApp</span>
                    </Button>
                  </a>
                )}
              </div>

              <Button
                className="w-full gap-2"
                onClick={() => setModalMode('visit')}
              >
                <Calendar className="h-4 w-4" />
                <span>Schedule a Visit</span>
              </Button>
              <Button
                variant="outline"
                className="w-full"
                onClick={() => setModalMode('inquiry')}
              >
                Submit Inquiry
              </Button>
            </div>
          </div>
        </aside>
      </div>

      <AssistanceRequestModal
        open={modalMode !== null}
        domain="real-estate"
        referenceId={property.id}
        title={modalMode === 'visit' ? 'Schedule Property Visit' : 'Submit Property Inquiry'}
        defaultSubject={`${modalMode === 'visit' ? 'Visit' : 'Inquiry'}: ${property.title}`}
        onClose={() => setModalMode(null)}
      />
    </div>
  )
}
