import { useState } from 'react'
import { Package } from 'lucide-react'

interface ProductImageProps {
  src?: string
  alt: string
  className?: string
  fit?: 'cover' | 'contain'
}

export function ProductImage({
  src,
  alt,
  className = 'h-full w-full',
  fit = 'cover',
}: ProductImageProps) {
  const [loaded, setLoaded] = useState(false)
  const [failed, setFailed] = useState(false)

  if (!src || failed) {
    return (
      <div
        className="flex h-full w-full flex-col items-center justify-center gap-1.5 bg-surface px-3 text-center text-muted-foreground"
        role="img"
        aria-label={alt}
      >
        <Package className="h-8 w-8 stroke-[1.4] text-primary/60" />
        <span className="line-clamp-1 text-[11px] font-medium text-muted-foreground">
          {alt}
        </span>
      </div>
    )
  }

  return (
    <div className="relative h-full w-full overflow-hidden bg-surface">
      {!loaded && (
        <div
          aria-hidden="true"
          className="absolute inset-0 animate-pulse bg-gradient-to-r from-surface via-background to-surface"
        />
      )}
      <img
        src={src}
        alt={alt}
        loading="lazy"
        onLoad={() => setLoaded(true)}
        onError={() => {
          if (import.meta.env.DEV) {
            console.warn(`[GoldenLife] Failed to load product image: ${src}`)
          }
          setFailed(true)
        }}
        className={`${className} ${
          fit === 'contain' ? 'object-contain p-2' : 'object-cover'
        } transition-opacity duration-300 ${loaded ? 'opacity-100' : 'opacity-0'}`}
      />
    </div>
  )
}
