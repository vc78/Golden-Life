import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { CheckCircle2, PackagePlus, Search } from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  useAdminDomains,
  useAdminProducts,
  useCreateProduct,
  useToggleProductPublish,
} from '@/hooks/useAdminCatalogue'
import {
  EmptyState,
  LoadingGridSkeleton,
  UnavailableState,
} from '@/components/common/StateFeedback'
import { PaginationControls } from '@/features/products/components/PaginationControls'
import { formatCurrency } from '@/utils/format'

const productSchema = z.object({
  name: z.string().trim().min(2, 'Product name is required'),
  slug: z
    .string()
    .trim()
    .min(2, 'URL slug is required')
    .regex(/^[a-z0-9-]+$/, 'Use lowercase letters, numbers, and hyphens only'),
  brand: z.string().trim().optional(),
  domainSlug: z.string().trim().min(1, 'Select a shopping domain'),
  categorySlug: z.string().trim().min(1, 'Select a category'),
  description: z.string().trim().min(5, 'Description is required'),
  active: z.boolean(),
  membershipKitEligible: z.boolean(),
})

type ProductFormValues = z.infer<typeof productSchema>

export function AdminProductsPage() {
  const [page, setPage] = useState(1)
  const [searchTerm, setSearchTerm] = useState('')
  const [selectedDomainSlug, setSelectedDomainSlug] = useState('')
  const [attributeValues, setAttributeValues] = useState<Record<string, string>>({})
  const [feedback, setFeedback] = useState<string | null>(null)

  const { data: domains = [] } = useAdminDomains()
  const { data, isLoading, isError, refetch } = useAdminProducts(page, searchTerm)
  const createProduct = useCreateProduct()
  const togglePublish = useToggleProductPublish()

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<ProductFormValues>({
    resolver: zodResolver(productSchema),
    defaultValues: { active: true, membershipKitEligible: false },
  })

  const selectedDomain = domains.find((d) => d.slug === selectedDomainSlug)
  const categories = selectedDomain?.categories ?? []
  const attributeDefinitions = selectedDomain?.attributeDefinitions ?? []

  async function onSubmit(values: ProductFormValues) {
    setFeedback(null)
    try {
      await createProduct.mutateAsync({
        ...values,
        brand: values.brand || undefined,
        attributes: attributeValues,
      })
      reset({ active: true, membershipKitEligible: false, domainSlug: values.domainSlug })
      setAttributeValues({})
      setFeedback('Product created and synced with the marketplace.')
    } catch {
      setFeedback('Unable to create product — verify admin API connectivity.')
    }
  }

  return (
    <div className="space-y-8">
      <div>
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground">
          Product Management
        </h1>
        <p className="mt-1 text-sm text-muted-foreground">
          Create products across any shopping domain, configure dynamic domain attributes, and control publishing status.
        </p>
      </div>

      {/* Create Product Form */}
      <section className="rounded-xl border border-border bg-card p-6">
        <h2 className="flex items-center gap-2 font-display text-base font-bold text-foreground">
          <PackagePlus className="h-4 w-4 text-primary" />
          <span>Add New Product</span>
        </h2>

        <form onSubmit={handleSubmit(onSubmit)} className="mt-4 space-y-4">
          <div className="grid gap-4 sm:grid-cols-3">
            <div>
              <label className="block text-xs font-semibold text-foreground">Domain</label>
              <select
                {...register('domainSlug', {
                  onChange: (e) => {
                    setSelectedDomainSlug(e.target.value)
                    setAttributeValues({})
                  },
                })}
                className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              >
                <option value="">Select domain...</option>
                {domains.map((d) => (
                  <option key={d.id} value={d.slug}>
                    {d.name}
                  </option>
                ))}
              </select>
              {errors.domainSlug && (
                <p className="mt-1 text-xs text-destructive">{errors.domainSlug.message}</p>
              )}
            </div>

            <div>
              <label className="block text-xs font-semibold text-foreground">Category</label>
              <select
                {...register('categorySlug')}
                className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              >
                <option value="">Select category...</option>
                {categories.map((c) => (
                  <option key={c.id} value={c.slug}>
                    {c.name}
                  </option>
                ))}
              </select>
              {errors.categorySlug && (
                <p className="mt-1 text-xs text-destructive">{errors.categorySlug.message}</p>
              )}
            </div>

            <div>
              <label className="block text-xs font-semibold text-foreground">
                Brand (Optional)
              </label>
              <input
                {...register('brand')}
                className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="block text-xs font-semibold text-foreground">
                Product Name
              </label>
              <input
                {...register('name')}
                className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
              {errors.name && (
                <p className="mt-1 text-xs text-destructive">{errors.name.message}</p>
              )}
            </div>

            <div>
              <label className="block text-xs font-semibold text-foreground">URL Slug</label>
              <input
                {...register('slug')}
                className="mt-1 h-9 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
              {errors.slug && (
                <p className="mt-1 text-xs text-destructive">{errors.slug.message}</p>
              )}
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-foreground">Description</label>
            <textarea
              {...register('description')}
              rows={3}
              className="mt-1 w-full rounded-md border border-input bg-background p-3 text-sm focus:border-primary focus:outline-none"
            />
            {errors.description && (
              <p className="mt-1 text-xs text-destructive">{errors.description.message}</p>
            )}
          </div>

          {/* Dynamic Domain-Specific Attributes */}
          {attributeDefinitions.length > 0 && (
            <div className="rounded-lg border border-border bg-background p-4">
              <p className="text-xs font-semibold uppercase tracking-wider text-muted-foreground">
                {selectedDomain?.name} Attributes
              </p>
              <div className="mt-3 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
                {attributeDefinitions.map((attr) => (
                  <div key={attr.key}>
                    <label className="block text-xs font-medium text-foreground">
                      {attr.label}
                      {attr.unit ? ` (${attr.unit})` : ''}
                    </label>
                    <input
                      type={attr.type === 'NUMBER' ? 'number' : 'text'}
                      value={attributeValues[attr.key] ?? ''}
                      onChange={(e) =>
                        setAttributeValues((prev) => ({
                          ...prev,
                          [attr.key]: e.target.value,
                        }))
                      }
                      className="mt-1 h-9 w-full rounded-md border border-input bg-card px-3 text-xs focus:border-primary focus:outline-none"
                    />
                  </div>
                ))}
              </div>
            </div>
          )}

          <div className="flex flex-wrap gap-6">
            <label className="flex items-center gap-2 text-xs font-medium text-foreground">
              <input
                type="checkbox"
                {...register('active')}
                className="h-4 w-4 rounded border-input accent-primary"
              />
              <span>Publish immediately</span>
            </label>

            <label className="flex items-center gap-2 text-xs font-medium text-foreground">
              <input
                type="checkbox"
                {...register('membershipKitEligible')}
                className="h-4 w-4 rounded border-input accent-primary"
              />
              <span>Eligible for Membership Kit</span>
            </label>
          </div>

          {feedback && (
            <p className="flex items-center gap-1.5 text-xs font-medium text-primary">
              <CheckCircle2 className="h-3.5 w-3.5" />
              <span>{feedback}</span>
            </p>
          )}

          <Button type="submit" size="sm" disabled={createProduct.isPending}>
            {createProduct.isPending ? 'Saving Product...' : 'Create Product'}
          </Button>
        </form>
      </section>

      {/* Product Catalogue Table */}
      <section className="space-y-4">
        <div className="flex flex-col justify-between gap-3 sm:flex-row sm:items-center">
          <h2 className="font-display text-lg font-bold text-foreground">
            Catalogue Products
          </h2>
          <div className="relative w-full sm:w-72">
            <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
            <input
              type="search"
              value={searchTerm}
              onChange={(e) => {
                setSearchTerm(e.target.value)
                setPage(1)
              }}
              placeholder="Filter products..."
              className="h-9 w-full rounded-md border border-input bg-card pl-9 pr-3 text-xs focus:border-primary focus:outline-none"
            />
          </div>
        </div>

        {isLoading ? (
          <LoadingGridSkeleton count={3} columnsClass="grid-cols-1" />
        ) : isError ? (
          <UnavailableState
            title="Admin Products Unavailable"
            description="Unable to load products from /api/admin/products. Verify Spring Boot backend connectivity and admin credentials."
            onRetry={() => refetch()}
          />
        ) : !data || data.items.length === 0 ? (
          <EmptyState
            title="No Products Found"
            description="Add a product above or adjust your search filter."
          />
        ) : (
          <>
            <div className="overflow-x-auto rounded-xl border border-border bg-card">
              <table className="w-full text-left text-sm">
                <thead className="border-b border-border bg-surface text-xs uppercase text-muted-foreground">
                  <tr>
                    <th className="px-4 py-3">Product</th>
                    <th className="px-4 py-3">Domain / Category</th>
                    <th className="px-4 py-3">Price</th>
                    <th className="px-4 py-3">Status</th>
                    <th className="px-4 py-3 text-right">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-border">
                  {data.items.map((product) => (
                    <tr key={product.id}>
                      <td className="px-4 py-3">
                        <p className="font-semibold text-foreground">{product.name}</p>
                        <p className="text-xs text-muted-foreground">
                          SKU: {product.defaultVariant.sku}
                        </p>
                      </td>
                      <td className="px-4 py-3 text-xs text-muted-foreground">
                        {product.domainName} / {product.categoryName}
                      </td>
                      <td className="px-4 py-3 font-medium text-foreground">
                        {formatCurrency(
                          product.defaultVariant.sellingPrice,
                          product.defaultVariant.currency,
                        )}
                      </td>
                      <td className="px-4 py-3">
                        <span
                          className={`rounded-full px-2.5 py-0.5 text-[11px] font-semibold ${
                            product.active
                              ? 'bg-accent text-primary'
                              : 'bg-surface text-muted-foreground'
                          }`}
                        >
                          {product.active ? 'Published' : 'Draft'}
                        </span>
                      </td>
                      <td className="px-4 py-3 text-right">
                        <Button
                          variant="outline"
                          size="sm"
                          disabled={togglePublish.isPending}
                          onClick={() =>
                            togglePublish.mutate({
                              productId: product.id,
                              active: !product.active,
                            })
                          }
                        >
                          {product.active ? 'Unpublish' : 'Publish'}
                        </Button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <PaginationControls
              page={data.page}
              totalPages={data.totalPages}
              totalItems={data.totalItems}
              onPageChange={setPage}
            />
          </>
        )}
      </section>
    </div>
  )
}
