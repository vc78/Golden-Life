import { useState, type FormEvent } from 'react'
import { LocateFixed, MapPin, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import type { UserLocation } from '@/types/assistance'

interface LocationSelectorProps {
  location: UserLocation | null
  onChange: (next: UserLocation | null) => void
}

export function LocationSelector({ location, onChange }: LocationSelectorProps) {
  const [open, setOpen] = useState(false)
  const [city, setCity] = useState(location?.city ?? '')
  const [area, setArea] = useState(location?.area ?? '')
  const [postalCode, setPostalCode] = useState(location?.postalCode ?? '')
  const [geoError, setGeoError] = useState<string | null>(null)
  const [locating, setLocating] = useState(false)

  function handleSaveManual(e: FormEvent) {
    e.preventDefault()
    if (!city.trim()) return
    onChange({
      city: city.trim(),
      area: area.trim() || undefined,
      postalCode: postalCode.trim() || undefined,
      source: 'MANUAL',
    })
    setOpen(false)
  }

  function handleUseGeolocation() {
    if (!navigator.geolocation) {
      setGeoError('Browser location is not supported on this device.')
      return
    }
    setLocating(true)
    setGeoError(null)
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setLocating(false)
        onChange({
          city: city.trim() || 'Current Location',
          latitude: pos.coords.latitude,
          longitude: pos.coords.longitude,
          source: 'GEOLOCATION',
        })
        setOpen(false)
      },
      () => {
        setLocating(false)
        setGeoError('Location permission denied. Enter your city or PIN code manually.')
      },
      { timeout: 8000 },
    )
  }

  return (
    <div className="relative">
      <Button
        type="button"
        variant="outline"
        size="sm"
        onClick={() => setOpen((prev) => !prev)}
        className="h-11 gap-2 rounded-xl border-border bg-card px-4 text-xs font-medium"
      >
        <MapPin className="h-4 w-4 text-gold" />
        <span className="max-w-44 truncate">
          {location
            ? [location.area, location.city, location.postalCode].filter(Boolean).join(', ')
            : 'Select City / PIN Code'}
        </span>
      </Button>

      {open && (
        <div className="absolute right-0 top-13 z-40 w-80 rounded-2xl border border-border bg-card p-5 shadow-xl">
          <div className="flex items-center justify-between">
            <h3 className="font-display text-sm font-bold text-foreground">
              Set Discovery Location
            </h3>
            <button
              type="button"
              onClick={() => setOpen(false)}
              className="rounded-md p-1 text-muted-foreground hover:bg-surface"
              aria-label="Close location selector"
            >
              <X className="h-4 w-4" />
            </button>
          </div>

          <form onSubmit={handleSaveManual} className="mt-3 space-y-2.5">
            <input
              type="text"
              value={city}
              onChange={(e) => setCity(e.target.value)}
              placeholder="City (e.g. Hyderabad)"
              className="h-9 w-full rounded-lg border border-input bg-background px-3 text-xs focus:border-primary focus:outline-none"
            />
            <input
              type="text"
              value={area}
              onChange={(e) => setArea(e.target.value)}
              placeholder="Area / Locality (Optional)"
              className="h-9 w-full rounded-lg border border-input bg-background px-3 text-xs focus:border-primary focus:outline-none"
            />
            <input
              type="text"
              value={postalCode}
              onChange={(e) => setPostalCode(e.target.value)}
              placeholder="PIN Code (Optional)"
              className="h-9 w-full rounded-lg border border-input bg-background px-3 text-xs focus:border-primary focus:outline-none"
            />
            <div className="flex gap-2 pt-1">
              <Button type="submit" size="sm" className="flex-1">
                Apply Location
              </Button>
              {location && (
                <Button
                  type="button"
                  variant="ghost"
                  size="sm"
                  onClick={() => {
                    onChange(null)
                    setCity('')
                    setArea('')
                    setPostalCode('')
                    setOpen(false)
                  }}
                >
                  Clear
                </Button>
              )}
            </div>
          </form>

          <div className="mt-3 border-t border-border pt-3">
            <Button
              type="button"
              variant="outline"
              size="sm"
              className="w-full gap-1.5 text-xs"
              disabled={locating}
              onClick={handleUseGeolocation}
            >
              <LocateFixed className="h-3.5 w-3.5 text-primary" />
              <span>{locating ? 'Detecting location...' : 'Use Current GPS Location'}</span>
            </Button>
            {geoError && <p className="mt-1.5 text-[11px] text-destructive">{geoError}</p>}
          </div>
        </div>
      )}
    </div>
  )
}
