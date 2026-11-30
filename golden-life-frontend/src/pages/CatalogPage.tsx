import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Leaf, Search, ShoppingBag } from 'lucide-react';
import { catalogApi } from '../api/services';
import { useCart } from '../context/CartContext';
import type { Category, Product } from '../types/api';

export function CatalogPage() {
  const [products, setProducts] = useState<Product[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [selectedCat, setSelectedCat] = useState<number | undefined>();
  const [keyword, setKeyword] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { addItem } = useCart();

  const loadProducts = async (search?: string, categoryId?: number) => {
    setLoading(true);
    setError('');
    try {
      const res =
        search || categoryId
          ? await catalogApi.searchProducts(search || '', categoryId)
          : await catalogApi.getProducts(0, 24);
      setProducts(res.content || []);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load catalog');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    catalogApi.getCategories().then((c) => setCategories(c.content || [])).catch(() => {});
    loadProducts();
  }, []);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    loadProducts(keyword, selectedCat);
  };

  return (
    <div className="container" style={{ padding: '40px 24px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 16, marginBottom: 28 }}>
        <div>
          <h1 style={{ fontSize: '2rem' }}>Product Catalog</h1>
          <p style={{ color: 'var(--text-secondary)', margin: '4px 0 0' }}>Authoritative pricing & verified product variants</p>
        </div>

        <form onSubmit={handleSearch} style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
          <select
            className="form-select"
            style={{ width: 180 }}
            value={selectedCat ?? ''}
            onChange={(e) => {
              const val = e.target.value ? Number(e.target.value) : undefined;
              setSelectedCat(val);
              loadProducts(keyword, val);
            }}
          >
            <option value="">All Categories</option>
            {categories.map((c) => (
              <option key={c.categoryId} value={c.categoryId}>{c.categoryName}</option>
            ))}
          </select>
          <input
            className="form-input"
            style={{ width: 240 }}
            placeholder="Search products..."
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
          />
          <button type="submit" className="btn btn-primary">
            <Search size={16} /> Search
          </button>
        </form>
      </div>

      {error && <div className="gl-alert gl-alert-error">{error}</div>}

      {loading ? (
        <div className="card card-pad" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>Loading products...</div>
      ) : products.length === 0 ? (
        <div className="card card-pad" style={{ textAlign: 'center', color: 'var(--text-secondary)' }}>
          No matching products found.
        </div>
      ) : (
        <div className="grid-3">
          {products.map((p) => {
            const v = p.variants?.find((x) => x.active) || p.variants?.[0];
            const img = p.images?.find((i) => i.primaryImage) || p.images?.[0];
            return (
              <div key={p.productId} className="card" style={{ overflow: 'hidden', display: 'flex', flexDirection: 'column' }}>
                <Link to={`/products/${p.productId}`} style={{ height: 190, background: 'var(--bg-subtle)', display: 'grid', placeItems: 'center' }}>
                  {img ? (
                    <img src={img.imageUrl} alt={p.productName} style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                  ) : (
                    <Leaf size={36} color="var(--brand-emerald)" opacity={0.35} />
                  )}
                </Link>
                <div className="card-pad" style={{ flex: 1, display: 'flex', flexDirection: 'column', justifyContent: 'space-between', gap: 14 }}>
                  <div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 6 }}>
                      <span className="badge badge-gold">{p.category?.categoryName || p.productType}</span>
                      {p.ratingSummary && p.ratingSummary.approvedReviewCount > 0 && (
                        <span style={{ fontSize: '0.8rem', fontWeight: 700, color: 'var(--brand-emerald)' }}>
                          ★ {p.ratingSummary.averageRating} ({p.ratingSummary.approvedReviewCount})
                        </span>
                      )}
                    </div>
                    <Link to={`/products/${p.productId}`}>
                      <h3 style={{ fontSize: '1.12rem', marginBottom: 4 }}>{p.productName}</h3>
                    </Link>
                    <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', margin: 0 }}>
                      {p.productShortDescription || p.brand?.brandName || 'Golden Life'}
                    </p>
                  </div>

                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10 }}>
                    <div>
                      {v ? (
                        <div>
                          <strong style={{ fontSize: '1.1rem', color: 'var(--brand-emerald)' }}>₹{v.sellingPrice.toFixed(2)}</strong>
                          {v.mrp > v.sellingPrice && (
                            <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)', textDecoration: 'line-through', marginLeft: 6 }}>
                              ₹{v.mrp.toFixed(2)}
                            </span>
                          )}
                        </div>
                      ) : (
                        <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Unavailable</span>
                      )}
                    </div>
                    {v && (
                      <button
                        type="button"
                        className="btn btn-primary btn-sm"
                        onClick={() =>
                          addItem({
                            variantId: v.variantId,
                            productId: p.productId,
                            productName: p.productName,
                            variantName: v.variantName,
                            sku: v.sku,
                            unitPrice: v.sellingPrice,
                          })
                        }
                      >
                        <ShoppingBag size={14} /> Add
                      </button>
                    )}
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
