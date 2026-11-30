import type { DataSourceStatus } from '@/types/assistance'

const badgeConfig: Record<DataSourceStatus, { label: string; className: string }> = {
  LIVE_DATA: {
    label: 'Live Data',
    className: 'border-primary/30 bg-accent text-primary',
  },
  RECENTLY_UPDATED: {
    label: 'Recently Updated',
    className: 'border-secondary/30 bg-accent/70 text-primary',
  },
  PENDING_VERIFICATION: {
    label: 'Pending Verification',
    className: 'border-gold-border bg-gold-soft text-gold-foreground',
  },
  SAMPLE_DATA: {
    label: 'Sample Data',
    className: 'border-border bg-surface text-muted-foreground',
  },
}

export function DataSourceBadge({ status }: { status: DataSourceStatus }) {
  const cfg = badgeConfig[status] ?? badgeConfig.PENDING_VERIFICATION
  return (
    <span
      className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-[10px] font-semibold ${cfg.className}`}
    >
      {cfg.label}
    </span>
  )
}
