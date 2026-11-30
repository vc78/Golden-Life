/**
 * Centralized product and category photograph registry.
 * All images are verified local WebP assets stored in `public/images/`.
 */

export const categoryImageMap: Record<string, string> = {
  beverages: '/images/categories/beverages.webp',
  fruits: '/images/categories/fruits.webp',
  oil: '/images/categories/oil.webp',
  pulses: '/images/categories/pulses.webp',
  rice: '/images/categories/rice.webp',
  'snacks-biscuits': '/images/categories/snacks-biscuits.webp',
  spices: '/images/categories/spices.webp',
  vegetables: '/images/categories/vegetables.webp',
}

export function getCategoryImagePath(categorySlug: string): string {
  return categoryImageMap[categorySlug] ?? `/images/categories/${categorySlug}.webp`
}

export function getProductImagePath(categorySlug: string, productTypeSlug: string): string {
  return `/images/products/${categorySlug}/${productTypeSlug}.webp`
}
