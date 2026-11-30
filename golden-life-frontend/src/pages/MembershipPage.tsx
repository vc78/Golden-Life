import { useEffect, useState } from 'react';
import { Award, CheckCircle2 } from 'lucide-react';
import { membershipApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import type { MembershipPlan } from '../types/api';

export function MembershipPage() {
  const { user } = useAuth();
  const [plans, setPlans] = useState<MembershipPlan[]>([]);
  const [myMembership, setMyMembership] = useState<Record<string, unknown> | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      membershipApi.getPlans().then((r) => setPlans(r.content || [])).catch(() => {}),
      user ? membershipApi.getMyMembership().then(setMyMembership).catch(() => setMyMembership(null)) : Promise.resolve(),
    ]).finally(() => setLoading(false));
  }, [user]);

  return (
    <div className="container" style={{ padding: '44px 24px' }}>
      <div style={{ marginBottom: 32 }}>
        <span className="badge badge-gold" style={{ marginBottom: 10 }}>Golden Life Club</span>
        <h1 style={{ fontSize: '2.2rem', marginBottom: 8 }}>Membership Plans</h1>
        <p style={{ color: 'var(--text-secondary)', maxWidth: 640 }}>
          Pricing and benefits are fetched live from the Golden Life Membership backend.
        </p>
      </div>

      {myMembership && (
        <div className="card card-pad" style={{ marginBottom: 28, borderColor: 'var(--brand-gold)', background: 'var(--brand-gold-soft)' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <Award size={22} color="var(--brand-emerald)" />
            <strong>Your Membership Status: {String(myMembership.membershipStatus || 'ACTIVE')}</strong>
          </div>
        </div>
      )}

      {loading ? (
        <div className="card card-pad" style={{ color: 'var(--text-muted)' }}>Loading membership plans...</div>
      ) : plans.length === 0 ? (
        <div className="card card-pad" style={{ color: 'var(--text-secondary)' }}>
          No active membership plans are configured yet.
        </div>
      ) : (
        <div className="grid-3">
          {plans.map((plan) => (
            <div key={plan.membershipPlanId} className="card card-pad" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
              <div>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 10 }}>
                  <span className="badge badge-info">{plan.membershipType}</span>
                  <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{plan.validityDays} days</span>
                </div>
                <h2 style={{ fontSize: '1.45rem', marginBottom: 6 }}>{plan.planName}</h2>
                <p style={{ fontSize: '0.88rem', color: 'var(--text-secondary)', marginBottom: 18 }}>
                  {plan.planDescription || 'Curated Golden Life membership benefits'}
                </p>
                <div style={{ fontSize: '1.8rem', fontWeight: 700, color: 'var(--brand-emerald)', marginBottom: 16 }}>
                  ₹{Number(plan.membershipFee).toFixed(2)}
                </div>
                {plan.benefits && plan.benefits.length > 0 && (
                  <ul style={{ listStyle: 'none', padding: 0, margin: '0 0 20px', display: 'flex', flexDirection: 'column', gap: 8 }}>
                    {plan.benefits.map((b) => (
                      <li key={b.benefitId} style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: '0.86rem' }}>
                        <CheckCircle2 size={15} color="var(--brand-emerald)" />
                        <span>{b.benefitName}</span>
                      </li>
                    ))}
                  </ul>
                )}
              </div>
              <span className="badge badge-gold" style={{ alignSelf: 'flex-start' }}>
                Code: {plan.planCode}
              </span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
