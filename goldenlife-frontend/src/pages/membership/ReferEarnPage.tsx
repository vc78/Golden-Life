import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Check, Copy, Info, MessageCircle, Share2 } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useReferralSummary } from '@/hooks/useMembership'
import {
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'

export function ReferEarnPage() {
  const { data: summary, isLoading, isError, refetch } = useReferralSummary()
  const [copiedField, setCopiedField] = useState<'code' | 'link' | null>(null)

  async function copyText(text: string, field: 'code' | 'link') {
    try {
      await navigator.clipboard.writeText(text)
      setCopiedField(field)
      window.setTimeout(() => setCopiedField(null), 2000)
    } catch {
      // Clipboard API unavailable
    }
  }

  function handleWhatsAppShare(link: string, code: string) {
    const message = encodeURIComponent(
      `Join Golden Life using my referral link: ${link} (Referral Code: ${code})`,
    )
    window.open(`https://wa.me/?text=${message}`, '_blank', 'noopener,noreferrer')
  }

  async function handleNativeShare(link: string) {
    if (navigator.share) {
      try {
        await navigator.share({
          title: 'Join Golden Life',
          text: 'Explore Golden Life marketplace and membership services.',
          url: link,
        })
      } catch {
        // User cancelled share
      }
    } else {
      await copyText(link, 'link')
    }
  }

  return (
    <div className="space-y-8">
      <div className="border-b border-border pb-5">
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          Refer &amp; Earn
        </h1>
        <p className="mt-1.5 max-w-2xl text-sm text-muted-foreground">
          Share your unique Golden Life referral link. Attribution is preserved through registration and eligible purchases, subject to verification and policy approval.
        </p>
      </div>

      {isLoading ? (
        <LoadingGridSkeleton count={2} columnsClass="grid-cols-1 md:grid-cols-2" />
      ) : isError || !summary ? (
        <UnavailableState
          title="Referral Link Unavailable"
          description="Your unique referral code, shareable link, and approved referral policy terms will load here once connected to /api/referrals/me."
          onRetry={() => refetch()}
        />
      ) : (
        <>
          {/* Referral Code & Link Card */}
          <section className="rounded-2xl border border-gold-border bg-gradient-to-br from-card to-gold-soft/50 p-6 sm:p-8">
            <div className="grid gap-6 lg:grid-cols-2">
              <div>
                <span className="text-xs font-semibold uppercase tracking-wider text-gold-foreground">
                  Your Referral Code
                </span>
                <div className="mt-2 flex items-center gap-2">
                  <code className="rounded-lg border border-gold-border bg-card px-4 py-2.5 font-display text-lg font-bold tracking-wider text-primary">
                    {summary.referralCode}
                  </code>
                  <Button
                    variant="outline"
                    size="sm"
                    className="gap-1.5"
                    onClick={() => copyText(summary.referralCode, 'code')}
                  >
                    {copiedField === 'code' ? (
                      <>
                        <Check className="h-3.5 w-3.5 text-primary" />
                        <span>Copied</span>
                      </>
                    ) : (
                      <>
                        <Copy className="h-3.5 w-3.5" />
                        <span>Copy Code</span>
                      </>
                    )}
                  </Button>
                </div>
              </div>

              <div>
                <span className="text-xs font-semibold uppercase tracking-wider text-gold-foreground">
                  Your Referral Link
                </span>
                <div className="mt-2 flex flex-wrap items-center gap-2">
                  <input
                    type="text"
                    readOnly
                    value={summary.referralLink}
                    aria-label="Referral link"
                    className="h-10 min-w-0 flex-1 rounded-lg border border-input bg-card px-3 text-xs text-foreground focus:outline-none"
                  />
                  <Button
                    variant="outline"
                    size="sm"
                    className="gap-1.5"
                    onClick={() => copyText(summary.referralLink, 'link')}
                  >
                    {copiedField === 'link' ? (
                      <>
                        <Check className="h-3.5 w-3.5 text-primary" />
                        <span>Copied</span>
                      </>
                    ) : (
                      <>
                        <Copy className="h-3.5 w-3.5" />
                        <span>Copy Link</span>
                      </>
                    )}
                  </Button>
                </div>
              </div>
            </div>

            <div className="mt-6 flex flex-wrap items-center gap-3 border-t border-gold-border/60 pt-5">
              <Button
                className="gap-2"
                onClick={() => handleWhatsAppShare(summary.referralLink, summary.referralCode)}
              >
                <MessageCircle className="h-4 w-4" />
                <span>Share on WhatsApp</span>
              </Button>
              <Button
                variant="outline"
                className="gap-2"
                onClick={() => handleNativeShare(summary.referralLink)}
              >
                <Share2 className="h-4 w-4" />
                <span>Share Link</span>
              </Button>
              <Link to="/membership/referrals">
                <Button variant="ghost">View Referral Dashboard</Button>
              </Link>
            </div>
          </section>

          {/* Instructions & Policy Terms */}
          <div className="grid gap-6 lg:grid-cols-2">
            <section className="rounded-xl border border-border bg-card p-6">
              <h2 className="font-display text-base font-bold text-foreground">
                How Referrals Work
              </h2>
              {summary.instructions.length > 0 ? (
                <ol className="mt-4 list-decimal space-y-2.5 pl-5 text-sm text-muted-foreground">
                  {summary.instructions.map((step) => (
                    <li key={step}>{step}</li>
                  ))}
                </ol>
              ) : (
                <p className="mt-3 text-sm text-muted-foreground">
                  Referral instructions are awaiting authorized business configuration.
                </p>
              )}
            </section>

            <section className="rounded-xl border border-border bg-card p-6">
              <h2 className="font-display text-base font-bold text-foreground">
                Referral Terms &amp; Eligibility
              </h2>
              {summary.terms.length > 0 ? (
                <ul className="mt-4 list-disc space-y-2 pl-5 text-sm text-muted-foreground">
                  {summary.terms.map((term) => (
                    <li key={term}>{term}</li>
                  ))}
                </ul>
              ) : (
                <p className="mt-3 text-sm text-muted-foreground">
                  Referral policy terms are awaiting authorized business configuration.
                </p>
              )}
            </section>
          </div>

          <div className="flex items-start gap-2.5 rounded-xl border border-border bg-surface p-4 text-xs text-muted-foreground">
            <Info className="mt-0.5 h-4 w-4 shrink-0 text-primary" />
            <span>
              A referred customer registering is not equivalent to a qualified sale. All rewards undergo backend sale verification, policy eligibility checks, compliance review, and finance approval.
            </span>
          </div>
        </>
      )}
    </div>
  )
}
