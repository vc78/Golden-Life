import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Award, Leaf, ShieldCheck, Truck } from 'lucide-react';
import { catalogApi } from '../api/services';
import type { Product } from '../types/api';

export function HomePage() {
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    catalogApi
      .getProducts(0, 6)
      .then((res) => setProducts(res.content || []))
      .catch(() => setProducts([]))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div>
      <section className="gl-hero">
        <div className="container" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: 40, alignItems: 'center' }}>
          <div>
            <span className="badge badge-gold" style={{ marginBottom: 16 }}>
              Golden Life Wellness & FMCG
            </span>
            <h1 style={{ fontSize: 'clamp(2.2rem, 4vw, 3.4rem)', lineHeight: 1.12, marginBottom: 18 }}>
              Pure Daily Essentials, Verified at Every Step.
            </h1>
            <p style={{ fontSize: '1.05rem', color: 'rgba(250,248,244,0.82)', maxWidth: 540, marginBottom: 28 }}>
              Discover lab-tested organic staples, cold-pressed oils, and curated Golden Life membership kits—backed by transparent inventory, Razorpay-secured checkout, and tracked doorstep delivery.
            </p>
            <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap' }}>
              <Link to="/catalog" className="btn btn-gold">
                Explore Catalog <ArrowRight size={17} />
              </Link>
              <Link to="/memberships" className="btn btn-outline" style={{ background: 'transparent', color: '#faf8f4', borderColor: 'rgba(250,248,244,0.35)' }}>
                View Membership Plans
              </Link>
            </div>
          </div>

          <div className="card card-pad" style={{ background: 'rgba(255,255,255,0.06)', borderColor: 'rgba(201,151,59,0.3)', color: '#faf8f4' }}>
            <div className="grid-2" style={{ gap: 16 }}>
              <div>
                <Leaf size={22} color="#c9973b" />
                <h3 style={{ fontSize: '1.05rem', marginTop: 8 }}>100% Traceable</h3>
                <p style={{ fontSize: '0.84rem', color: 'rgba(250,248,244,0.75)', margin: '4px 0 0' }}>Batch-tracked warehouse inventory</p>
              </div>
              <div>
                <ShieldCheck size={22} color="#c9973b" />
                <h3 style={{ fontSize: '1.05rem', marginTop: 8 }}>Razorpay Secured</h3>
                <p style={{ fontSize: '0.84rem', color: 'rgba(250,248,244,0.75)', margin: '4px 0 0' }}>HMAC-verified payment settlement</p>
              </div>
              <div>
                <Award size={22} color="#c9973b" />
                <h3 style={{ fontSize: '1.05rem', marginTop: 8 }}>Member Kits</h3>
                <p style={{ fontSize: '0.84rem', color: 'rgba(250,248,244,0.75)', margin: '4px 0 0' }}>Exclusive plans & curated benefits</p>
              </div>
              <div>
                <Truck size={22} color="#c9973b" />
                <h3 style={{ fontSize: '1.05rem', marginTop: 8 }}>Live Delivery</h3>
                <p style={{ fontSize: '0.84rem', color: 'rgba(250,248,244,0.75)', margin: '4px 0 0' }}>Partner-assigned proof of delivery</p>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section className="container" style={{ padding: '56px 24px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', marginBottom: 28, flexWrap: 'wrap', gap: 12 }}>
          <div>
            <h2 style={{ fontSize: '1.9rem' }}>Featured Products</h2>
            <p style={{ color: 'var(--text-secondary)', margin: '4px 0 0' }}>Live from the Golden Life catalog API</p>
          </div>
          <Link to="/catalog" className="btn btn-outline btn-sm">
            Browse All Products <ArrowRight size={15} />
          </Link>
        </div>

        {loading ? (
          <div className="card card-pad" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>
            Loading catalog...
          </div>
        ) : products.length === 0 ? (
          <div className="card card-pad" style={{ textAlign: 'center' }}>
            <p style={{ color: 'var(--text-secondary)', margin: 0 }}>
              No active products are currently published in the catalog. Admins can publish products from the Admin Console.
            </p>
          </div>
        ) : (
          <div className="grid-3">
            {products.map((p) => {
              const firstVariant = p.variants?.[0];
              const mainImage = p.images?.find((i) => i.primaryImage) || p.images?.[0];
              return (
                <Link key={p.productId} to={`/products/${p.productId}`} className="card" style={{ overflow: 'hidden', display: 'flex', flexDirection: 'column' }}>
                  <div style={{ height: 190, background: 'var(--bg-subtle)', display: 'grid', placeItems: 'center' }}>
                    {mainImage ? (
                      <img src={mainImage.imageUrl} alt={p.productName} style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                    ) : (
                      <Leaf size={40} color="var(--brand-emerald)" opacity={0.35} />
                    )}
                  </div>
                  <div className="card-pad" style={{ flex: 1, display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
                    <div>
                      <span className="badge badge-gold" style={{ marginBottom: 8 }}>{p.category?.categoryName || p.productType}</span>
                      <h3 style={{ fontSize: '1.15rem', marginBottom: 6 }}>{p.productName}</h3>
                      <p style={{ fontSize: '0.86rem', color: 'var(--text-secondary)', margin: '0 0 14px' }}>
                        {p.productShortDescription || 'Pure Golden Life essential'}
                      </p>
                    </div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <strong style={{ fontSize: '1.1rem', color: 'var(--brand-emerald)' }}>
                        {firstVariant ? `₹${firstVariant.sellingPrice.toFixed(2)}` : 'View Options'}
                      </strong>
                      <span style={{ fontSize: '0.82rem', fontWeight: 600, color: 'var(--brand-gold)' }}>Details →</span>
                    </div>
                  </div>
                </Link>
              );
            })}
          </div>
        )}
      </section>
    </div>
  );
}
