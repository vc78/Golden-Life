import { useState, type FormEvent } from 'react'
import { Clock, Search, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useDebounce } from '@/hooks/useDebounce'
import { useSearchSuggestions } from '@/hooks/useCatalogue'

const RECENT_SEARCHES_KEY = 'gl_recent_searches'
const MAX_RECENT = 5

function loadRecentSearches(): string[] {
  try {
    const raw = window.localStorage.getItem(RECENT_SEARCHES_KEY)
    if (!raw) return []
    const parsed = JSON.parse(raw)
    return Array.isArray(parsed) ? parsed.filter((x) => typeof x === 'string') : []
  } catch {
    return []
  }
}

function saveRecentSearch(term: string) {
  try {
    const existing = loadRecentSearches().filter(
      (item) => item.toLowerCase() !== term.toLowerCase(),
    )
    const updated = [term, ...existing].slice(0, MAX_RECENT)
    window.localStorage.setItem(RECENT_SEARCHES_KEY, JSON.stringify(updated))
  } catch {
    // Ignore storage errors
  }
}

interface CatalogueSearchBarProps {
  initialValue?: string
  onSearch: (query: string) => void
}

export function CatalogueSearchBar({ initialValue = '', onSearch }: CatalogueSearchBarProps) {
  const [input, setInput] = useState(initialValue)
  const [focused, setFocused] = useState(false)
  const [recent, setRecent] = useState<string[]>(() => loadRecentSearches())

  const debouncedInput = useDebounce(input, 250)
  const { data: suggestions = [] } = useSearchSuggestions(debouncedInput)

  function commitSearch(value: string) {
    const trimmed = value.trim()
    setFocused(false)
    if (trimmed) {
      saveRecentSearch(trimmed)
      setRecent(loadRecentSearches())
    }
    onSearch(trimmed)
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    commitSearch(input)
  }

  const showDropdown =
    focused && (suggestions.length > 0 || (input.trim().length === 0 && recent.length > 0))

  return (
    <div className="relative flex-1">
      <form onSubmit={handleSubmit} className="flex items-center gap-2">
        <div className="relative flex-1">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <input
            type="search"
            value={input}
            onFocus={() => setFocused(true)}
            onBlur={() => window.setTimeout(() => setFocused(false), 150)}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Search by product name, brand, SKU, category..."
            className="h-10 w-full rounded-md border border-input bg-card pl-9 pr-8 text-sm text-foreground placeholder:text-muted-foreground focus:border-primary focus:outline-none"
          />
          {input && (
            <button
              type="button"
              onClick={() => {
                setInput('')
                onSearch('')
              }}
              aria-label="Clear search"
              className="absolute right-2.5 top-1/2 -translate-y-1/2 text-muted-foreground hover:text-foreground"
            >
              <X className="h-4 w-4" />
            </button>
          )}
        </div>
        <Button type="submit" size="default">
          Search
        </Button>
      </form>

      {showDropdown && (
        <div className="absolute left-0 right-0 top-11 z-30 rounded-lg border border-border bg-card p-2 shadow-lg">
          {suggestions.length > 0 ? (
            <div>
              <p className="px-2.5 py-1 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                Suggestions
              </p>
              {suggestions.map((item) => (
                <button
                  key={item}
                  type="button"
                  onMouseDown={() => {
                    setInput(item)
                    commitSearch(item)
                  }}
                  className="flex w-full items-center gap-2 rounded-md px-2.5 py-2 text-left text-sm text-foreground hover:bg-surface"
                >
                  <Search className="h-3.5 w-3.5 text-muted-foreground" />
                  <span>{item}</span>
                </button>
              ))}
            </div>
          ) : (
            <div>
              <p className="px-2.5 py-1 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                Recent Searches
              </p>
              {recent.map((item) => (
                <button
                  key={item}
                  type="button"
                  onMouseDown={() => {
                    setInput(item)
                    commitSearch(item)
                  }}
                  className="flex w-full items-center gap-2 rounded-md px-2.5 py-2 text-left text-sm text-foreground hover:bg-surface"
                >
                  <Clock className="h-3.5 w-3.5 text-muted-foreground" />
                  <span>{item}</span>
                </button>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  )
}
