import { Link } from 'react-router-dom'
import { Button } from '@/components/ui/button'

export function NotFoundPage() {
  return (
    <div className="mx-auto flex min-h-[60vh] max-w-md flex-col items-center justify-center px-4 text-center">
      <span className="text-sm font-semibold text-secondary">404</span>
      <h1 className="mt-2 font-display text-2xl font-bold text-foreground">
        Page Not Found
      </h1>
      <p className="mt-2 text-sm text-muted-foreground">
        The page you requested does not exist or has not been implemented yet.
      </p>
      <Link to="/" className="mt-6">
        <Button>Return Home</Button>
      </Link>
    </div>
  )
}
