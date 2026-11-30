export interface ExportColumn<T> {
  header: string
  accessor: (row: T) => string | number | null | undefined
}

export interface ReportSummaryItem {
  label: string
  value: string | number
}

function escapeCsv(val: unknown): string {
  const str = val === null || val === undefined ? '' : String(val)
  if (str.includes(',') || str.includes('"') || str.includes('\n')) {
    return `"${str.replace(/"/g, '""')}"`
  }
  return str
}

function escapeHtml(val: unknown): string {
  const str = val === null || val === undefined ? '' : String(val)
  return str
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
}

export function exportToCsv<T>(filename: string, columns: ExportColumn<T>[], rows: T[]) {
  const header = columns.map((c) => escapeCsv(c.header)).join(',')
  const body = rows
    .map((r) => columns.map((c) => escapeCsv(c.accessor(r))).join(','))
    .join('\n')
  const blob = new Blob([`\uFEFF${header}\n${body}`], { type: 'text/csv;charset=utf-8;' })
  triggerDownload(blob, `${filename}.csv`)
}

export function exportToExcel<T>(
  filename: string,
  title: string,
  columns: ExportColumn<T>[],
  rows: T[],
  summary?: ReportSummaryItem[],
) {
  const summaryHtml = summary?.length
    ? `<table style="margin-bottom:12px;border-collapse:collapse;">
        <tr>${summary.map((s) => `<th style="border:1px solid #ccc;padding:6px;background:#14532D;color:#fff;">${escapeHtml(s.label)}</th>`).join('')}</tr>
        <tr>${summary.map((s) => `<td style="border:1px solid #ccc;padding:6px;font-weight:bold;">${escapeHtml(s.value)}</td>`).join('')}</tr>
      </table>`
    : ''

  const tableHtml = `
    <html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:x="urn:schemas-microsoft-com:office:excel">
    <head><meta charset="UTF-8" /></head>
    <body>
      <h2>GoldenLife — ${escapeHtml(title)}</h2>
      <p>Generated: ${escapeHtml(new Date().toLocaleString())}</p>
      ${summaryHtml}
      <table border="1" style="border-collapse:collapse;">
        <thead>
          <tr>${columns.map((c) => `<th style="background:#14532D;color:#ffffff;padding:6px;">${escapeHtml(c.header)}</th>`).join('')}</tr>
        </thead>
        <tbody>
          ${rows
            .map(
              (r) =>
                `<tr>${columns.map((c) => `<td style="padding:5px;">${escapeHtml(c.accessor(r))}</td>`).join('')}</tr>`,
            )
            .join('')}
        </tbody>
      </table>
    </body></html>`

  const blob = new Blob([tableHtml], { type: 'application/vnd.ms-excel;charset=utf-8;' })
  triggerDownload(blob, `${filename}.xls`)
}

export function exportToPdfReport<T>(
  title: string,
  dateRangeLabel: string,
  columns: ExportColumn<T>[],
  rows: T[],
  summary?: ReportSummaryItem[],
) {
  const win = window.open('', '_blank', 'width=1024,height=768')
  if (!win) return

  const summaryHtml = summary?.length
    ? `<div class="summary-grid">
        ${summary
          .map(
            (s) =>
              `<div class="kpi"><div class="kpi-label">${escapeHtml(s.label)}</div><div class="kpi-val">${escapeHtml(s.value)}</div></div>`,
          )
          .join('')}
      </div>`
    : ''

  win.document.write(`<!doctype html>
  <html>
  <head>
    <meta charset="utf-8" />
    <title>GoldenLife — ${escapeHtml(title)}</title>
    <style>
      @page { size: A4 landscape; margin: 16mm; @bottom-right { content: "Page " counter(page) " of " counter(pages); font-size: 10px; color: #555; } }
      body { font-family: 'Segoe UI', Arial, sans-serif; color: #20251F; margin: 0; padding: 20px; }
      .header { display: flex; justify-content: space-between; align-items: flex-end; border-bottom: 3px solid #14532D; padding-bottom: 12px; margin-bottom: 18px; }
      .brand { font-size: 22px; font-weight: 700; color: #14532D; }
      .brand span { color: #D9A321; }
      .meta { text-align: right; font-size: 11px; color: #555; }
      h1 { margin: 4px 0 0; font-size: 18px; color: #173F2B; }
      .summary-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 10px; margin-bottom: 18px; }
      .kpi { border: 1px solid #E5DEC9; background: #FFFDF7; border-radius: 8px; padding: 10px 12px; }
      .kpi-label { font-size: 10px; text-transform: uppercase; color: #666; letter-spacing: 0.05em; }
      .kpi-val { font-size: 16px; font-weight: 700; color: #14532D; margin-top: 4px; }
      table { width: 100%; border-collapse: collapse; font-size: 11px; }
      th { background: #14532D; color: #FFFDF7; text-align: left; padding: 8px; font-weight: 600; }
      td { border-bottom: 1px solid #E5DEC9; padding: 7px 8px; }
      tr:nth-child(even) td { background: #FAF7EE; }
      .footer { margin-top: 20px; font-size: 10px; color: #666; display: flex; justify-content: space-between; border-top: 1px solid #ddd; padding-top: 8px; }
    </style>
  </head>
  <body>
    <div class="header">
      <div>
        <div class="brand">Golden<span>Life</span> Enterprise</div>
        <h1>${escapeHtml(title)}</h1>
      </div>
      <div class="meta">
        <div>Date Range: <strong>${escapeHtml(dateRangeLabel)}</strong></div>
        <div>Generated: ${escapeHtml(new Date().toLocaleString())}</div>
        <div>Records: ${rows.length}</div>
      </div>
    </div>
    ${summaryHtml}
    <table>
      <thead>
        <tr>${columns.map((c) => `<th>${escapeHtml(c.header)}</th>`).join('')}</tr>
      </thead>
      <tbody>
        ${rows
          .map(
            (r) =>
              `<tr>${columns.map((c) => `<td>${escapeHtml(c.accessor(r))}</td>`).join('')}</tr>`,
          )
          .join('')}
      </tbody>
    </table>
    <div class="footer">
      <span>GoldenLife — Confidential Business Report</span>
      <span>Total Records: ${rows.length}</span>
    </div>
    <script>window.onload = () => { window.print(); }</script>
  </body>
  </html>`)
  win.document.close()
}

function triggerDownload(blob: Blob, filename: string) {
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  document.body.appendChild(a)
  a.click()
  a.remove()
  URL.revokeObjectURL(url)
}
