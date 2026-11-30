import { Link } from 'react-router-dom'
import { ArrowRight, Layers } from 'lucide-react'
import type { ShoppingDomain } from '@/types/catalogue'

interface DomainCardProps {
  domain: ShoppingDomain
}

export function DomainCard({ domain }: DomainCardProps) {
  return (
    <Link
      to={`/shop/${domain.slug}`}
      className="group flex flex-col overflow-hidden rounded-xl border border-border bg-card transition-colors hover:border-secondary"
    >
      <div className="aspect-[4/3] w-full overflow-hidden bg-surface">
        {domain.imageUrl ? (
          <img
            src={domain.imageUrl}
            alt={domain.name}
            loading="lazy"
            className="h-full w-full object-cover transition-transform duration-300 group-hover:scale-103"
          />
        ) : (
          <div className="flex h-full w-full items-center justify-center bg-accent/50 text-primary">
            <Layers className="h-10 w-10 stroke-[1.5]" />
          </div>
        )}
      </div>

      <div className="flex flex-1 flex-col justify-between p-4">
        <div>
          <h3 className="font-display text-base font-semibold text-foreground group-hover:text-primary">
            {domain.name}
          </h3>
          <p className="mt-1 line-clamp-2 text-xs leading-relaxed text-muted-foreground">
            {domain.description}
          </p>
        </div>

        <span className="mt-3 inline-flex items-center gap-1 text-xs font-semibold text-primary">
          <span>Explore {domain.name}</span>
          <ArrowRight className="h-3.5 w-3.5 transition-transform group-hover:translate-x-0.5" />
        </span>
      </div>
    </Link>
  )
}
