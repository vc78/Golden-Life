import type { MembershipLifecycleStatus } from '@/types/membership'

const statusStyles: Record<
  MembershipLifecycleStatus,
  { label: string; className: string }
> = {
  ACTIVE: {
    label: 'Active',
    className: 'border-primary/30 bg-accent text-primary',
  },
  PAYMENT_PENDING: {
    label: 'Payment Pending',
    className: 'border-gold-border bg-gold-soft text-gold-foreground',
  },
  NOT_SUBSCRIBED: {
    label: 'Not Subscribed',
    className: 'border-border bg-surface text-muted-foreground',
  },
  EXPIRED: {
    label: 'Expired',
    className: 'border-amber-300 bg-amber-50 text-amber-800',
  },
  SUSPENDED: {
    label: 'Suspended',
    className: 'border-destructive/30 bg-destructive/10 text-destructive',
  },
  CANCELLED: {
    label: 'Cancelled',
    className: 'border-border bg-surface text-muted-foreground',
  },
}

interface MembershipStatusBadgeProps {
  status: MembershipLifecycleStatus
}

export function MembershipStatusBadge({ status }: MembershipStatusBadgeProps) {
  const config = statusStyles[status] ?? statusStyles.NOT_SUBSCRIBED
  return (
    <span
      className={`inline-flex items-center rounded-full border px-3 py-1 text-xs font-semibold ${config.className}`}
    >
      {config.label}
    </span>
  )
}
