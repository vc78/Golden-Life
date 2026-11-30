import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { AlertTriangle, HeartPulse, MapPin, Phone, Search } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useHealthcareFacilities, useUserLocation } from '@/hooks/useAssistance'
import { LocationSelector } from '@/features/assistance/components/LocationSelector'
import { DataSourceBadge } from '@/features/assistance/components/DataSourceBadge'
import { AssistanceRequestModal } from '@/features/assistance/components/AssistanceRequestModal'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'

const healthcareCategories = [
  'All',
  'Hospitals',
  'Clinics',
  'Doctors',
  'Diagnostic Laboratories',
  'Medical Testing',
  'Pharmacies',
  'Ambulance Services',
  'Blood Banks',
  'Health Checkup Packages',
]

export function HealthcareExplorerPage() {
  const [searchParams] = useSearchParams()
  const { location, setLocation } = useUserLocation()
  const [category, setCategory] = useState('All')
  const [specialization, setSpecialization] = useState('')
  const [query, setQuery] = useState(searchParams.get('q') ?? '')
  const [emergencyOnly, setEmergencyOnly] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)
  const [selectedFacility, setSelectedFacility] = useState('')

  const { data: facilities, isLoading, isError, refetch } = useHealthcareFacilities({
    category: category === 'All' ? undefined : category,
    specialization: specialization || undefined,
    city: location?.city,
    q: query || undefined,
    emergencyOnly: emergencyOnly || undefined,
  })

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="flex flex-col justify-between gap-4 border-b border-border pb-6 lg:flex-row lg:items-end">
        <div>
          <span className="inline-flex items-center gap-1.5 text-xs font-semibold uppercase tracking-widest text-gold-hover">
            <HeartPulse className="h-3.5 w-3.5" />
            <span>GoldenLife Healthcare Assistance</span>
          </span>
          <h1 className="mt-1.5 font-display text-3xl font-bold tracking-tight text-foreground">
            Hospitals, Doctors &amp; Diagnostic Discovery
          </h1>
          <p className="mt-1.5 max-w-2xl text-sm text-muted-foreground">
            Find verified hospitals, clinics, specialists, diagnostic labs, pharmacies, and emergency services near your selected location.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <LocationSelector location={location} onChange={setLocation} />
          <Button
            className="rounded-xl"
            onClick={() => {
              setSelectedFacility('Healthcare Assistance Request')
              setModalOpen(true)
            }}
          >
            Request Assistance
          </Button>
        </div>
      </div>

      {/* Emergency Distinction Banner */}
      <div className="mt-6 flex flex-col justify-between gap-3 rounded-2xl border border-destructive/30 bg-destructive/5 p-4 sm:flex-row sm:items-center">
        <div className="flex items-start gap-3">
          <AlertTriangle className="mt-0.5 h-5 w-5 shrink-0 text-destructive" />
          <div>
            <p className="text-xs font-bold text-foreground">
              Medical Emergency Notice
            </p>
            <p className="text-xs text-muted-foreground">
              For urgent medical emergencies, contact local emergency services immediately (108 / 112 in India) or filter for verified 24×7 emergency facilities. GoldenLife does not provide medical diagnoses.
            </p>
          </div>
        </div>
        <Button
          variant={emergencyOnly ? 'destructive' : 'outline'}
          size="sm"
          onClick={() => setEmergencyOnly((prev) => !prev)}
        >
          {emergencyOnly ? 'Showing Emergency Only' : 'Filter Emergency Services'}
        </Button>
      </div>

      {/* Category Pills */}
      <div className="mt-6 flex flex-wrap gap-2">
        {healthcareCategories.map((cat) => (
          <button
            key={cat}
            type="button"
            onClick={() => setCategory(cat)}
            className={`rounded-full border px-3 py-1.5 text-xs font-medium transition-colors ${
              category === cat
                ? 'border-primary bg-primary text-primary-foreground'
                : 'border-border bg-card text-muted-foreground hover:bg-surface'
            }`}
          >
            {cat}
          </button>
        ))}
      </div>

      {/* Search & Specialization */}
      <div className="mt-5 flex flex-col gap-3 sm:flex-row">
        <div className="relative flex-1">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <input
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search hospital, clinic, lab, doctor name..."
            className="h-10 w-full rounded-xl border border-input bg-card pl-9 pr-3 text-xs focus:border-primary focus:outline-none"
          />
        </div>
        <input
          type="text"
          value={specialization}
          onChange={(e) => setSpecialization(e.target.value)}
          placeholder="Specialization (e.g. Cardiology, Diagnostics)"
          className="h-10 w-full rounded-xl border border-input bg-card px-3 text-xs focus:border-primary focus:outline-none sm:w-64"
        />
      </div>

      {/* Results */}
      <div className="mt-8">
        {isLoading ? (
          <LoadingGridSkeleton count={3} columnsClass="grid-cols-1 md:grid-cols-3" />
        ) : isError || !facilities ? (
          <UnavailableState
            title="Healthcare Directory Unavailable"
            description="Verified hospitals, clinics, doctors, diagnostic centres, and appointment integrations will populate once connected to /api/assistance/healthcare."
            onRetry={() => refetch()}
          />
        ) : facilities.length === 0 ? (
          <EmptyState
            title="No Healthcare Facilities Found"
            description="No verified facilities matched your current filters."
          />
        ) : (
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {facilities.map((facility) => (
              <article
                key={facility.id}
                className="gl-card-luxury flex flex-col justify-between rounded-2xl p-6"
              >
                <div>
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-xs font-semibold text-primary">
                      {facility.category}
                    </span>
                    <DataSourceBadge status={facility.sourceStatus} />
                  </div>
                  <h3 className="mt-2 font-display text-lg font-bold text-foreground">
                    {facility.name}
                  </h3>
                  {facility.specialization && (
                    <p className="mt-1 text-xs font-medium text-gold-hover">
                      {facility.specialization}
                    </p>
                  )}
                  <p className="mt-2 flex items-start gap-1.5 text-xs text-muted-foreground">
                    <MapPin className="mt-0.5 h-3.5 w-3.5 shrink-0 text-primary" />
                    <span>
                      {facility.address}, {facility.city}
                    </span>
                  </p>
                  {facility.operatingHours && (
                    <p className="mt-1 text-xs text-muted-foreground">
                      Hours: {facility.operatingHours}
                    </p>
                  )}
                </div>

                <div className="mt-5 flex flex-wrap gap-2 border-t border-border pt-4">
                  {facility.contactPhone && (
                    <a href={`tel:${facility.contactPhone}`}>
                      <Button variant="outline" size="sm" className="gap-1.5">
                        <Phone className="h-3.5 w-3.5" />
                        <span>Call</span>
                      </Button>
                    </a>
                  )}
                  <Button
                    size="sm"
                    className="flex-1"
                    onClick={() => {
                      setSelectedFacility(`Appointment / Assistance: ${facility.name}`)
                      setModalOpen(true)
                    }}
                  >
                    {facility.appointmentIntegrated ? 'Request Appointment' : 'Request Assistance'}
                  </Button>
                </div>
              </article>
            ))}
          </div>
        )}
      </div>

      <AssistanceRequestModal
        open={modalOpen}
        domain="healthcare"
        title="Healthcare Assistance Request"
        defaultSubject={selectedFacility}
        onClose={() => setModalOpen(false)}
      />
    </div>
  )
}
