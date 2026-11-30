import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { CheckCircle2, ChevronRight, FileText, Lock, Send } from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  useConfirmServiceCompletion,
  useCreateServiceRequest,
  useMyMembership,
  useMyServiceRequests,
  useSubmitServiceFeedback,
} from '@/hooks/useMembership'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'

const serviceTitles: Record<string, string> = {
  'insurance-support': 'Insurance Support',
  'real-estate-ventures': 'Real Estate Ventures',
  'education-assistance': 'Education Assistance',
  'healthcare-support': 'Healthcare Support',
  'small-business-financial-support': 'Small Business Financial Support',
  'job-assistance': 'Job Assistance',
}

const requestSchema = z.object({
  subject: z.string().trim().min(4, 'Subject is required'),
  details: z.string().trim().min(10, 'Please describe your request in at least 10 characters'),
})

type RequestFormValues = z.infer<typeof requestSchema>

export function ServiceDetailPage() {
  const { serviceSlug = '' } = useParams()
  const serviceTitle =
    serviceTitles[serviceSlug] || serviceSlug.replace(/-/g, ' ')

  const { data: membership } = useMyMembership()
  const {
    data: requests,
    isLoading,
    isError,
    refetch,
  } = useMyServiceRequests(serviceSlug)

  const createRequest = useCreateServiceRequest()
  const confirmCompletion = useConfirmServiceCompletion()
  const submitFeedback = useSubmitServiceFeedback()

  const [submitError, setSubmitError] = useState<string | null>(null)
  const [submitSuccess, setSubmitSuccess] = useState(false)
  const [feedbackComment, setFeedbackComment] = useState<Record<string, string>>({})

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<RequestFormValues>({
    resolver: zodResolver(requestSchema),
  })

  const isActiveMember = membership?.status === 'ACTIVE'

  async function onSubmit(values: RequestFormValues) {
    setSubmitError(null)
    setSubmitSuccess(false)
    try {
      await createRequest.mutateAsync({
        serviceSlug,
        subject: values.subject,
        details: values.details,
      })
      reset()
      setSubmitSuccess(true)
    } catch {
      setSubmitError('Unable to submit service request. Verify active membership and backend connectivity.')
    }
  }

  return (
    <div className="mx-auto max-w-5xl px-4 py-10 sm:px-6 lg:px-8 lg:py-12">
      {/* Breadcrumb */}
      <nav aria-label="Breadcrumb" className="flex items-center gap-1.5 text-xs text-muted-foreground">
        <Link to="/" className="hover:text-primary">
          Home
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <Link to="/services" className="hover:text-primary">
          Services
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <span className="font-medium capitalize text-foreground">{serviceTitle}</span>
      </nav>

      <div className="mt-4 border-b border-border pb-6">
        <h1 className="font-display text-2xl font-bold capitalize tracking-tight text-foreground sm:text-3xl">
          {serviceTitle}
        </h1>
        <p className="mt-2 text-sm text-muted-foreground">
          Submit a service request, track partner assignment, exchange required documents, and confirm completion.
        </p>
      </div>

      {/* Membership Eligibility Notice */}
      {!isActiveMember && (
        <div className="mt-6 flex flex-col justify-between gap-4 rounded-xl border border-border bg-card p-5 sm:flex-row sm:items-center">
          <div className="flex items-start gap-3">
            <Lock className="mt-0.5 h-5 w-5 shrink-0 text-primary" />
            <div>
              <h2 className="text-sm font-semibold text-foreground">
                Active Membership Required for Member Benefits
              </h2>
              <p className="mt-0.5 text-xs text-muted-foreground">
                Eligibility and access are verified by the backend. Sign in with an active Golden Life membership to submit requests.
              </p>
            </div>
          </div>
          <Link to="/membership">
            <Button variant="outline" size="sm">
              View Membership Plans
            </Button>
          </Link>
        </div>
      )}

      {/* Submit Service Request */}
      <section className="mt-8 rounded-xl border border-border bg-card p-6">
        <h2 className="font-display text-lg font-bold text-foreground">
          Submit a New Request
        </h2>

        <form onSubmit={handleSubmit(onSubmit)} className="mt-4 space-y-4">
          <div>
            <label className="block text-xs font-semibold text-foreground">Subject</label>
            <input
              {...register('subject')}
              placeholder={`Brief summary for ${serviceTitle}`}
              className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
            />
            {errors.subject && (
              <p className="mt-1 text-xs text-destructive">{errors.subject.message}</p>
            )}
          </div>

          <div>
            <label className="block text-xs font-semibold text-foreground">
              Request Details
            </label>
            <textarea
              {...register('details')}
              rows={4}
              placeholder="Provide relevant details for our service coordinator..."
              className="mt-1.5 w-full rounded-md border border-input bg-background p-3 text-sm focus:border-primary focus:outline-none"
            />
            {errors.details && (
              <p className="mt-1 text-xs text-destructive">{errors.details.message}</p>
            )}
          </div>

          {submitSuccess && (
            <p className="flex items-center gap-1.5 text-xs font-medium text-primary">
              <CheckCircle2 className="h-4 w-4" />
              <span>Service request submitted successfully.</span>
            </p>
          )}
          {submitError && <p className="text-xs text-destructive">{submitError}</p>}

          <Button
            type="submit"
            className="gap-2"
            disabled={createRequest.isPending}
          >
            <Send className="h-4 w-4" />
            <span>{createRequest.isPending ? 'Submitting...' : 'Submit Request'}</span>
          </Button>
        </form>
      </section>

      {/* Active Requests & Progress */}
      <section className="mt-10">
        <h2 className="font-display text-lg font-bold text-foreground">
          Your {serviceTitle} Requests
        </h2>

        <div className="mt-4">
          {isLoading ? (
            <LoadingGridSkeleton count={2} columnsClass="grid-cols-1" />
          ) : isError ? (
            <UnavailableState
              title="Service Requests Unavailable"
              description="Your submitted requests, partner assignments, and document exchanges will appear here once connected to the Golden Life services backend."
              onRetry={() => refetch()}
            />
          ) : !requests || requests.length === 0 ? (
            <EmptyState
              title="No Requests Yet"
              description="You have not submitted any requests in this service category."
            />
          ) : (
            <div className="space-y-4">
              {requests.map((req) => (
                <div
                  key={req.id}
                  className="rounded-xl border border-border bg-card p-5"
                >
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div>
                      <span className="inline-block rounded bg-accent px-2 py-0.5 text-[11px] font-semibold text-primary">
                        {req.status.replace(/_/g, ' ')}
                      </span>
                      <h3 className="mt-2 font-display text-base font-bold text-foreground">
                        {req.subject}
                      </h3>
                      <p className="mt-1 text-sm text-muted-foreground">{req.details}</p>
                      {req.assignedPartnerName && (
                        <p className="mt-2 text-xs font-medium text-foreground">
                          Assigned Partner: {req.assignedPartnerName}
                        </p>
                      )}
                    </div>
                  </div>

                  {req.documents.length > 0 && (
                    <div className="mt-4 border-t border-border pt-3">
                      <p className="text-xs font-semibold text-foreground">Documents</p>
                      <ul className="mt-2 space-y-1">
                        {req.documents.map((doc) => (
                          <li
                            key={doc.id}
                            className="flex items-center gap-2 text-xs text-muted-foreground"
                          >
                            <FileText className="h-3.5 w-3.5 text-primary" />
                            <span>
                              {doc.fileName} ({doc.uploadedBy})
                            </span>
                          </li>
                        ))}
                      </ul>
                    </div>
                  )}

                  {req.status === 'AWAITING_CUSTOMER_CONFIRMATION' && !req.customerConfirmed && (
                    <div className="mt-4 border-t border-border pt-3">
                      <Button
                        size="sm"
                        onClick={() => confirmCompletion.mutate(req.id)}
                        disabled={confirmCompletion.isPending}
                      >
                        Confirm Service Completion
                      </Button>
                    </div>
                  )}

                  {req.status === 'COMPLETED' && !req.feedbackRating && (
                    <div className="mt-4 flex flex-col gap-2 border-t border-border pt-3 sm:flex-row">
                      <input
                        type="text"
                        value={feedbackComment[req.id] ?? ''}
                        onChange={(e) =>
                          setFeedbackComment((prev) => ({
                            ...prev,
                            [req.id]: e.target.value,
                          }))
                        }
                        placeholder="Share feedback on this service..."
                        className="h-9 flex-1 rounded-md border border-input bg-background px-3 text-xs focus:border-primary focus:outline-none"
                      />
                      <Button
                        size="sm"
                        variant="outline"
                        disabled={submitFeedback.isPending}
                        onClick={() =>
                          submitFeedback.mutate({
                            requestId: req.id,
                            payload: {
                              rating: 5,
                              comment: feedbackComment[req.id] ?? '',
                            },
                          })
                        }
                      >
                        Submit Feedback
                      </Button>
                    </div>
                  )}
                </div>
              ))}
            </div>
          )}
        </div>
      </section>
    </div>
  )
}
