import { AlertCircle, Inbox, RefreshCw } from 'lucide-react'
import { Button } from '@/components/ui/button'

interface LoadingGridSkeletonProps {
  count?: number
  columnsClass?: string
}

export function LoadingGridSkeleton({
  count = 4,
  columnsClass = 'grid-cols-2 sm:grid-cols-3 lg:grid-cols-4',
}: LoadingGridSkeletonProps) {
  return (
    <div className={`grid gap-4 ${columnsClass}`}>
      {Array.from({ length: count }).map((_, index) => (
        <div
          key={index}
          className="animate-pulse overflow-hidden rounded-xl border border-border bg-card"
        >
          <div className="aspect-square w-full bg-surface" />
          <div className="space-y-2.5 p-4">
            <div className="h-3.5 w-1/3 rounded bg-surface" />
            <div className="h-4 w-3/4 rounded bg-surface" />
            <div className="h-4 w-1/2 rounded bg-surface" />
          </div>
        </div>
      ))}
    </div>
  )
}

interface UnavailableStateProps {
  title: string
  description: string
  onRetry?: () => void
}

export function UnavailableState({ title, description, onRetry }: UnavailableStateProps) {
  return (
    <div className="rounded-xl border border-border bg-card p-8 text-center sm:p-10">
      <div className="mx-auto flex h-11 w-11 items-center justify-center rounded-full bg-accent text-primary">
        <AlertCircle className="h-5 w-5" />
      </div>
      <h3 className="mt-4 font-display text-lg font-semibold text-foreground">{title}</h3>
      <p className="mx-auto mt-2 max-w-lg text-sm leading-relaxed text-muted-foreground">
        {description}
      </p>
      {onRetry && (
        <Button variant="outline" size="sm" className="mt-5 gap-2" onClick={onRetry}>
          <RefreshCw className="h-3.5 w-3.5" />
          <span>Try Again</span>
        </Button>
      )}
    </div>
  )
}

interface EmptyStateProps {
  title: string
  description: string
}

export function EmptyState({ title, description }: EmptyStateProps) {
  return (
    <div className="rounded-xl border border-border bg-card p-8 text-center sm:p-10">
      <div className="mx-auto flex h-11 w-11 items-center justify-center rounded-full bg-surface text-muted-foreground">
        <Inbox className="h-5 w-5" />
      </div>
      <h3 className="mt-4 font-display text-lg font-semibold text-foreground">{title}</h3>
      <p className="mx-auto mt-2 max-w-md text-sm text-muted-foreground">{description}</p>
    </div>
  )
}
