import { Link } from 'react-router-dom'
import { ArrowRight } from 'lucide-react'
import { ProductImage } from '@/components/common/ProductImage'

interface ProductTypeCardProps {
  categorySlug: string
  typeSlug: string
  name: string
  imageUrl: string
}

export function ProductTypeCard({
  categorySlug,
  typeSlug,
  name,
  imageUrl,
}: ProductTypeCardProps) {
  return (
    <Link
      to={`/shop/${categorySlug}/${typeSlug}`}
      className="gl-card-luxury group flex flex-col overflow-hidden rounded-2xl"
    >
      <div className="aspect-square w-full overflow-hidden bg-surface">
        <ProductImage
          src={imageUrl}
          alt={name}
          fit="cover"
          className="h-full w-full transition-transform duration-500 group-hover:scale-105"
        />
      </div>

      <div className="flex flex-1 flex-col justify-between p-4">
        <h3 className="font-display text-base font-bold text-foreground transition-colors group-hover:text-primary">
          {name}
        </h3>
        <span className="mt-2 inline-flex items-center gap-1 text-xs font-semibold text-gold-hover">
          <span>View Products</span>
          <ArrowRight className="h-3.5 w-3.5 transition-transform group-hover:translate-x-0.5" />
        </span>
      </div>
    </Link>
  )
}
