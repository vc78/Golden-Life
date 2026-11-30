import { useBenefitCategories } from '@/hooks/useMembership'
import { BenefitCard } from '@/features/membership/components/BenefitCard'
import { LoadingGridSkeleton } from '@/components/common/StateFeedback'
import type { BenefitCategory } from '@/types/membership'

const discoveryFallbackCategories: Pick<
  BenefitCategory,
  'slug' | 'name' | 'shortDescription' | 'iconKey' | 'configured'
>[] = [
  {
    slug: 'insurance-assistance',
    name: 'Insurance Assistance',
    shortDescription:
      'Awaiting authorized business configuration for benefit terms, eligibility, and assistance documents.',
    iconKey: 'shield',
    configured: false,
  },
  {
    slug: 'real-estate-assistance',
    name: 'Real Estate Assistance',
    shortDescription:
      'Awaiting authorized business configuration for benefit terms, eligibility, and partner coordination.',
    iconKey: 'building',
    configured: false,
  },
  {
    slug: 'education-assistance',
    name: 'Education Assistance',
    shortDescription:
      'Awaiting authorized business configuration for benefit terms, eligibility, and educational resources.',
    iconKey: 'graduation',
    configured: false,
  },
  {
    slug: 'healthcare-assistance',
    name: 'Healthcare Assistance',
    shortDescription:
      'Awaiting authorized business configuration for benefit terms, eligibility, and healthcare resources.',
    iconKey: 'heart',
    configured: false,
  },
  {
    slug: 'small-business-support',
    name: 'Small Business Support',
    shortDescription:
      'Awaiting authorized business configuration for benefit terms, eligibility, and business resources.',
    iconKey: 'wallet',
    configured: false,
  },
  {
    slug: 'employment-assistance',
    name: 'Employment Assistance',
    shortDescription:
      'Awaiting authorized business configuration for benefit terms, eligibility, and career resources.',
    iconKey: 'briefcase',
    configured: false,
  },
]

export function BenefitsCataloguePage() {
  const { data: categories, isLoading, isError } = useBenefitCategories()

  const displayList =
    categories && categories.length > 0 ? categories : discoveryFallbackCategories

  return (
    <div className="space-y-6">
      <div className="border-b border-border pb-5">
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          Membership Benefits Catalogue
        </h1>
        <p className="mt-1.5 max-w-2xl text-sm text-muted-foreground">
          Discover Golden Life assistance categories. Active, eligible members can access protected benefit documents and submit service requests.
        </p>
      </div>

      {isError && (
        <div className="rounded-xl border border-gold-border bg-gold-soft/70 p-4 text-xs text-gold-foreground">
          Live benefit configurations could not be loaded from the backend. Standard benefit categories are shown below as awaiting authorized business configuration.
        </div>
      )}

      {isLoading ? (
        <LoadingGridSkeleton count={6} columnsClass="grid-cols-1 sm:grid-cols-2 lg:grid-cols-3" />
      ) : (
        <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
          {displayList.map((benefit) => (
            <BenefitCard key={benefit.slug} benefit={benefit} />
          ))}
        </div>
      )}
    </div>
  )
}
