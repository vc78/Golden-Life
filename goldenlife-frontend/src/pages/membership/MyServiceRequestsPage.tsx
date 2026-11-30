import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { CheckCircle2, ClipboardList, FileText, Send, UserCheck } from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  useBenefitCategories,
  useConfirmServiceCompletion,
  useCreateServiceRequest,
  useMyServiceRequests,
  useSubmitServiceFeedback,
} from '@/hooks/useMembership'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'

const serviceRequestSchema = z.object({
  serviceSlug: z.string().trim().min(1, 'Select a benefit category'),
  subject: z.string().trim().min(4, 'Subject is required'),
  details: z.string().trim().min(10, 'Provide at least 10 characters of details'),
})

type ServiceRequestFormValues = z.infer<typeof serviceRequestSchema>

export function MyServiceRequestsPage() {
  const { data: categories = [] } = useBenefitCategories()
  const { data: requests, isLoading, isError, refetch } = useMyServiceRequests()
  const createRequest = useCreateServiceRequest()
  const confirmCompletion = useConfirmServiceCompletion()
  const submitFeedback = useSubmitServiceFeedback()

  const [submitSuccess, setSubmitSuccess] = useState(false)
  const [submitError, setSubmitError] = useState<string | null>(null)
  const [feedbackInputs, setFeedbackInputs] = useState<Record<string, string>>({})

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<ServiceRequestFormValues>({
    resolver: zodResolver(serviceRequestSchema),
  })

  async function onSubmit(values: ServiceRequestFormValues) {
    setSubmitSuccess(false)
    setSubmitError(null)
    try {
      await createRequest.mutateAsync(values)
      reset()
      setSubmitSuccess(true)
    } catch {
      setSubmitError(
        'Unable to submit request. Verify active membership eligibility and backend connectivity.',
      )
    }
  }

  return (
    <div className="space-y-8">
      <div className="border-b border-border pb-5">
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          My Service Requests
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Create requests under eligible benefits, track coordinator and partner assignments, exchange documents, and confirm completion.
        </p>
      </div>

      {/* Create Service Request Form */}
      <section className="rounded-xl border border-border bg-card p-6">
        <h2 className="flex items-center gap-2 font-display text-base font-bold text-foreground">
          <ClipboardList className="h-4 w-4 text-primary" />
          <span>New Service Request</span>
        </h2>

        <form onSubmit={handleSubmit(onSubmit)} className="mt-4 space-y-4">
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="block text-xs font-semibold text-foreground">
                Benefit Category
              </label>
              <select
                {...register('serviceSlug')}
                className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              >
                <option value="">Select benefit category...</option>
                {categories.map((cat) => (
                  <option key={cat.slug} value={cat.slug}>
                    {cat.name}
                  </option>
                ))}
              </select>
              {errors.serviceSlug && (
                <p className="mt-1 text-xs text-destructive">{errors.serviceSlug.message}</p>
              )}
            </div>

            <div>
              <label className="block text-xs font-semibold text-foreground">Subject</label>
              <input
                {...register('subject')}
                placeholder="Brief summary of your request"
                className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
              {errors.subject && (
                <p className="mt-1 text-xs text-destructive">{errors.subject.message}</p>
              )}
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-foreground">Details</label>
            <textarea
              {...register('details')}
              rows={3}
              placeholder="Describe the assistance you need..."
              className="mt-1.5 w-full rounded-md border border-input bg-background p-3 text-sm focus:border-primary focus:outline-none"
            />
            {errors.details && (
              <p className="mt-1 text-xs text-destructive">{errors.details.message}</p>
            )}
          </div>

          {submitSuccess && (
            <p className="flex items-center gap-1.5 text-xs font-medium text-primary">
              <CheckCircle2 className="h-4 w-4" />
              <span>Service request submitted.</span>
            </p>
          )}
          {submitError && <p className="text-xs text-destructive">{submitError}</p>}

          <Button type="submit" size="sm" className="gap-2" disabled={createRequest.isPending}>
            <Send className="h-3.5 w-3.5" />
            <span>{createRequest.isPending ? 'Submitting...' : 'Submit Request'}</span>
          </Button>
        </form>
      </section>

      {/* Requests Tracker */}
      <section className="space-y-4">
        <h2 className="font-display text-lg font-bold text-foreground">
          Request History &amp; Progress
        </h2>

        {isLoading ? (
          <LoadingGridSkeleton count={2} columnsClass="grid-cols-1" />
        ) : isError ? (
          <UnavailableState
            title="Service Requests Unavailable"
            description="Your service requests, coordinator assignments, and partner progress updates will load here once connected to the Spring Boot service-request endpoints."
            onRetry={() => refetch()}
          />
        ) : !requests || requests.length === 0 ? (
          <EmptyState
            title="No Service Requests"
            description="You have not submitted any service requests yet."
          />
        ) : (
          <div className="space-y-4">
            {requests.map((req) => (
              <article
                key={req.id}
                className="rounded-xl border border-border bg-card p-5"
              >
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="rounded-full bg-accent px-2.5 py-0.5 text-[11px] font-semibold text-primary">
                        {req.serviceName}
                      </span>
                      <span className="rounded-full border border-gold-border bg-gold-soft px-2.5 py-0.5 text-[11px] font-semibold text-gold-foreground">
                        {req.status.replace(/_/g, ' ')}
                      </span>
                    </div>
                    <h3 className="mt-2 font-display text-base font-bold text-foreground">
                      {req.subject}
                    </h3>
                    <p className="mt-1 text-sm text-muted-foreground">{req.details}</p>

                    {req.statusExplanation && (
                      <p className="mt-2 rounded-md bg-surface px-3 py-2 text-xs text-foreground">
                        {req.statusExplanation}
                      </p>
                    )}

                    {(req.assignedCoordinatorName || req.assignedPartnerName) && (
                      <div className="mt-3 flex flex-wrap gap-4 text-xs text-foreground">
                        {req.assignedCoordinatorName && (
                          <span className="inline-flex items-center gap-1">
                            <UserCheck className="h-3.5 w-3.5 text-primary" />
                            <span>Coordinator: {req.assignedCoordinatorName}</span>
                          </span>
                        )}
                        {req.assignedPartnerName && (
                          <span className="inline-flex items-center gap-1">
                            <UserCheck className="h-3.5 w-3.5 text-gold" />
                            <span>Partner: {req.assignedPartnerName}</span>
                          </span>
                        )}
                      </div>
                    )}
                  </div>
                </div>

                {req.documents.length > 0 && (
                  <div className="mt-4 border-t border-border pt-3">
                    <p className="text-xs font-semibold text-foreground">Documents</p>
                    <ul className="mt-1.5 space-y-1">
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

                {(req.status === 'AWAITING_CUSTOMER_CONFIRMATION' ||
                  req.status === 'CUSTOMER_CONFIRMATION' ||
                  req.status === 'FULFILLED') &&
                  !req.customerConfirmed && (
                    <div className="mt-4 border-t border-border pt-3">
                      <Button
                        size="sm"
                        disabled={confirmCompletion.isPending}
                        onClick={() => confirmCompletion.mutate(req.id)}
                      >
                        Confirm Completion
                      </Button>
                    </div>
                  )}

                {(req.status === 'COMPLETED' || req.status === 'CLOSED') &&
                  !req.feedbackRating && (
                    <div className="mt-4 flex flex-col gap-2 border-t border-border pt-3 sm:flex-row">
                      <input
                        type="text"
                        value={feedbackInputs[req.id] ?? ''}
                        onChange={(e) =>
                          setFeedbackInputs((prev) => ({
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
                              comment: feedbackInputs[req.id] ?? '',
                            },
                          })
                        }
                      >
                        Submit Feedback
                      </Button>
                    </div>
                  )}
              </article>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}
