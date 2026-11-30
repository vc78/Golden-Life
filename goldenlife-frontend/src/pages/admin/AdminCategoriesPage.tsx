import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { CheckCircle2, FolderPlus, Layers, Plus } from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  useAdminDomains,
  useCreateCategory,
  useCreateDomain,
} from '@/hooks/useAdminCatalogue'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'

const domainSchema = z.object({
  name: z.string().trim().min(2, 'Domain name is required'),
  slug: z
    .string()
    .trim()
    .min(2, 'URL slug is required')
    .regex(/^[a-z0-9-]+$/, 'Use lowercase letters, numbers, and hyphens only'),
  description: z.string().trim().min(5, 'Description is required'),
  imageUrl: z.string().trim().optional(),
  displayOrder: z.coerce.number().int().min(0),
  active: z.boolean(),
})

type DomainFormValues = z.infer<typeof domainSchema>

const categorySchema = z.object({
  domainId: z.string().trim().min(1, 'Select a parent domain'),
  name: z.string().trim().min(2, 'Category name is required'),
  slug: z
    .string()
    .trim()
    .min(2, 'URL slug is required')
    .regex(/^[a-z0-9-]+$/, 'Use lowercase letters, numbers, and hyphens only'),
  description: z.string().trim().optional(),
  displayOrder: z.coerce.number().int().min(0),
  active: z.boolean(),
})

type CategoryFormValues = z.infer<typeof categorySchema>

export function AdminCategoriesPage() {
  const { data: domains, isLoading, isError, refetch } = useAdminDomains()
  const createDomain = useCreateDomain()
  const createCategory = useCreateCategory()

  const [domainFeedback, setDomainFeedback] = useState<string | null>(null)
  const [categoryFeedback, setCategoryFeedback] = useState<string | null>(null)

  const domainForm = useForm<DomainFormValues>({
    resolver: zodResolver(domainSchema) as never,
    defaultValues: { displayOrder: 1, active: true },
  })

  const categoryForm = useForm<CategoryFormValues>({
    resolver: zodResolver(categorySchema) as never,
    defaultValues: { displayOrder: 1, active: true },
  })

  async function onCreateDomain(values: DomainFormValues) {
    setDomainFeedback(null)
    try {
      await createDomain.mutateAsync({
        ...values,
        imageUrl: values.imageUrl || undefined,
      })
      domainForm.reset({ displayOrder: 1, active: true })
      setDomainFeedback('Shopping domain created and published to storefront.')
    } catch {
      setDomainFeedback('Unable to create domain — verify admin API connectivity.')
    }
  }

  async function onCreateCategory(values: CategoryFormValues) {
    setCategoryFeedback(null)
    try {
      await createCategory.mutateAsync(values)
      categoryForm.reset({ domainId: values.domainId, displayOrder: 1, active: true })
      setCategoryFeedback('Category created and linked to domain.')
    } catch {
      setCategoryFeedback('Unable to create category — verify admin API connectivity.')
    }
  }

  return (
    <div className="space-y-8">
      <div>
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground">
          Domains &amp; Category Management
        </h1>
        <p className="mt-1 text-sm text-muted-foreground">
          Create and organize shopping domains and categories. Changes automatically update customer navigation and discovery.
        </p>
      </div>

      {/* Creation Forms */}
      <div className="grid gap-6 lg:grid-cols-2">
        {/* New Domain Form */}
        <section className="rounded-xl border border-border bg-card p-6">
          <h2 className="flex items-center gap-2 font-display text-base font-bold text-foreground">
            <Layers className="h-4 w-4 text-primary" />
            <span>Create Shopping Domain</span>
          </h2>

          <form onSubmit={domainForm.handleSubmit(onCreateDomain)} className="mt-4 space-y-3.5">
            <div className="grid gap-3 sm:grid-cols-2">
              <div>
                <label className="block text-xs font-semibold text-foreground">Domain Name</label>
                <input
                  {...domainForm.register('name')}
                  placeholder="e.g. Jewellery"
                  className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
                {domainForm.formState.errors.name && (
                  <p className="mt-1 text-xs text-destructive">
                    {domainForm.formState.errors.name.message}
                  </p>
                )}
              </div>

              <div>
                <label className="block text-xs font-semibold text-foreground">URL Slug</label>
                <input
                  {...domainForm.register('slug')}
                  placeholder="e.g. jewellery"
                  className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
                {domainForm.formState.errors.slug && (
                  <p className="mt-1 text-xs text-destructive">
                    {domainForm.formState.errors.slug.message}
                  </p>
                )}
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-foreground">Description</label>
              <input
                {...domainForm.register('description')}
                placeholder="Brief domain description for storefront"
                className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
              {domainForm.formState.errors.description && (
                <p className="mt-1 text-xs text-destructive">
                  {domainForm.formState.errors.description.message}
                </p>
              )}
            </div>

            <div className="grid gap-3 sm:grid-cols-2">
              <div>
                <label className="block text-xs font-semibold text-foreground">
                  Image URL (Optional)
                </label>
                <input
                  {...domainForm.register('imageUrl')}
                  placeholder="https://..."
                  className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-foreground">
                  Display Order
                </label>
                <input
                  type="number"
                  {...domainForm.register('displayOrder')}
                  className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
              </div>
            </div>

            <label className="flex items-center gap-2 text-xs font-medium text-foreground">
              <input
                type="checkbox"
                {...domainForm.register('active')}
                className="h-4 w-4 rounded border-input accent-primary"
              />
              <span>Active on storefront</span>
            </label>

            {domainFeedback && (
              <p className="flex items-center gap-1.5 text-xs font-medium text-primary">
                <CheckCircle2 className="h-3.5 w-3.5" />
                <span>{domainFeedback}</span>
              </p>
            )}

            <Button type="submit" size="sm" className="gap-1.5" disabled={createDomain.isPending}>
              <Plus className="h-4 w-4" />
              <span>{createDomain.isPending ? 'Creating...' : 'Create Domain'}</span>
            </Button>
          </form>
        </section>

        {/* New Category Form */}
        <section className="rounded-xl border border-border bg-card p-6">
          <h2 className="flex items-center gap-2 font-display text-base font-bold text-foreground">
            <FolderPlus className="h-4 w-4 text-primary" />
            <span>Create Category</span>
          </h2>

          <form onSubmit={categoryForm.handleSubmit(onCreateCategory)} className="mt-4 space-y-3.5">
            <div>
              <label className="block text-xs font-semibold text-foreground">Parent Domain</label>
              <select
                {...categoryForm.register('domainId')}
                className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              >
                <option value="">Select a domain...</option>
                {domains?.map((d) => (
                  <option key={d.id} value={d.id}>
                    {d.name}
                  </option>
                ))}
              </select>
              {categoryForm.formState.errors.domainId && (
                <p className="mt-1 text-xs text-destructive">
                  {categoryForm.formState.errors.domainId.message}
                </p>
              )}
            </div>

            <div className="grid gap-3 sm:grid-cols-2">
              <div>
                <label className="block text-xs font-semibold text-foreground">
                  Category Name
                </label>
                <input
                  {...categoryForm.register('name')}
                  placeholder="e.g. Silk Sarees"
                  className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
                {categoryForm.formState.errors.name && (
                  <p className="mt-1 text-xs text-destructive">
                    {categoryForm.formState.errors.name.message}
                  </p>
                )}
              </div>

              <div>
                <label className="block text-xs font-semibold text-foreground">URL Slug</label>
                <input
                  {...categoryForm.register('slug')}
                  placeholder="e.g. silk-sarees"
                  className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
                {categoryForm.formState.errors.slug && (
                  <p className="mt-1 text-xs text-destructive">
                    {categoryForm.formState.errors.slug.message}
                  </p>
                )}
              </div>
            </div>

            <div className="grid gap-3 sm:grid-cols-2">
              <div>
                <label className="block text-xs font-semibold text-foreground">
                  Description (Optional)
                </label>
                <input
                  {...categoryForm.register('description')}
                  className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-foreground">
                  Display Order
                </label>
                <input
                  type="number"
                  {...categoryForm.register('displayOrder')}
                  className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
              </div>
            </div>

            <label className="flex items-center gap-2 text-xs font-medium text-foreground">
              <input
                type="checkbox"
                {...categoryForm.register('active')}
                className="h-4 w-4 rounded border-input accent-primary"
              />
              <span>Active on storefront</span>
            </label>

            {categoryFeedback && (
              <p className="flex items-center gap-1.5 text-xs font-medium text-primary">
                <CheckCircle2 className="h-3.5 w-3.5" />
                <span>{categoryFeedback}</span>
              </p>
            )}

            <Button type="submit" size="sm" className="gap-1.5" disabled={createCategory.isPending}>
              <Plus className="h-4 w-4" />
              <span>{createCategory.isPending ? 'Creating...' : 'Create Category'}</span>
            </Button>
          </form>
        </section>
      </div>

      {/* Existing Domains List */}
      <section className="space-y-4">
        <h2 className="font-display text-lg font-bold text-foreground">
          Configured Domains
        </h2>

        {isLoading ? (
          <LoadingGridSkeleton count={2} columnsClass="grid-cols-1 md:grid-cols-2" />
        ) : isError ? (
          <UnavailableState
            title="Admin Domains Unavailable"
            description="Unable to load domains from /api/admin/domains. Ensure the Spring Boot backend is running and admin authentication is configured."
            onRetry={() => refetch()}
          />
        ) : !domains || domains.length === 0 ? (
          <EmptyState
            title="No Domains Configured"
            description="Create your first shopping domain above to populate the marketplace."
          />
        ) : (
          <div className="grid gap-4 md:grid-cols-2">
            {domains.map((domain) => (
              <div key={domain.id} className="rounded-xl border border-border bg-card p-5">
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <h3 className="font-display text-base font-bold text-foreground">
                      {domain.name}
                    </h3>
                    <p className="text-xs text-muted-foreground">/shop/{domain.slug}</p>
                  </div>
                  <span
                    className={`rounded-full px-2.5 py-0.5 text-[11px] font-semibold ${
                      domain.active
                        ? 'bg-accent text-primary'
                        : 'bg-surface text-muted-foreground'
                    }`}
                  >
                    {domain.active ? 'Active' : 'Inactive'}
                  </span>
                </div>
                <p className="mt-2 text-sm text-muted-foreground">{domain.description}</p>
                {domain.categories && domain.categories.length > 0 && (
                  <div className="mt-3 flex flex-wrap gap-1.5">
                    {domain.categories.map((cat) => (
                      <span
                        key={cat.id}
                        className="rounded-md border border-border bg-background px-2 py-0.5 text-xs text-foreground"
                      >
                        {cat.name}
                      </span>
                    ))}
                  </div>
                )}
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}
