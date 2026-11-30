import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { CheckCircle2, Send, X } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useSubmitAssistanceRequest } from '@/hooks/useAssistance'
import type { AssistanceDomainSlug } from '@/types/assistance'

const requestSchema = z.object({
  subject: z.string().trim().min(4, 'Subject is required'),
  contactPhone: z
    .string()
    .trim()
    .regex(/^[0-9+\-\s]{8,15}$/, 'Enter a valid phone number'),
  city: z.string().trim().optional(),
  details: z.string().trim().min(10, 'Provide at least 10 characters of details'),
})

type FormValues = z.infer<typeof requestSchema>

interface AssistanceRequestModalProps {
  open: boolean
  domain: AssistanceDomainSlug
  title: string
  referenceId?: string
  defaultSubject?: string
  onClose: () => void
}

export function AssistanceRequestModal({
  open,
  domain,
  title,
  referenceId,
  defaultSubject = '',
  onClose,
}: AssistanceRequestModalProps) {
  const submitRequest = useSubmitAssistanceRequest()
  const [submitted, setSubmitted] = useState(false)
  const [errorMsg, setErrorMsg] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<FormValues>({
    resolver: zodResolver(requestSchema),
    defaultValues: { subject: defaultSubject },
  })

  if (!open) return null

  async function onSubmit(values: FormValues) {
    setErrorMsg(null)
    try {
      await submitRequest.mutateAsync({
        domain,
        referenceId,
        subject: values.subject,
        contactPhone: values.contactPhone,
        city: values.city,
        details: values.details,
      })
      setSubmitted(true)
      reset()
    } catch {
      setErrorMsg(
        'Unable to submit request — assistance API endpoint is currently unavailable.',
      )
    }
  }

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4"
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <div className="fixed inset-0 bg-foreground/45 backdrop-blur-xs" onClick={onClose} />
      <div className="relative z-10 w-full max-w-lg rounded-2xl border border-border bg-card p-6 shadow-xl">
        <div className="flex items-center justify-between border-b border-border pb-3">
          <h2 className="font-display text-lg font-bold text-foreground">{title}</h2>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close modal"
            className="rounded-md p-1 text-muted-foreground hover:bg-surface"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        {submitted ? (
          <div className="py-6 text-center">
            <CheckCircle2 className="mx-auto h-10 w-10 text-primary" />
            <h3 className="mt-3 font-display text-base font-bold text-foreground">
              Request Submitted
            </h3>
            <p className="mt-1 text-xs text-muted-foreground">
              Our assistance coordinator will review your request and respond shortly.
            </p>
            <Button className="mt-5" size="sm" onClick={onClose}>
              Done
            </Button>
          </div>
        ) : (
          <form onSubmit={handleSubmit(onSubmit)} className="mt-4 space-y-3.5">
            <div>
              <label className="block text-xs font-semibold text-foreground">Subject</label>
              <input
                {...register('subject')}
                className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
              {errors.subject && (
                <p className="mt-1 text-xs text-destructive">{errors.subject.message}</p>
              )}
            </div>

            <div className="grid gap-3 sm:grid-cols-2">
              <div>
                <label className="block text-xs font-semibold text-foreground">
                  Contact Phone
                </label>
                <input
                  {...register('contactPhone')}
                  placeholder="+91 98765 43210"
                  className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
                {errors.contactPhone && (
                  <p className="mt-1 text-xs text-destructive">
                    {errors.contactPhone.message}
                  </p>
                )}
              </div>
              <div>
                <label className="block text-xs font-semibold text-foreground">
                  City (Optional)
                </label>
                <input
                  {...register('city')}
                  className="mt-1 h-9 w-full rounded-lg border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-foreground">Details</label>
              <textarea
                {...register('details')}
                rows={3}
                className="mt-1 w-full rounded-lg border border-input bg-background p-3 text-sm focus:border-primary focus:outline-none"
              />
              {errors.details && (
                <p className="mt-1 text-xs text-destructive">{errors.details.message}</p>
              )}
            </div>

            {errorMsg && <p className="text-xs text-destructive">{errorMsg}</p>}

            <div className="flex justify-end gap-2 pt-2">
              <Button type="button" variant="outline" size="sm" onClick={onClose}>
                Cancel
              </Button>
              <Button
                type="submit"
                size="sm"
                className="gap-1.5"
                disabled={submitRequest.isPending}
              >
                <Send className="h-3.5 w-3.5" />
                <span>{submitRequest.isPending ? 'Submitting...' : 'Submit Request'}</span>
              </Button>
            </div>
          </form>
        )}
      </div>
    </div>
  )
}
