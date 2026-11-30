import { useState } from 'react'
import { Link } from 'react-router-dom'
import { ChevronDown, ChevronRight, RotateCcw, SlidersHorizontal, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import type { CategoryNode, FilterDefinition } from '@/types/catalogue'

interface DynamicFilterSidebarProps {
  domainSlug?: string
  categories?: CategoryNode[]
  activeCategorySlug?: string
  filterDefinitions?: FilterDefinition[]
  searchParams: URLSearchParams
  onUpdateParams: (updater: (next: URLSearchParams) => void) => void
  onResetAll: () => void
}

function CategoryTreeList({
  nodes,
  domainSlug,
  activeSlug,
  depth = 0,
}: {
  nodes: CategoryNode[]
  domainSlug?: string
  activeSlug?: string
  depth?: number
}) {
  return (
    <ul className={depth > 0 ? 'mt-1 space-y-1 border-l border-border pl-3' : 'space-y-1'}>
      {nodes
        .filter((node) => node.active)
        .sort((a, b) => a.displayOrder - b.displayOrder)
        .map((node) => {
          const target = domainSlug
            ? `/shop/${domainSlug}/${node.slug}`
            : `/shop?category=${encodeURIComponent(node.slug)}`
          const isActive = activeSlug === node.slug

          return (
            <li key={node.id}>
              <Link
                to={target}
                className={`block rounded-md px-2.5 py-1.5 text-sm transition-colors ${
                  isActive
                    ? 'bg-accent font-semibold text-primary'
                    : 'text-muted-foreground hover:bg-surface hover:text-foreground'
                }`}
              >
                {node.name}
              </Link>
              {node.children && node.children.length > 0 && (
                <CategoryTreeList
                  nodes={node.children}
                  domainSlug={domainSlug}
                  activeSlug={activeSlug}
                  depth={depth + 1}
                />
              )}
            </li>
          )
        })}
    </ul>
  )
}

function FilterGroup({
  filter,
  searchParams,
  onUpdateParams,
}: {
  filter: FilterDefinition
  searchParams: URLSearchParams
  onUpdateParams: (updater: (next: URLSearchParams) => void) => void
}) {
  const [expanded, setExpanded] = useState(true)
  const selectedValues = searchParams.getAll(filter.key)

  function toggleMultiValue(value: string) {
    onUpdateParams((next) => {
      const current = next.getAll(filter.key)
      next.delete(filter.key)
      const exists = current.includes(value)
      const updated = exists ? current.filter((v) => v !== value) : [...current, value]
      updated.forEach((v) => next.append(filter.key, v))
      next.set('page', '1')
    })
  }

  function setSingleValue(value: string) {
    onUpdateParams((next) => {
      if (!value || next.get(filter.key) === value) {
        next.delete(filter.key)
      } else {
        next.set(filter.key, value)
      }
      next.set('page', '1')
    })
  }

  return (
    <div className="border-t border-border pt-4">
      <button
        type="button"
        onClick={() => setExpanded((prev) => !prev)}
        className="flex w-full items-center justify-between text-left text-sm font-semibold text-foreground"
      >
        <span>{filter.label}</span>
        {expanded ? (
          <ChevronDown className="h-4 w-4 text-muted-foreground" />
        ) : (
          <ChevronRight className="h-4 w-4 text-muted-foreground" />
        )}
      </button>

      {expanded && (
        <div className="mt-3 space-y-2">
          {(filter.type === 'MULTI_SELECT' || filter.type === 'SELECT') &&
            filter.options?.map((option) => {
              const checked = selectedValues.includes(option.value)
              return (
                <label
                  key={option.value}
                  className="flex cursor-pointer items-center justify-between gap-2 text-sm text-muted-foreground hover:text-foreground"
                >
                  <span className="flex items-center gap-2">
                    <input
                      type={filter.type === 'MULTI_SELECT' ? 'checkbox' : 'radio'}
                      name={filter.key}
                      checked={checked}
                      onChange={() =>
                        filter.type === 'MULTI_SELECT'
                          ? toggleMultiValue(option.value)
                          : setSingleValue(option.value)
                      }
                      className="h-4 w-4 rounded border-input accent-primary"
                    />
                    <span>{option.label}</span>
                  </span>
                  {typeof option.count === 'number' && (
                    <span className="text-xs text-muted-foreground">({option.count})</span>
                  )}
                </label>
              )
            })}

          {filter.type === 'BOOLEAN' && (
            <label className="flex cursor-pointer items-center gap-2 text-sm text-muted-foreground hover:text-foreground">
              <input
                type="checkbox"
                checked={searchParams.get(filter.key) === 'true'}
                onChange={(e) =>
                  onUpdateParams((next) => {
                    if (e.target.checked) {
                      next.set(filter.key, 'true')
                    } else {
                      next.delete(filter.key)
                    }
                    next.set('page', '1')
                  })
                }
                className="h-4 w-4 rounded border-input accent-primary"
              />
              <span>Yes</span>
            </label>
          )}

          {filter.type === 'RANGE' && (
            <div className="grid grid-cols-2 gap-2">
              <input
                type="number"
                min={filter.min}
                max={filter.max}
                placeholder={filter.min !== undefined ? `Min (${filter.min})` : 'Min'}
                value={searchParams.get(`${filter.key}Min`) ?? ''}
                onChange={(e) =>
                  onUpdateParams((next) => {
                    if (e.target.value) next.set(`${filter.key}Min`, e.target.value)
                    else next.delete(`${filter.key}Min`)
                    next.set('page', '1')
                  })
                }
                className="h-9 w-full rounded-md border border-input bg-background px-2.5 text-xs text-foreground focus:border-primary focus:outline-none"
              />
              <input
                type="number"
                min={filter.min}
                max={filter.max}
                placeholder={filter.max !== undefined ? `Max (${filter.max})` : 'Max'}
                value={searchParams.get(`${filter.key}Max`) ?? ''}
                onChange={(e) =>
                  onUpdateParams((next) => {
                    if (e.target.value) next.set(`${filter.key}Max`, e.target.value)
                    else next.delete(`${filter.key}Max`)
                    next.set('page', '1')
                  })
                }
                className="h-9 w-full rounded-md border border-input bg-background px-2.5 text-xs text-foreground focus:border-primary focus:outline-none"
              />
            </div>
          )}
        </div>
      )}
    </div>
  )
}

export function DynamicFilterSidebar({
  domainSlug,
  categories,
  activeCategorySlug,
  filterDefinitions,
  searchParams,
  onUpdateParams,
  onResetAll,
}: DynamicFilterSidebarProps) {
  const [mobileOpen, setMobileOpen] = useState(false)

  const inStockOnly = searchParams.get('inStockOnly') === 'true'
  const minPrice = searchParams.get('minPrice') ?? ''
  const maxPrice = searchParams.get('maxPrice') ?? ''

  const filterBody = (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <span className="font-display text-sm font-bold uppercase tracking-wider text-foreground">
          Filters
        </span>
        <button
          type="button"
          onClick={onResetAll}
          className="inline-flex items-center gap-1 text-xs font-medium text-primary hover:underline"
        >
          <RotateCcw className="h-3 w-3" />
          <span>Reset</span>
        </button>
      </div>

      {/* Category Tree */}
      {categories && categories.length > 0 && (
        <div className="border-t border-border pt-4">
          <h3 className="text-sm font-semibold text-foreground">Categories</h3>
          <div className="mt-2.5">
            <CategoryTreeList
              nodes={categories}
              domainSlug={domainSlug}
              activeSlug={activeCategorySlug}
            />
          </div>
        </div>
      )}

      {/* Availability */}
      <div className="border-t border-border pt-4">
        <h3 className="text-sm font-semibold text-foreground">Availability</h3>
        <label className="mt-2.5 flex cursor-pointer items-center gap-2 text-sm text-muted-foreground hover:text-foreground">
          <input
            type="checkbox"
            checked={inStockOnly}
            onChange={(e) =>
              onUpdateParams((next) => {
                if (e.target.checked) next.set('inStockOnly', 'true')
                else next.delete('inStockOnly')
                next.set('page', '1')
              })
            }
            className="h-4 w-4 rounded border-input accent-primary"
          />
          <span>In stock only</span>
        </label>
      </div>

      {/* Price Range */}
      <div className="border-t border-border pt-4">
        <h3 className="text-sm font-semibold text-foreground">Price Range</h3>
        <div className="mt-2.5 grid grid-cols-2 gap-2">
          <input
            type="number"
            min={0}
            placeholder="Min"
            value={minPrice}
            onChange={(e) =>
              onUpdateParams((next) => {
                if (e.target.value) next.set('minPrice', e.target.value)
                else next.delete('minPrice')
                next.set('page', '1')
              })
            }
            className="h-9 w-full rounded-md border border-input bg-background px-2.5 text-xs text-foreground focus:border-primary focus:outline-none"
          />
          <input
            type="number"
            min={0}
            placeholder="Max"
            value={maxPrice}
            onChange={(e) =>
              onUpdateParams((next) => {
                if (e.target.value) next.set('maxPrice', e.target.value)
                else next.delete('maxPrice')
                next.set('page', '1')
              })
            }
            className="h-9 w-full rounded-md border border-input bg-background px-2.5 text-xs text-foreground focus:border-primary focus:outline-none"
          />
        </div>
      </div>

      {/* Backend-Driven Domain Filters */}
      {filterDefinitions?.map((filter) => (
        <FilterGroup
          key={filter.key}
          filter={filter}
          searchParams={searchParams}
          onUpdateParams={onUpdateParams}
        />
      ))}
    </div>
  )

  return (
    <>
      {/* Mobile Filter Trigger */}
      <div className="lg:hidden">
        <Button
          variant="outline"
          size="sm"
          className="gap-2"
          onClick={() => setMobileOpen(true)}
        >
          <SlidersHorizontal className="h-4 w-4" />
          <span>Filters</span>
        </Button>
      </div>

      {/* Desktop Sticky Sidebar */}
      <aside className="hidden w-64 shrink-0 lg:block">
        <div className="sticky top-24 rounded-xl border border-border bg-card p-5">
          {filterBody}
        </div>
      </aside>

      {/* Mobile Drawer */}
      {mobileOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden">
          <div
            className="fixed inset-0 bg-foreground/30 backdrop-blur-xs"
            onClick={() => setMobileOpen(false)}
          />
          <div className="relative z-10 flex h-full w-80 max-w-[85vw] flex-col overflow-y-auto bg-card p-5 shadow-xl">
            <div className="mb-4 flex items-center justify-between border-b border-border pb-3">
              <span className="font-display text-base font-bold text-foreground">
                Refine Results
              </span>
              <Button
                variant="ghost"
                size="icon"
                onClick={() => setMobileOpen(false)}
                aria-label="Close filters"
              >
                <X className="h-4 w-4" />
              </Button>
            </div>
            {filterBody}
          </div>
        </div>
      )}
    </>
  )
}
