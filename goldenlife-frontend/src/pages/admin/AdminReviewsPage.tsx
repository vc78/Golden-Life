import { useState } from 'react'
import { Check, EyeOff, Search, Star, Trash2, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  hasModulePermission,
  useAdminReviews,
  useDeleteReview,
  useModerateReview,
  useMyAdminProfile,
} from '@/hooks/useAdminEnterprise'

export function AdminReviewsPage() {
  const { data: profile } = useMyAdminProfile()
  const [rating, setRating] = useState<number | undefined>()
  const [status, setStatus] = useState('')
  const [q, setQ] = useState('')

  const { data: reviews, isLoading } = useAdminReviews(rating, status || undefined, q || undefined)
  const moderateReview = useModerateReview()
  const deleteReview = useDeleteReview()

  const canApprove = hasModulePermission(profile, 'REVIEWS', 'approve')
  const canDelete = hasModulePermission(profile, 'REVIEWS', 'delete')

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3 border-b border-border pb-4">
        <div>
          <h1 className="font-display text-2xl font-bold tracking-tight text-foreground">
            Reviews Moderation
          </h1>
          <p className="mt-1 text-sm text-muted-foreground">
            Approve, reject, hide, or remove customer product reviews before public display.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <div className="relative">
            <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-muted-foreground" />
            <input
              value={q}
              onChange={(e) => setQ(e.target.value)}
              placeholder="Search product or customer…"
              className="h-9 rounded-md border border-border bg-background pl-9 pr-3 text-xs"
            />
          </div>
          <select
            value={rating ?? ''}
            onChange={(e) => setRating(e.target.value ? Number(e.target.value) : undefined)}
            className="h-9 rounded-md border border-border bg-background px-2.5 text-xs"
          >
            <option value="">All Ratings</option>
            {[5, 4, 3, 2, 1].map((r) => (
              <option key={r} value={r}>
                {r} Stars
              </option>
            ))}
          </select>
          <select
            value={status}
            onChange={(e) => setStatus(e.target.value)}
            className="h-9 rounded-md border border-border bg-background px-2.5 text-xs"
          >
            <option value="">All Statuses</option>
            <option value="PENDING">PENDING</option>
            <option value="APPROVED">APPROVED</option>
            <option value="REJECTED">REJECTED</option>
            <option value="HIDDEN">HIDDEN</option>
          </select>
        </div>
      </div>

      {isLoading ? (
        <p className="text-sm text-muted-foreground">Loading reviews…</p>
      ) : (reviews?.length ?? 0) === 0 ? (
        <div className="rounded-xl border border-border bg-card p-8 text-center text-sm text-muted-foreground">
          No customer reviews match your filter.
        </div>
      ) : (
        <div className="space-y-3">
          {(reviews ?? []).map((rev) => (
            <div
              key={rev.reviewId}
              className="flex flex-col justify-between gap-4 rounded-xl border border-border bg-card p-4 sm:flex-row sm:items-center"
            >
              <div className="space-y-1">
                <div className="flex flex-wrap items-center gap-2">
                  <span className="font-semibold text-foreground">{rev.productName}</span>
                  <span className="inline-flex items-center gap-0.5 rounded-full bg-amber-500/15 px-2 py-0.5 text-xs font-semibold text-amber-800">
                    <Star className="h-3 w-3 fill-amber-500 text-amber-500" />
                    {rev.rating}
                  </span>
                  <span className="rounded-full bg-surface px-2 py-0.5 text-[11px] font-semibold">
                    {rev.status}
                  </span>
                  {rev.verifiedPurchase && (
                    <span className="rounded-full bg-primary/10 px-2 py-0.5 text-[11px] font-semibold text-primary">
                      Verified Purchase
                    </span>
                  )}
                </div>
                {rev.title && <p className="text-sm font-medium">{rev.title}</p>}
                {rev.comment && <p className="text-xs text-muted-foreground">{rev.comment}</p>}
                <p className="text-[11px] text-muted-foreground">
                  By {rev.customerName} · {new Date(rev.createdAt).toLocaleString()}
                </p>
              </div>

              <div className="flex flex-wrap items-center gap-2">
                {canApprove && (
                  <>
                    <Button
                      size="sm"
                      variant="outline"
                      onClick={() =>
                        moderateReview.mutate({ reviewId: rev.reviewId, status: 'APPROVED' })
                      }
                    >
                      <Check className="mr-1 h-3.5 w-3.5 text-primary" />
                      Approve
                    </Button>
                    <Button
                      size="sm"
                      variant="outline"
                      onClick={() =>
                        moderateReview.mutate({ reviewId: rev.reviewId, status: 'REJECTED' })
                      }
                    >
                      <X className="mr-1 h-3.5 w-3.5 text-destructive" />
                      Reject
                    </Button>
                    <Button
                      size="sm"
                      variant="outline"
                      onClick={() =>
                        moderateReview.mutate({ reviewId: rev.reviewId, status: 'HIDDEN' })
                      }
                    >
                      <EyeOff className="mr-1 h-3.5 w-3.5" />
                      Hide
                    </Button>
                  </>
                )}
                {canDelete && (
                  <Button
                    size="sm"
                    variant="outline"
                    onClick={() => deleteReview.mutate(rev.reviewId)}
                  >
                    <Trash2 className="h-3.5 w-3.5 text-destructive" />
                  </Button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
