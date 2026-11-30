import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { CheckCircle2, Headphones, HelpCircle, RefreshCw, ShieldCheck } from 'lucide-react'
import { Button } from '@/components/ui/button'

const supportSchema = z.object({
  name: z.string().trim().min(2, 'Name is required'),
  email: z.string().trim().email('Enter a valid email address'),
  topic: z.string().trim().min(1, 'Select a topic'),
  message: z.string().trim().min(10, 'Message must be at least 10 characters'),
})

type SupportFormValues = z.infer<typeof supportSchema>

export function SupportPage() {
  const [submitted, setSubmitted] = useState(false)

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<SupportFormValues>({
    resolver: zodResolver(supportSchema),
  })

  async function onSubmit(_values: SupportFormValues) {
    setSubmitted(true)
    reset()
  }

  return (
    <div className="mx-auto max-w-6xl px-4 py-10 sm:px-6 lg:px-8 lg:py-12">
      <div className="border-b border-border pb-6">
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          Customer Care &amp; Support
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Assistance for marketplace orders, membership plans, returns, and policies.
        </p>
      </div>

      <div className="mt-8 grid gap-8 lg:grid-cols-12">
        {/* Support Form */}
        <section className="rounded-xl border border-border bg-card p-6 lg:col-span-7">
          <h2 className="flex items-center gap-2 font-display text-lg font-bold text-foreground">
            <Headphones className="h-5 w-5 text-primary" />
            <span>Send Us a Message</span>
          </h2>

          <form onSubmit={handleSubmit(onSubmit)} className="mt-5 space-y-4">
            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <label className="block text-xs font-semibold text-foreground">Your Name</label>
                <input
                  {...register('name')}
                  className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
                {errors.name && (
                  <p className="mt-1 text-xs text-destructive">{errors.name.message}</p>
                )}
              </div>

              <div>
                <label className="block text-xs font-semibold text-foreground">
                  Email Address
                </label>
                <input
                  type="email"
                  {...register('email')}
                  className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
                {errors.email && (
                  <p className="mt-1 text-xs text-destructive">{errors.email.message}</p>
                )}
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-foreground">Topic</label>
              <select
                {...register('topic')}
                className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              >
                <option value="">Select a support topic...</option>
                <option value="order">Order &amp; Delivery Support</option>
                <option value="returns">Returns &amp; Refunds</option>
                <option value="membership">Membership &amp; Kit Inquiry</option>
                <option value="services">Member Services</option>
                <option value="general">General Inquiry</option>
              </select>
              {errors.topic && (
                <p className="mt-1 text-xs text-destructive">{errors.topic.message}</p>
              )}
            </div>

            <div>
              <label className="block text-xs font-semibold text-foreground">Message</label>
              <textarea
                {...register('message')}
                rows={4}
                className="mt-1.5 w-full rounded-md border border-input bg-background p-3 text-sm focus:border-primary focus:outline-none"
              />
              {errors.message && (
                <p className="mt-1 text-xs text-destructive">{errors.message.message}</p>
              )}
            </div>

            {submitted && (
              <p className="flex items-center gap-1.5 text-xs font-medium text-primary">
                <CheckCircle2 className="h-4 w-4" />
                <span>
                  Your inquiry has been prepared. Connect the backend support endpoint to dispatch tickets.
                </span>
              </p>
            )}

            <Button type="submit" disabled={isSubmitting}>
              Submit Inquiry
            </Button>
          </form>
        </section>

        {/* Policies & Help Sections */}
        <aside className="space-y-4 lg:col-span-5">
          <div id="help" className="rounded-xl border border-border bg-card p-5">
            <h3 className="flex items-center gap-2 font-display text-base font-bold text-foreground">
              <HelpCircle className="h-4 w-4 text-primary" />
              <span>Help Centre</span>
            </h3>
            <p className="mt-1.5 text-sm text-muted-foreground">
              Browse product domains, select variants on product pages, and review backend-verified totals in your cart before placing an order.
            </p>
          </div>

          <div id="returns" className="rounded-xl border border-border bg-card p-5">
            <h3 className="flex items-center gap-2 font-display text-base font-bold text-foreground">
              <RefreshCw className="h-4 w-4 text-primary" />
              <span>Returns &amp; Refunds</span>
            </h3>
            <p className="mt-1.5 text-sm text-muted-foreground">
              Official return and refund eligibility rules will be displayed here as configured by Golden Life store policies.
            </p>
          </div>

          <div id="privacy" className="rounded-xl border border-border bg-card p-5">
            <h3 className="flex items-center gap-2 font-display text-base font-bold text-foreground">
              <ShieldCheck className="h-4 w-4 text-primary" />
              <span>Privacy &amp; Terms</span>
            </h3>
            <p className="mt-1.5 text-sm text-muted-foreground">
              Customer account data, shipping details, and membership records are handled strictly according to Golden Life security policies.
            </p>
          </div>
        </aside>
      </div>
    </div>
  )
}
