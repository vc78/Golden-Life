import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { Check, Leaf, ShoppingBag } from 'lucide-react';
import { catalogApi } from '../api/services';
import { useCart } from '../context/CartContext';
import type { Product, ProductVariant } from '../types/api';

export function ProductDetailPage() {
  const { productId } = useParams();
  const [product, setProduct] = useState<Product | null>(null);
  const [selectedVariant, setSelectedVariant] = useState<ProductVariant | null>(null);
  const [qty, setQty] = useState(1);
  const [added, setAdded] = useState(false);
  const [error, setError] = useState('');
  const { addItem } = useCart();

  useEffect(() => {
    if (!productId) return;
    catalogApi
      .getProduct(Number(productId))
      .then((p) => {
        setProduct(p);
        setSelectedVariant(p.variants?.find((v) => v.active) || p.variants?.[0] || null);
      })
      .catch((err) => setError(err instanceof Error ? err.message : 'Product not found'));
  }, [productId]);

  if (error) return <div className="container" style={{ padding: 40 }}><div className="gl-alert gl-alert-error">{error}</div></div>;
  if (!product) return <div className="container" style={{ padding: 40, color: 'var(--text-muted)' }}>Loading product...</div>;

  const mainImage = product.images?.find((i) => i.primaryImage) || product.images?.[0];

  const handleAdd = () => {
    if (!selectedVariant) return;
    addItem(
      {
        variantId: selectedVariant.variantId,
        productId: product.productId,
        productName: product.productName,
        variantName: selectedVariant.variantName,
        sku: selectedVariant.sku,
        unitPrice: selectedVariant.sellingPrice,
      },
      qty
    );
    setAdded(true);
    setTimeout(() => setAdded(false), 1800);
  };

  return (
    <div className="container" style={{ padding: '44px 24px' }}>
      <div className="grid-2" style={{ gap: 36, alignItems: 'start' }}>
        <div className="card" style={{ height: 380, background: 'var(--bg-subtle)', display: 'grid', placeItems: 'center', overflow: 'hidden' }}>
          {mainImage ? (
            <img src={mainImage.imageUrl} alt={product.productName} style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
          ) : (
            <Leaf size={64} color="var(--brand-emerald)" opacity={0.35} />
          )}
        </div>

        <div className="card card-pad">
          <span className="badge badge-gold" style={{ marginBottom: 10 }}>
            {product.category?.categoryName || product.productType}
          </span>
          <h1 style={{ fontSize: '2rem', marginBottom: 8 }}>{product.productName}</h1>
          <p style={{ color: 'var(--text-secondary)', marginBottom: 20 }}>
            {product.productDescription || product.productShortDescription}
          </p>

          {product.variants?.length > 0 && (
            <div className="form-group">
              <label className="form-label">Select Variant</label>
              <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
                {product.variants.map((v) => (
                  <button
                    key={v.variantId}
                    type="button"
                    className={`btn btn-sm ${selectedVariant?.variantId === v.variantId ? 'btn-primary' : 'btn-outline'}`}
                    onClick={() => setSelectedVariant(v)}
                  >
                    {v.variantName} — ₹{v.sellingPrice.toFixed(2)}
                  </button>
                ))}
              </div>
            </div>
          )}

          {selectedVariant && (
            <div style={{ margin: '20px 0', padding: 16, background: 'var(--bg-subtle)', borderRadius: 'var(--radius-sm)' }}>
              <div style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--brand-emerald)' }}>
                ₹{selectedVariant.sellingPrice.toFixed(2)}
                {selectedVariant.mrp > selectedVariant.sellingPrice && (
                  <span style={{ fontSize: '0.95rem', color: 'var(--text-muted)', textDecoration: 'line-through', marginLeft: 10 }}>
                    ₹{selectedVariant.mrp.toFixed(2)}
                  </span>
                )}
              </div>
              <div style={{ fontSize: '0.82rem', color: 'var(--text-secondary)', marginTop: 4 }}>
                SKU: {selectedVariant.sku} • GST {product.gstRate}% • {product.returnable ? 'Returnable' : 'Non-returnable'}
              </div>
            </div>
          )}

          <div style={{ display: 'flex', gap: 12, alignItems: 'center' }}>
            <input
              type="number"
              min={1}
              max={50}
              value={qty}
              onChange={(e) => setQty(Math.max(1, Number(e.target.value)))}
              className="form-input"
              style={{ width: 90 }}
            />
            <button type="button" className="btn btn-primary" disabled={!selectedVariant} onClick={handleAdd}>
              {added ? <><Check size={16} /> Added to Cart</> : <><ShoppingBag size={16} /> Add to Cart</>}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
