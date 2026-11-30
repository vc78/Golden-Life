import type { AttributeDefinition } from '@/types/catalogue'

interface DynamicAttributePanelProps {
  attributeDefinitions?: AttributeDefinition[]
  attributes: Record<string, string | number | boolean>
}

function formatAttributeValue(
  value: string | number | boolean,
  unit?: string,
): string {
  if (typeof value === 'boolean') return value ? 'Yes' : 'No'
  const str = String(value).trim()
  return unit ? `${str} ${unit}` : str
}

export function DynamicAttributePanel({
  attributeDefinitions,
  attributes,
}: DynamicAttributePanelProps) {
  const entries: Array<{ group: string; label: string; value: string; order: number }> = []

  if (attributeDefinitions && attributeDefinitions.length > 0) {
    for (const def of attributeDefinitions) {
      const raw = attributes[def.key]
      if (raw === undefined || raw === null || String(raw).trim() === '') continue
      entries.push({
        group: def.displayGroup || 'Specifications',
        label: def.label,
        value: formatAttributeValue(raw, def.unit),
        order: def.displayOrder,
      })
    }
  } else {
    Object.entries(attributes).forEach(([key, raw], idx) => {
      if (raw === undefined || raw === null || String(raw).trim() === '') return
      const label = key
        .replace(/([A-Z])/g, ' $1')
        .replace(/[_-]+/g, ' ')
        .trim()
      entries.push({
        group: 'Specifications',
        label,
        value: formatAttributeValue(raw),
        order: idx,
      })
    })
  }

  if (entries.length === 0) return null

  const grouped = new Map<string, typeof entries>()
  entries
    .sort((a, b) => a.order - b.order)
    .forEach((item) => {
      const list = grouped.get(item.group) ?? []
      list.push(item)
      grouped.set(item.group, list)
    })

  return (
    <div className="space-y-6">
      {Array.from(grouped.entries()).map(([groupName, rows]) => (
        <div key={groupName} className="overflow-hidden rounded-xl border border-border bg-card">
          <div className="border-b border-border bg-surface px-5 py-3">
            <h3 className="font-display text-sm font-bold text-foreground">{groupName}</h3>
          </div>
          <dl className="divide-y divide-border">
            {rows.map((row) => (
              <div
                key={`${groupName}-${row.label}`}
                className="grid grid-cols-1 gap-1 px-5 py-3 text-sm sm:grid-cols-3 sm:gap-4"
              >
                <dt className="font-medium capitalize text-muted-foreground">{row.label}</dt>
                <dd className="text-foreground sm:col-span-2">{row.value}</dd>
              </div>
            ))}
          </dl>
        </div>
      ))}
    </div>
  )
}
