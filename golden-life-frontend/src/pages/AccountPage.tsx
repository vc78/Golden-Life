import { useEffect, useState } from 'react';
import { Bell, MapPin, Package, Shield, Ticket } from 'lucide-react';
import { complianceApi, customerApi, notificationApi, orderApi, supportApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import type { CustomerAddress, Order, SupportTicket, UserNotification } from '../types/api';

type Tab = 'orders' | 'addresses' | 'notifications' | 'support' | 'privacy';

export function AccountPage() {
  const { user } = useAuth();
  const [tab, setTab] = useState<Tab>('orders');
  const [orders, setOrders] = useState<Order[]>([]);
  const [addresses, setAddresses] = useState<CustomerAddress[]>([]);
  const [notifications, setNotifications] = useState<UserNotification[]>([]);
  const [tickets, setTickets] = useState<SupportTicket[]>([]);
  const [consents, setConsents] = useState<Array<Record<string, unknown>>>([]);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  // Address form
  const [addrLine1, setAddrLine1] = useState('');
  const [city, setCity] = useState('');
  const [stateName, setStateName] = useState('');
  const [postalCode, setPostalCode] = useState('');

  // Support ticket form
  const [subject, setSubject] = useState('');
  const [description, setDescription] = useState('');

  const loadAll = () => {
    orderApi.getMyOrders().then((r) => setOrders(r.content || [])).catch(() => {});
    customerApi.getAddresses().then(setAddresses).catch(() => {});
    notificationApi.getMyNotifications().then((r) => setNotifications(r.content || [])).catch(() => {});
    supportApi.getMyTickets().then((r) => setTickets(r.content || [])).catch(() => {});
    complianceApi.getConsents().then(setConsents).catch(() => {});
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleAddAddress = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;
    setError('');
    try {
      await customerApi.addAddress({
        addressType: 'HOME',
        recipientName: user.fullName,
        recipientMobile: user.mobileNumber,
        addressLine1: addrLine1,
        city,
        state: stateName,
        country: 'India',
        postalCode,
        isDefault: addresses.length === 0,
      });
      setAddrLine1(''); setCity(''); setStateName(''); setPostalCode('');
      setMessage('Address saved.');
      loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to save address');
    }
  };

  const handleCreateTicket = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      await supportApi.createTicket({ subject, description });
      setSubject(''); setDescription('');
      setMessage('Support ticket submitted.');
      loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to create ticket');
    }
  };

  return (
    <div className="container" style={{ padding: '40px 24px' }}>
      <div style={{ marginBottom: 24 }}>
        <h1 style={{ fontSize: '2rem' }}>My Account</h1>
        <p style={{ color: 'var(--text-secondary)', margin: '4px 0 0' }}>
          {user?.fullName} • {user?.email || user?.mobileNumber}
        </p>
      </div>

      {message && <div className="gl-alert gl-alert-success">{message}</div>}
      {error && <div className="gl-alert gl-alert-error">{error}</div>}

      <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginBottom: 24 }}>
        <button type="button" className={`btn btn-sm ${tab === 'orders' ? 'btn-primary' : 'btn-outline'}`} onClick={() => setTab('orders')}>
          <Package size={15} /> Orders ({orders.length})
        </button>
        <button type="button" className={`btn btn-sm ${tab === 'addresses' ? 'btn-primary' : 'btn-outline'}`} onClick={() => setTab('addresses')}>
          <MapPin size={15} /> Addresses ({addresses.length})
        </button>
        <button type="button" className={`btn btn-sm ${tab === 'notifications' ? 'btn-primary' : 'btn-outline'}`} onClick={() => setTab('notifications')}>
          <Bell size={15} /> Notifications ({notifications.length})
        </button>
        <button type="button" className={`btn btn-sm ${tab === 'support' ? 'btn-primary' : 'btn-outline'}`} onClick={() => setTab('support')}>
          <Ticket size={15} /> Support ({tickets.length})
        </button>
        <button type="button" className={`btn btn-sm ${tab === 'privacy' ? 'btn-primary' : 'btn-outline'}`} onClick={() => setTab('privacy')}>
          <Shield size={15} /> Privacy & Consents
        </button>
      </div>

      {tab === 'orders' && (
        <div className="card card-pad">
          <h2 style={{ fontSize: '1.25rem', marginBottom: 14 }}>Order History</h2>
          {orders.length === 0 ? (
            <p style={{ color: 'var(--text-secondary)' }}>No orders placed yet.</p>
          ) : (
            <div className="gl-table-wrap">
              <table className="gl-table">
                <thead>
                  <tr><th>Order #</th><th>Status</th><th>Total</th><th>Placed At</th><th>Action</th></tr>
                </thead>
                <tbody>
                  {orders.map((o) => (
                    <tr key={o.orderId}>
                      <td><strong>{o.orderNumber}</strong></td>
                      <td><span className="badge badge-info">{o.orderStatus}</span></td>
                      <td>₹{Number(o.grandTotal).toFixed(2)}</td>
                      <td>{new Date(o.placedAt).toLocaleDateString()}</td>
                      <td>
                        {o.orderStatus === 'PENDING_CONFIRMATION' && (
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={async () => {
                              await orderApi.cancelOrder(o.orderId, 'Cancelled by customer');
                              loadAll();
                            }}
                          >
                            Cancel
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {tab === 'addresses' && (
        <div className="grid-2">
          <div className="card card-pad">
            <h2 style={{ fontSize: '1.2rem', marginBottom: 14 }}>Saved Addresses</h2>
            {addresses.map((a) => (
              <div key={a.addressId} style={{ padding: '10px 0', borderBottom: '1px solid var(--border-light)', display: 'flex', justifyContent: 'space-between' }}>
                <div>
                  <strong>{a.recipientName}</strong> {a.isDefault && <span className="badge badge-gold">Default</span>}
                  <div style={{ fontSize: '0.84rem', color: 'var(--text-secondary)' }}>{a.addressLine1}, {a.city}, {a.state} {a.postalCode}</div>
                </div>
                <button type="button" className="btn btn-danger btn-sm" onClick={async () => { await customerApi.deleteAddress(a.addressId); loadAll(); }}>
                  Remove
                </button>
              </div>
            ))}
          </div>
          <form className="card card-pad" onSubmit={handleAddAddress}>
            <h2 style={{ fontSize: '1.2rem', marginBottom: 14 }}>Add New Address</h2>
            <div className="form-group"><label className="form-label">Address Line 1</label><input className="form-input" required value={addrLine1} onChange={(e) => setAddrLine1(e.target.value)} /></div>
            <div className="form-group"><label className="form-label">City</label><input className="form-input" required value={city} onChange={(e) => setCity(e.target.value)} /></div>
            <div className="form-group"><label className="form-label">State</label><input className="form-input" required value={stateName} onChange={(e) => setStateName(e.target.value)} /></div>
            <div className="form-group"><label className="form-label">Postal Code</label><input className="form-input" required value={postalCode} onChange={(e) => setPostalCode(e.target.value)} /></div>
            <button type="submit" className="btn btn-primary">Save Address</button>
          </form>
        </div>
      )}

      {tab === 'notifications' && (
        <div className="card card-pad">
          <h2 style={{ fontSize: '1.2rem', marginBottom: 14 }}>Notifications</h2>
          {notifications.length === 0 ? <p style={{ color: 'var(--text-secondary)' }}>No notifications yet.</p> : notifications.map((n) => (
            <div key={n.notificationRecipientId} style={{ padding: '12px 0', borderBottom: '1px solid var(--border-light)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div>
                <strong>{n.title}</strong> <span className={`badge ${n.readStatus === 'READ' ? 'badge-info' : 'badge-gold'}`}>{n.readStatus}</span>
                <div style={{ fontSize: '0.86rem', color: 'var(--text-secondary)' }}>{n.body}</div>
              </div>
              {n.readStatus === 'UNREAD' && (
                <button type="button" className="btn btn-outline btn-sm" onClick={async () => { await notificationApi.markAsRead(n.notificationRecipientId); loadAll(); }}>
                  Mark Read
                </button>
              )}
            </div>
          ))}
        </div>
      )}

      {tab === 'support' && (
        <div className="grid-2">
          <div className="card card-pad">
            <h2 style={{ fontSize: '1.2rem', marginBottom: 14 }}>My Support Tickets</h2>
            {tickets.map((t) => (
              <div key={t.ticketId} style={{ padding: '10px 0', borderBottom: '1px solid var(--border-light)' }}>
                <strong>{t.ticketNumber} — {t.subject}</strong> <span className="badge badge-info">{t.ticketStatus}</span>
                <p style={{ fontSize: '0.84rem', color: 'var(--text-secondary)', margin: '4px 0 0' }}>{t.description}</p>
              </div>
            ))}
          </div>
          <form className="card card-pad" onSubmit={handleCreateTicket}>
            <h2 style={{ fontSize: '1.2rem', marginBottom: 14 }}>Raise Support Ticket</h2>
            <div className="form-group"><label className="form-label">Subject</label><input className="form-input" required value={subject} onChange={(e) => setSubject(e.target.value)} /></div>
            <div className="form-group"><label className="form-label">Description</label><textarea className="form-textarea" rows={4} required value={description} onChange={(e) => setDescription(e.target.value)} /></div>
            <button type="submit" className="btn btn-primary">Submit Ticket</button>
          </form>
        </div>
      )}

      {tab === 'privacy' && (
        <div className="card card-pad">
          <h2 style={{ fontSize: '1.2rem', marginBottom: 14 }}>Consent & Privacy Controls</h2>
          <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap', marginBottom: 18 }}>
            <button type="button" className="btn btn-outline btn-sm" onClick={async () => { await complianceApi.recordConsent('PRIVACY_POLICY', 'v1.0', true); loadAll(); }}>
              Accept Privacy Policy (v1.0)
            </button>
            <button type="button" className="btn btn-outline btn-sm" onClick={async () => { await complianceApi.recordConsent('MARKETING_EMAIL', 'v1.0', true); loadAll(); }}>
              Opt-in Marketing Email
            </button>
            <button type="button" className="btn btn-outline btn-sm" onClick={async () => { await complianceApi.submitPrivacyRequest('PERSONAL_DATA_ACCESS', 'Requesting data export'); setMessage('DSAR submitted.'); }}>
              Request Personal Data Export
            </button>
          </div>
          <div style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
            Recorded consents: {consents.length}
          </div>
        </div>
      )}
    </div>
  );
}
