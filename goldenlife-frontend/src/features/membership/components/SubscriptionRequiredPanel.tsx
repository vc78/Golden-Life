import { Link } from 'react-router-dom'
import { Crown, Lock } from 'lucide-react'
import { Button } from '@/components/ui/button'

interface SubscriptionRequiredPanelProps {
  benefitName: string
  reason?: string
}

export function SubscriptionRequiredPanel({
  benefitName,
  reason,
}: SubscriptionRequiredPanelProps) {
  return (
    <div className="rounded-xl border border-gold-border bg-gold-soft/70 p-6">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div className="flex items-start gap-3">
          <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-primary text-gold">
            <Lock className="h-5 w-5" />
          </div>
          <div>
            <h3 className="font-display text-base font-bold text-foreground">
              Membership Activation Required for {benefitName}
            </h3>
            <p className="mt-1 text-sm text-gold-foreground">
              {reason ||
                'Active Golden Life membership is required to download protected documents and submit service requests. Access is verified by the backend.'}
            </p>
          </div>
        </div>

        <Link to="/membership/status" className="shrink-0">
          <Button className="gap-2">
            <Crown className="h-4 w-4 text-gold" />
            <span>View Plans &amp; Activate</span>
          </Button>
        </Link>
      </div>
    </div>
  )
}
