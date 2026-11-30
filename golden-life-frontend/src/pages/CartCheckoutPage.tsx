import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Lock, Trash2 } from 'lucide-react';
import { customerApi, orderApi, paymentApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import type { CustomerAddress, PaymentMethod } from '../types/api';
import { openRazorpayCheckout } from '../utils/razorpay';

export function CartCheckoutPage() {
  const { user } = useAuth();
  const { items, couponCode, setCouponCode, validation, validating, validateWithServer, updateQuantity, removeItem, clearCart } = useCart();
  const navigate = useNavigate();

  const [addresses, setAddresses] = useState<CustomerAddress[]>([]);
  const [selectedAddressId, setSelectedAddressId] = useState<number | null>(null);
  const [methods, setMethods] = useState<PaymentMethod[]>([]);
  const [selectedMethodId, setSelectedMethodId] = useState<number | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    paymentApi.getMethods().then((m) => {
      setMethods(m);
      const rzp = m.find((x) => x.paymentProvider === 'RAZORPAY' && x.active);
      if (rzp) setSelectedMethodId(rzp.paymentMethodId);
    }).catch(() => {});

    if (user) {
      customerApi.getAddresses().then((list) => {
        setAddresses(list);
        const def = list.find((a) => a.isDefault) || list[0];
        if (def) setSelectedAddressId(def.addressId);
      }).catch(() => {});
      if (items.length > 0) {
        validateWithServer().catch(() => {});
      }
    }
  }, [user]);

  const handleCheckout = async () => {
    if (!user) {
      navigate('/login', { state: { from: '/cart' } });
      return;
    }
    if (!selectedAddressId) {
      setError('Please add or select a shipping address in My Account before checkout.');
      return;
    }
    if (submitting || items.length === 0) return;

    setError('');
    setSuccess('');
    setSubmitting(true);
    try {
      const idempotencyKey = `web-${user.userId}-${Date.now()}`;
      const order = await orderApi.createOrder({
        shippingAddressId: selectedAddressId,
        billingAddressId: selectedAddressId,
        orderType: 'PRODUCT',
        couponCode: validation?.appliedCouponCode || undefined,
        idempotencyKey,
        items: items.map((i) => ({ variantId: i.variantId, quantity: i.quantity })),
      });

      const payment = await paymentApi.initiatePayment({
        orderId: order.orderId,
        paymentMethodId: selectedMethodId || undefined,
        providerCode: 'RAZORPAY',
        idempotencyKey: `pay-${order.orderId}-${Date.now()}`,
      });

      if (!payment.providerOrderId) {
        throw new Error('Gateway did not return a Razorpay order ID.');
      }

      const keyId = payment.checkoutKeyId || import.meta.env.VITE_RAZORPAY_KEY_ID;
      const rzpPayload = await openRazorpayCheckout({
        keyId,
        amountInRupees: payment.paymentAmount,
        currency: payment.currencyCode,
        providerOrderId: payment.providerOrderId,
        orderNumber: order.orderNumber,
        customerName: user.fullName,
        customerEmail: user.email,
        customerMobile: user.mobileNumber,
      });

      await paymentApi.verifyPayment({
        paymentId: payment.paymentId,
        providerOrderId: rzpPayload.razorpay_order_id,
        providerPaymentId: rzpPayload.razorpay_payment_id,
        providerSignature: rzpPayload.razorpay_signature,
      });

      clearCart();
      setSuccess(`Order ${order.orderNumber} confirmed and payment verified!`);
      setTimeout(() => navigate('/account'), 1500);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Checkout failed');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="container" style={{ padding: '40px 24px' }}>
      <h1 style={{ fontSize: '2rem', marginBottom: 24 }}>Shopping Cart & Checkout</h1>

      {error && <div className="gl-alert gl-alert-error">{error}</div>}
      {success && <div className="gl-alert gl-alert-success">{success}</div>}

      {items.length === 0 ? (
        <div className="card card-pad" style={{ textAlign: 'center' }}>
          <p style={{ color: 'var(--text-secondary)', marginBottom: 16 }}>Your cart is empty.</p>
          <Link to="/catalog" className="btn btn-primary">Browse Catalog</Link>
        </div>
      ) : (
        <div className="grid-2" style={{ gap: 28, alignItems: 'start' }}>
          <div className="card card-pad">
            <h2 style={{ fontSize: '1.25rem', marginBottom: 16 }}>Cart Items</h2>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
              {items.map((item) => (
                <div key={item.variantId} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', paddingBottom: 12, borderBottom: '1px solid var(--border-light)' }}>
                  <div>
                    <div style={{ fontWeight: 700 }}>{item.productName}</div>
                    <div style={{ fontSize: '0.82rem', color: 'var(--text-secondary)' }}>
                      {item.variantName} ({item.sku}) • ₹{item.unitPrice.toFixed(2)}
                    </div>
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                    <input
                      type="number"
                      min={1}
                      max={50}
                      className="form-input"
                      style={{ width: 70, padding: '6px 8px' }}
                      value={item.quantity}
                      onChange={(e) => updateQuantity(item.variantId, Number(e.target.value))}
                    />
                    <button type="button" className="btn btn-ghost btn-sm" onClick={() => removeItem(item.variantId)}>
                      <Trash2 size={15} />
                    </button>
                  </div>
                </div>
              ))}
            </div>

            {user && (
              <div style={{ marginTop: 20, display: 'flex', gap: 8 }}>
                <input
                  className="form-input"
                  placeholder="Coupon code (optional)"
                  value={couponCode}
                  onChange={(e) => setCouponCode(e.target.value)}
                />
                <button
                  type="button"
                  className="btn btn-outline"
                  disabled={validating}
                  onClick={() => validateWithServer(couponCode).catch((e) => setError(e.message))}
                >
                  {validating ? 'Checking...' : 'Apply'}
                </button>
              </div>
            )}
          </div>

          <div className="card card-pad">
            <h2 style={{ fontSize: '1.25rem', marginBottom: 16 }}>Order Summary</h2>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 10, fontSize: '0.94rem', marginBottom: 18 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span>Authoritative Subtotal</span>
                <strong>₹{(validation?.subtotal ?? items.reduce((s, i) => s + i.unitPrice * i.quantity, 0)).toFixed(2)}</strong>
              </div>
              {validation && validation.discountAmount > 0 && (
                <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--status-success-text)' }}>
                  <span>Coupon Discount ({validation.appliedCouponCode})</span>
                  <strong>-₹{validation.discountAmount.toFixed(2)}</strong>
                </div>
              )}
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '1.15rem', paddingTop: 10, borderTop: '1px solid var(--border-light)' }}>
                <strong>Estimated Total</strong>
                <strong style={{ color: 'var(--brand-emerald)' }}>
                  ₹{(validation?.totalAmount ?? items.reduce((s, i) => s + i.unitPrice * i.quantity, 0)).toFixed(2)}
                </strong>
              </div>
            </div>

            {user && (
              <>
                <div className="form-group">
                  <label className="form-label">Shipping Address</label>
                  {addresses.length === 0 ? (
                    <div style={{ fontSize: '0.84rem', color: 'var(--text-secondary)' }}>
                      No addresses saved. <Link to="/account" style={{ color: 'var(--brand-emerald)', fontWeight: 700 }}>Add address in My Account</Link>.
                    </div>
                  ) : (
                    <select className="form-select" value={selectedAddressId ?? ''} onChange={(e) => setSelectedAddressId(Number(e.target.value))}>
                      {addresses.map((a) => (
                        <option key={a.addressId} value={a.addressId}>
                          {a.recipientName} — {a.addressLine1}, {a.city} ({a.postalCode})
                        </option>
                      ))}
                    </select>
                  )}
                </div>

                {methods.length > 0 && (
                  <div className="form-group">
                    <label className="form-label">Payment Method</label>
                    <select className="form-select" value={selectedMethodId ?? ''} onChange={(e) => setSelectedMethodId(Number(e.target.value))}>
                      {methods.map((m) => (
                        <option key={m.paymentMethodId} value={m.paymentMethodId}>{m.methodName}</option>
                      ))}
                    </select>
                  </div>
                )}
              </>
            )}

            <button type="button" className="btn btn-primary" style={{ width: '100%' }} disabled={submitting} onClick={handleCheckout}>
              <Lock size={16} /> {submitting ? 'Processing Checkout...' : user ? 'Pay Securely with Razorpay' : 'Sign In to Checkout'}
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
