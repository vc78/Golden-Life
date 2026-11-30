import type { ProductDetail, ProductSummary, ShoppingDomain } from '@/types/catalogue'
import { getCategoryImagePath, getProductImagePath } from '@/data/productImages'

export interface CatalogueProductType {
  id: string
  slug: string
  name: string
  categorySlug: string
  imageUrl: string
}

export interface CatalogueCategory {
  id: string
  slug: string
  name: string
  description: string
  imageUrl?: string
  productTypes: CatalogueProductType[]
}

const rawCategoryDefinitions: Array<{
  slug: string
  name: string
  description: string
  imageUrl?: string
  basePrice: number
  unit: string
  types: string[]
}> = [
  {
    slug: 'beverages',
    name: 'Beverages',
    description: 'Refreshing teas, aromatic coffees, juices, dairy, and everyday hydration.',
    basePrice: 120,
    unit: '250 g / 1 L',
    types: [
      'Tea',
      'Green Tea',
      'Coffee',
      'Instant Coffee',
      'Milk',
      'Flavoured Milk',
      'Fruit Juice',
      'Mango Juice',
      'Orange Juice',
      'Soft Drinks',
      'Energy Drinks',
      'Packaged Drinking Water',
    ],
  },
  {
    slug: 'fruits',
    name: 'Fruits',
    description: 'Handpicked orchard and seasonal fresh fruits for daily household nutrition.',
    basePrice: 140,
    unit: '1 kg',
    types: [
      'Apple',
      'Mango',
      'Banana',
      'Orange',
      'Grapes',
      'Pomegranate',
      'Papaya',
      'Pineapple',
      'Watermelon',
      'Guava',
      'Strawberry',
      'Kiwi',
    ],
  },
  {
    slug: 'oil',
    name: 'Oil',
    description: 'Refined and cold-pressed cooking oils for everyday Indian kitchens.',
    basePrice: 185,
    unit: '1 L',
    types: [
      'Sunflower Oil',
      'Groundnut Oil',
      'Coconut Oil',
      'Mustard Oil',
      'Rice Bran Oil',
      'Olive Oil',
      'Sesame Oil',
      'Soybean Oil',
      'Palm Oil',
      'Corn Oil',
      'Safflower Oil',
      'Cold Pressed Oil',
    ],
  },
  {
    slug: 'pulses',
    name: 'Pulses',
    description: 'Clean, sorted dals, grams, and whole legumes for wholesome meals.',
    basePrice: 145,
    unit: '1 kg',
    types: [
      'Toor Dal',
      'Moong Dal',
      'Urad Dal',
      'Chana Dal',
      'Masoor Dal',
      'Green Gram',
      'Black Gram',
      'Chickpeas',
      'Kabuli Chana',
      'Rajma',
      'Lobia',
      'Dried Peas',
    ],
  },
  {
    slug: 'rice',
    name: 'Rice',
    description: 'Aromatic basmati, daily south Indian staples, and traditional rice varieties.',
    basePrice: 130,
    unit: '1 kg',
    types: [
      'Basmati Rice',
      'Sona Masoori Rice',
      'Ponni Rice',
      'Brown Rice',
      'White Rice',
      'Red Rice',
      'Idli Rice',
      'Jeera Rice',
      'Kolam Rice',
      'Matta Rice',
      'Parboiled Rice',
      'Broken Rice',
    ],
  },
  {
    slug: 'snacks-biscuits',
    name: 'Snacks & Biscuits',
    description: 'Crisp biscuits, traditional namkeens, chips, and tea-time snacks.',
    basePrice: 45,
    unit: '200 g',
    types: [
      'Cream Biscuits',
      'Marie Biscuits',
      'Digestive Biscuits',
      'Cookies',
      'Chocolate Biscuits',
      'Potato Chips',
      'Banana Chips',
      'Namkeen',
      'Mixture',
      'Murukku',
      'Popcorn',
      'Crackers',
    ],
  },
  {
    slug: 'spices',
    name: 'Spices',
    description: 'Aromatic whole spices, ground powders, and signature masala blends.',
    basePrice: 85,
    unit: '100 g',
    types: [
      'Turmeric Powder',
      'Red Chilli Powder',
      'Coriander Powder',
      'Cumin Seeds',
      'Black Pepper',
      'Cardamom',
      'Cloves',
      'Cinnamon',
      'Mustard Seeds',
      'Fennel Seeds',
      'Garam Masala',
      'Biryani Masala',
    ],
  },
  {
    slug: 'vegetables',
    name: 'Vegetables',
    description: 'Fresh kitchen vegetables sorted daily for household cooking.',
    basePrice: 55,
    unit: '500 g',
    types: [
      'Tomato',
      'Potato',
      'Onion',
      'Carrot',
      'Cabbage',
      'Cauliflower',
      'Brinjal',
      'Green Chilli',
      'Capsicum',
      'Cucumber',
      'Spinach',
      'Broccoli',
    ],
  },
]

function toSlug(value: string): string {
  return value
    .toLowerCase()
    .replace(/&/g, '')
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '')
}

export const sampleCategories: CatalogueCategory[] = rawCategoryDefinitions.map((cat, cIdx) => ({
  id: `cat-${cIdx + 1}`,
  slug: cat.slug,
  name: cat.name,
  description: cat.description,
  imageUrl: getCategoryImagePath(cat.slug),
  productTypes: cat.types.map((typeName, tIdx) => {
    const typeSlug = toSlug(typeName)
    return {
      id: `type-${cIdx + 1}-${tIdx + 1}`,
      slug: typeSlug,
      name: typeName,
      categorySlug: cat.slug,
      imageUrl: getProductImagePath(cat.slug, typeSlug),
    }
  }),
}))

/**
 * Sample Development Products (one per product type across all 8 categories = 96 products).
 * Clearly marked for development; automatically superseded when Spring Boot APIs return live data.
 */
export const sampleProducts: ProductDetail[] = rawCategoryDefinitions.flatMap((cat, cIdx) =>
  cat.types.map((typeName, tIdx) => {
    const typeSlug = toSlug(typeName)
    const id = `gl-${cat.slug}-${typeSlug}`
    const imageUrl = getProductImagePath(cat.slug, typeSlug)
    const sellingPrice = cat.basePrice + tIdx * 10
    const mrp = sellingPrice + 20

    return {
      id,
      slug: `${typeSlug}-goldenlife`,
      name: `GoldenLife ${typeName}`,
      brand: 'GoldenLife',
      domainSlug: cat.slug,
      domainName: cat.name,
      categorySlug: typeSlug,
      categoryName: typeName,
      primaryImageUrl: imageUrl,
      imageUrls: [imageUrl],
      description: `Carefully selected ${typeName} from the GoldenLife ${cat.name} collection. Packaged for everyday household freshness and convenience.`,
      active: true,
      membershipKitEligible: cIdx < 5,
      defaultVariant: {
        id: `${id}-v1`,
        sku: `GL-${cat.slug.slice(0, 3).toUpperCase()}-${String(tIdx + 1).padStart(3, '0')}`,
        label: cat.unit,
        sellingPrice,
        mrp,
        discountPercent: Math.round(((mrp - sellingPrice) / mrp) * 100),
        currency: 'INR',
        inStock: true,
        stockQuantity: 25,
        imageUrls: [imageUrl],
      },
      variants: [
        {
          id: `${id}-v1`,
          sku: `GL-${cat.slug.slice(0, 3).toUpperCase()}-${String(tIdx + 1).padStart(3, '0')}`,
          label: cat.unit,
          sellingPrice,
          mrp,
          discountPercent: Math.round(((mrp - sellingPrice) / mrp) * 100),
          currency: 'INR',
          inStock: true,
          stockQuantity: 25,
          imageUrls: [imageUrl],
        },
        {
          id: `${id}-v2`,
          sku: `GL-${cat.slug.slice(0, 3).toUpperCase()}-${String(tIdx + 1).padStart(3, '0')}-FAM`,
          label: `Family Pack (2 × ${cat.unit})`,
          sellingPrice: Math.round(sellingPrice * 1.9),
          mrp: mrp * 2,
          discountPercent: Math.round(((mrp * 2 - sellingPrice * 1.9) / (mrp * 2)) * 100),
          currency: 'INR',
          inStock: true,
          stockQuantity: 15,
          imageUrls: [imageUrl],
        },
      ],
      attributes: {
        Category: cat.name,
        'Product Type': typeName,
        'Pack Size': cat.unit,
      },
    }
  }),
)

export const sampleDomains: ShoppingDomain[] = sampleCategories.map((cat, idx) => ({
  id: cat.id,
  name: cat.name,
  slug: cat.slug,
  description: cat.description,
  imageUrl: cat.imageUrl,
  active: true,
  displayOrder: idx + 1,
  categories: cat.productTypes.map((pt, pIdx) => ({
    id: pt.id,
    name: pt.name,
    slug: pt.slug,
    imageUrl: pt.imageUrl,
    active: true,
    displayOrder: pIdx + 1,
  })),
}))

export function getSampleCategoryBySlug(slug: string): CatalogueCategory | undefined {
  return sampleCategories.find((c) => c.slug === slug)
}

export function getSampleProductBySlugOrId(idOrSlug: string): ProductDetail | undefined {
  return sampleProducts.find((p) => p.slug === idOrSlug || p.id === idOrSlug)
}

export function filterSampleProducts(params: {
  domain?: string
  category?: string
  q?: string
  sort?: string
  inStockOnly?: boolean
  minPrice?: number
  maxPrice?: number
  page?: number
  pageSize?: number
}): { items: ProductSummary[]; totalItems: number; page: number; totalPages: number; pageSize: number } {
  let list = [...sampleProducts]

  if (params.domain) {
    list = list.filter((p) => p.domainSlug === params.domain)
  }
  if (params.category) {
    list = list.filter(
      (p) => p.categorySlug === params.category || p.domainSlug === params.category,
    )
  }
  if (params.q) {
    const q = params.q.toLowerCase()
    list = list.filter(
      (p) =>
        p.name.toLowerCase().includes(q) ||
        p.categoryName.toLowerCase().includes(q) ||
        p.domainName.toLowerCase().includes(q) ||
        p.defaultVariant.sku.toLowerCase().includes(q),
    )
  }
  if (params.inStockOnly) {
    list = list.filter((p) => p.defaultVariant.inStock)
  }
  if (typeof params.minPrice === 'number') {
    list = list.filter((p) => p.defaultVariant.sellingPrice >= params.minPrice!)
  }
  if (typeof params.maxPrice === 'number') {
    list = list.filter((p) => p.defaultVariant.sellingPrice <= params.maxPrice!)
  }

  if (params.sort === 'price_asc') {
    list.sort((a, b) => a.defaultVariant.sellingPrice - b.defaultVariant.sellingPrice)
  } else if (params.sort === 'price_desc') {
    list.sort((a, b) => b.defaultVariant.sellingPrice - a.defaultVariant.sellingPrice)
  } else if (params.sort === 'name_asc') {
    list.sort((a, b) => a.name.localeCompare(b.name))
  } else if (params.sort === 'name_desc') {
    list.sort((a, b) => b.name.localeCompare(a.name))
  }

  const pageSize = params.pageSize ?? 24
  const page = Math.max(1, params.page ?? 1)
  const totalItems = list.length
  const totalPages = Math.max(1, Math.ceil(totalItems / pageSize))
  const start = (page - 1) * pageSize

  return {
    items: list.slice(start, start + pageSize),
    totalItems,
    page,
    pageSize,
    totalPages,
  }
}
