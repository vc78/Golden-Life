import { useEffect, useState } from 'react';
import { BarChart3, Boxes, CreditCard, Landmark, Megaphone, Package, Shield, Truck, Users } from 'lucide-react';
import { adminApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import type { Order, PaymentResponse, Product } from '../types/api';

type AdminSection = 'overview' | 'orders' | 'payments' | 'catalog' | 'operations' | 'finance' | 'users';

export function AdminDashboardPage() {
  const { user, isSuperAdmin } = useAuth();
  const [section, setSection] = useState<AdminSection>('overview');
  const [dashboard, setDashboard] = useState<Record<string, unknown> | null>(null);
  const [orders, setOrders] = useState<Order[]>([]);
  const [payments, setPayments] = useState<PaymentResponse[]>([]);
  const [products, setProducts] = useState<Product[]>([]);
  const [users, setUsers] = useState<Array<Record<string, unknown>>>([]);
  const [roles, setRoles] = useState<Array<Record<string, unknown>>>([]);
  const [warehouses, setWarehouses] = useState<Array<Record<string, unknown>>>([]);
  const [suppliers, setSuppliers] = useState<Array<Record<string, unknown>>>([]);
  const [partners, setPartners] = useState<Array<Record<string, unknown>>>([]);
  const [financeTx, setFinanceTx] = useState<Array<Record<string, unknown>>>([]);
  const [campaigns, setCampaigns] = useState<Array<Record<string, unknown>>>([]);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Super Admin create admin form
  const [adminName, setAdminName] = useState('');
  const [adminEmail, setAdminEmail] = useState('');
  const [adminMobile, setAdminMobile] = useState('');
  const [adminPassword, setAdminPassword] = useState('');
  const [adminRole, setAdminRole] = useState('ORDER_MANAGER');

  const loadSection = (sec: AdminSection) => {
    setError('');
    if (sec === 'overview') {
      adminApi.getAnalyticsDashboard().then(setDashboard).catch(() => {});
      adminApi.getOrders(0, 5).then((r) => setOrders(r.content || [])).catch(() => {});
    } else if (sec === 'orders') {
      adminApi.getOrders().then((r) => setOrders(r.content || [])).catch((e) => setError(e.message));
    } else if (sec === 'payments') {
      adminApi.getPayments().then((r) => setPayments(r.content || [])).catch((e) => setError(e.message));
    } else if (sec === 'catalog') {
      adminApi.getCatalogProducts().then((r) => setProducts(r.content || [])).catch((e) => setError(e.message));
      adminApi.getWarehouses().then((r) => setWarehouses(r.content || [])).catch(() => {});
    } else if (sec === 'operations') {
      adminApi.getSuppliers().then((r) => setSuppliers(r.content || [])).catch(() => {});
      adminApi.getDeliveryPartners().then((r) => setPartners(r.content || [])).catch(() => {});
    } else if (sec === 'finance') {
      adminApi.getFinanceTransactions().then((r) => setFinanceTx(r.content || [])).catch(() => {});
      adminApi.getCampaigns().then((r) => setCampaigns(r.content || [])).catch(() => {});
    } else if (sec === 'users') {
      adminApi.getUsers().then((r) => setUsers(r.content || [])).catch((e) => setError(e.message));
      adminApi.getRoles().then(setRoles).catch(() => {});
    }
  };

  useEffect(() => {
    loadSection(section);
  }, [section]);

  const handleCreateAdmin = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    try {
      await adminApi.createAdmin({
        fullName: adminName,
        email: adminEmail,
        mobileNumber: adminMobile,
        initialPassword: adminPassword,
        roleNames: [adminRole],
      });
      setAdminName(''); setAdminEmail(''); setAdminMobile(''); setAdminPassword('');
      setSuccess('Admin user created successfully.');
      loadSection('users');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to create admin');
    }
  };

  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <div style={{ padding: '8px 14px 16px', borderBottom: '1px solid rgba(255,255,255,0.1)', marginBottom: 8 }}>
          <div style={{ fontSize: '0.75rem', color: 'var(--brand-gold)', fontWeight: 700, textTransform: 'uppercase' }}>
            {isSuperAdmin ? 'Super Admin' : 'Admin Console'}
          </div>
          <div style={{ fontSize: '0.92rem', fontWeight: 600, marginTop: 2 }}>{user?.fullName}</div>
        </div>

        <button type="button" className={`admin-sidebar-link ${section === 'overview' ? 'active' : ''}`} style={{ border: 'none', background: 'transparent', textAlign: 'left', cursor: 'pointer' }} onClick={() => setSection('overview')}>
          <BarChart3 size={17} /> Executive Overview
        </button>
        <button type="button" className={`admin-sidebar-link ${section === 'orders' ? 'active' : ''}`} style={{ border: 'none', background: 'transparent', textAlign: 'left', cursor: 'pointer' }} onClick={() => setSection('orders')}>
          <Package size={17} /> Orders
        </button>
        <button type="button" className={`admin-sidebar-link ${section === 'payments' ? 'active' : ''}`} style={{ border: 'none', background: 'transparent', textAlign: 'left', cursor: 'pointer' }} onClick={() => setSection('payments')}>
          <CreditCard size={17} /> Payments
        </button>
        <button type="button" className={`admin-sidebar-link ${section === 'catalog' ? 'active' : ''}`} style={{ border: 'none', background: 'transparent', textAlign: 'left', cursor: 'pointer' }} onClick={() => setSection('catalog')}>
          <Boxes size={17} /> Catalog & Inventory
        </button>
        <button type="button" className={`admin-sidebar-link ${section === 'operations' ? 'active' : ''}`} style={{ border: 'none', background: 'transparent', textAlign: 'left', cursor: 'pointer' }} onClick={() => setSection('operations')}>
          <Truck size={17} /> Procurement & Delivery
        </button>
        <button type="button" className={`admin-sidebar-link ${section === 'finance' ? 'active' : ''}`} style={{ border: 'none', background: 'transparent', textAlign: 'left', cursor: 'pointer' }} onClick={() => setSection('finance')}>
          <Landmark size={17} /> Finance & Marketing
        </button>
        <button type="button" className={`admin-sidebar-link ${section === 'users' ? 'active' : ''}`} style={{ border: 'none', background: 'transparent', textAlign: 'left', cursor: 'pointer' }} onClick={() => setSection('users')}>
          <Users size={17} /> Users & RBAC
        </button>
      </aside>

      <main className="admin-main">
        {error && <div className="gl-alert gl-alert-error">{error}</div>}
        {success && <div className="gl-alert gl-alert-success">{success}</div>}

        {section === 'overview' && (
          <div>
            <h1 style={{ fontSize: '1.8rem', marginBottom: 20 }}>Executive Dashboard</h1>
            <div className="grid-4" style={{ marginBottom: 24 }}>
              <div className="card card-pad">
                <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Total Revenue</div>
                <div style={{ fontSize: '1.6rem', fontWeight: 700, color: 'var(--brand-emerald)' }}>
                  ₹{Number(dashboard?.totalRevenue || 0).toFixed(2)}
                </div>
              </div>
              <div className="card card-pad">
                <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Total Orders</div>
                <div style={{ fontSize: '1.6rem', fontWeight: 700 }}>{String(dashboard?.totalOrders ?? orders.length)}</div>
              </div>
              <div className="card card-pad">
                <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Active Customers</div>
                <div style={{ fontSize: '1.6rem', fontWeight: 700 }}>{String(dashboard?.activeCustomers ?? '—')}</div>
              </div>
              <div className="card card-pad">
                <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Your Roles</div>
                <div style={{ fontSize: '0.95rem', fontWeight: 700, marginTop: 6 }}>{user?.roles.join(', ')}</div>
              </div>
            </div>
          </div>
        )}

        {section === 'orders' && (
          <div className="card card-pad">
            <h2 style={{ fontSize: '1.35rem', marginBottom: 14 }}>All Orders</h2>
            <div className="gl-table-wrap">
              <table className="gl-table">
                <thead><tr><th>Order #</th><th>Type</th><th>Status</th><th>Grand Total</th><th>Placed</th></tr></thead>
                <tbody>
                  {orders.map((o) => (
                    <tr key={o.orderId}>
                      <td><strong>{o.orderNumber}</strong></td>
                      <td>{o.orderType}</td>
                      <td><span className="badge badge-info">{o.orderStatus}</span></td>
                      <td>₹{Number(o.grandTotal).toFixed(2)}</td>
                      <td>{new Date(o.placedAt).toLocaleString()}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {section === 'payments' && (
          <div className="card card-pad">
            <h2 style={{ fontSize: '1.35rem', marginBottom: 14 }}>Payment Transactions</h2>
            <div className="gl-table-wrap">
              <table className="gl-table">
                <thead><tr><th>Payment #</th><th>Order #</th><th>Provider</th><th>Status</th><th>Amount</th></tr></thead>
                <tbody>
                  {payments.map((p) => (
                    <tr key={p.paymentId}>
                      <td><strong>{p.paymentNumber}</strong></td>
                      <td>{p.orderNumber}</td>
                      <td>{p.paymentProvider}</td>
                      <td><span className="badge badge-gold">{p.paymentStatus}</span></td>
                      <td>₹{Number(p.paymentAmount).toFixed(2)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {section === 'catalog' && (
          <div className="grid-2">
            <div className="card card-pad">
              <h2 style={{ fontSize: '1.25rem', marginBottom: 14 }}>Admin Products ({products.length})</h2>
              {products.map((p) => (
                <div key={p.productId} style={{ padding: '10px 0', borderBottom: '1px solid var(--border-light)', display: 'flex', justifyContent: 'space-between' }}>
                  <span><strong>{p.productName}</strong></span>
                  <span className="badge badge-info">{p.productStatus}</span>
                </div>
              ))}
            </div>
            <div className="card card-pad">
              <h2 style={{ fontSize: '1.25rem', marginBottom: 14 }}>Warehouses ({warehouses.length})</h2>
              {warehouses.map((w, idx) => (
                <div key={idx} style={{ padding: '10px 0', borderBottom: '1px solid var(--border-light)' }}>
                  <strong>{String(w.warehouseName || w.warehouseCode)}</strong>
                </div>
              ))}
            </div>
          </div>
        )}

        {section === 'operations' && (
          <div className="grid-2">
            <div className="card card-pad">
              <h2 style={{ fontSize: '1.25rem', marginBottom: 14 }}>Procurement Suppliers ({suppliers.length})</h2>
              {suppliers.map((s, idx) => (
                <div key={idx} style={{ padding: '10px 0', borderBottom: '1px solid var(--border-light)' }}>
                  <strong>{String(s.legalName)}</strong> ({String(s.supplierCode)})
                </div>
              ))}
            </div>
            <div className="card card-pad">
              <h2 style={{ fontSize: '1.25rem', marginBottom: 14 }}>Delivery Partners ({partners.length})</h2>
              {partners.map((p, idx) => (
                <div key={idx} style={{ padding: '10px 0', borderBottom: '1px solid var(--border-light)' }}>
                  <strong>{String(p.partnerName)}</strong> ({String(p.partnerCode)})
                </div>
              ))}
            </div>
          </div>
        )}

        {section === 'finance' && (
          <div className="grid-2">
            <div className="card card-pad">
              <h2 style={{ fontSize: '1.25rem', marginBottom: 14 }}>Financial Ledger ({financeTx.length})</h2>
              {financeTx.map((t, idx) => (
                <div key={idx} style={{ padding: '10px 0', borderBottom: '1px solid var(--border-light)', display: 'flex', justifyContent: 'space-between' }}>
                  <span><strong>{String(t.transactionReference)}</strong> ({String(t.transactionType)})</span>
                  <strong>₹{Number(t.transactionAmount || 0).toFixed(2)}</strong>
                </div>
              ))}
            </div>
            <div className="card card-pad">
              <h2 style={{ fontSize: '1.25rem', marginBottom: 14 }}><Megaphone size={18} /> Marketing Campaigns ({campaigns.length})</h2>
              {campaigns.map((c, idx) => (
                <div key={idx} style={{ padding: '10px 0', borderBottom: '1px solid var(--border-light)' }}>
                  <strong>{String(c.campaignName)}</strong> ({String(c.campaignStatus)})
                </div>
              ))}
            </div>
          </div>
        )}

        {section === 'users' && (
          <div className="grid-2" style={{ alignItems: 'start' }}>
            <div className="card card-pad">
              <h2 style={{ fontSize: '1.25rem', marginBottom: 14 }}>Users ({users.length}) & Roles ({roles.length})</h2>
              {users.map((u, idx) => (
                <div key={idx} style={{ padding: '10px 0', borderBottom: '1px solid var(--border-light)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <div>
                    <strong>{String(u.fullName)}</strong>
                    <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>{String(u.email || u.mobileNumber)}</div>
                  </div>
                  <span className="badge badge-info">{String(u.accountStatus)}</span>
                </div>
              ))}
            </div>

            {isSuperAdmin && (
              <form className="card card-pad" onSubmit={handleCreateAdmin}>
                <h2 style={{ fontSize: '1.25rem', marginBottom: 14, display: 'flex', alignItems: 'center', gap: 8 }}>
                  <Shield size={18} color="var(--brand-gold)" /> Create Operational Admin
                </h2>
                <div className="form-group"><label className="form-label">Full Name</label><input className="form-input" required value={adminName} onChange={(e) => setAdminName(e.target.value)} /></div>
                <div className="form-group"><label className="form-label">Email</label><input type="email" className="form-input" required value={adminEmail} onChange={(e) => setAdminEmail(e.target.value)} /></div>
                <div className="form-group"><label className="form-label">Mobile Number</label><input className="form-input" required minLength={10} maxLength={15} value={adminMobile} onChange={(e) => setAdminMobile(e.target.value)} /></div>
                <div className="form-group"><label className="form-label">Initial Password</label><input type="password" className="form-input" required minLength={8} value={adminPassword} onChange={(e) => setAdminPassword(e.target.value)} /></div>
                <div className="form-group">
                  <label className="form-label">Role</label>
                  <select className="form-select" value={adminRole} onChange={(e) => setAdminRole(e.target.value)}>
                    <option value="ORDER_MANAGER">ORDER_MANAGER</option>
                    <option value="FINANCE_ADMIN">FINANCE_ADMIN</option>
                    <option value="INVENTORY_MANAGER">INVENTORY_MANAGER</option>
                    <option value="CUSTOMER_SUPPORT">CUSTOMER_SUPPORT</option>
                    <option value="SERVICE_COORDINATOR">SERVICE_COORDINATOR</option>
                    <option value="AUDITOR">AUDITOR</option>
                  </select>
                </div>
                <button type="submit" className="btn btn-primary">Create Admin User</button>
              </form>
            )}
          </div>
        )}
      </main>
    </div>
  );
}
