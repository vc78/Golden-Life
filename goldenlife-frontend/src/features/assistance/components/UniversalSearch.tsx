import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ArrowRight, Search } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useDebounce } from '@/hooks/useDebounce'
import { useUniversalAssistanceSearch } from '@/hooks/useAssistance'
import { DataSourceBadge } from '@/features/assistance/components/DataSourceBadge'
import type { AssistanceDomainSlug } from '@/types/assistance'

function detectDomainRoute(query: string): string {
  const q = query.toLowerCase()
  const encoded = encodeURIComponent(query.trim())
  if (/(plot|land|house|apartment|building|rent|sale|flat|warehouse|office|shop)/.test(q)) {
    return `/assistance/real-estate?q=${encoded}`
  }
  if (/(insurance|policy|premium|claim|vehicle|travel|term)/.test(q)) {
    return `/assistance/insurance?q=${encoded}`
  }
  if (/(scholarship|college|university|admission|course|exam|study|internship)/.test(q)) {
    return `/assistance/education?q=${encoded}`
  }
  if (/(hospital|clinic|doctor|lab|diagnostic|pharmacy|ambulance|blood|health)/.test(q)) {
    return `/assistance/healthcare?q=${encoded}`
  }
  if (/(loan|msme|startup|grant|gst|business|scheme|funding|women)/.test(q)) {
    return `/assistance/business?q=${encoded}`
  }
  if (/(job|fresher|remote|work from home|salary|career|hiring|apprentice|vacancy)/.test(q)) {
    return `/assistance/employment?q=${encoded}`
  }
  return `/assistance/real-estate?q=${encoded}`
}

const domainLabels: Record<AssistanceDomainSlug, string> = {
  insurance: 'Insurance',
  'real-estate': 'Real Estate',
  education: 'Education',
  healthcare: 'Healthcare',
  business: 'Small Business',
  employment: 'Employment',
}

interface UniversalSearchProps {
  city?: string
}

export function UniversalSearch({ city }: UniversalSearchProps) {
  const [query, setQuery] = useState('')
  const [focused, setFocused] = useState(false)
  const navigate = useNavigate()
  const debounced = useDebounce(query, 250)
  const { data: results = [] } = useUniversalAssistanceSearch(debounced, city)

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    if (!query.trim()) return
    setFocused(false)
    navigate(detectDomainRoute(query))
  }

  return (
    <div className="relative flex-1">
      <form onSubmit={handleSubmit} className="flex items-center gap-2">
        <div className="relative flex-1">
          <Search className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <input
            type="search"
            value={query}
            onFocus={() => setFocused(true)}
            onBlur={() => window.setTimeout(() => setFocused(false), 180)}
            onChange={(e) => setQuery(e.target.value)}
            placeholder='Try "Residential plots in Hyderabad", "Health insurance", "Jobs for freshers"...'
            className="h-11 w-full rounded-xl border border-input bg-card pl-10 pr-4 text-sm text-foreground placeholder:text-muted-foreground focus:border-primary focus:outline-none"
          />
        </div>
        <Button type="submit" size="default" className="h-11 rounded-xl px-5">
          Search
        </Button>
      </form>

      {focused && results.length > 0 && (
        <div className="absolute left-0 right-0 top-13 z-40 rounded-2xl border border-border bg-card p-2 shadow-xl">
          {results.map((item) => (
            <Link
              key={`${item.domain}-${item.id}`}
              to={item.href}
              className="flex items-center justify-between gap-3 rounded-xl px-3 py-2.5 hover:bg-surface"
            >
              <div>
                <p className="text-sm font-semibold text-foreground">{item.title}</p>
                <p className="text-xs text-muted-foreground">
                  {domainLabels[item.domain]} · {item.subtitle}
                </p>
              </div>
              <div className="flex items-center gap-2">
                <DataSourceBadge status={item.status} />
                <ArrowRight className="h-3.5 w-3.5 text-muted-foreground" />
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  )
}
