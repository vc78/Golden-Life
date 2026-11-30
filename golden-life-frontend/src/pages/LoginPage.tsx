import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { authApi } from '../api/services';
import { GoogleSignInButton } from '../components/GoogleSignInButton';
import { useAuth } from '../context/AuthContext';

export function LoginPage() {
  const { login, loginWithGoogle, loginWithOtp } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const from = (location.state as { from?: string } | null)?.from || '/';

  const [mode, setMode] = useState<'password' | 'otp'>('password');
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');

  // OTP state
  const [mobile, setMobile] = useState('');
  const [otpSent, setOtpSent] = useState(false);
  const [otpCode, setOtpCode] = useState('');
  const [demoOtp, setDemoOtp] = useState<string | null>(null);

  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handlePasswordSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (submitting) return;
    setError('');
    setSubmitting(true);
    try {
      const user = await login(identifier.trim(), password);
      const isStaff = user.roles.some((r) => r !== 'CUSTOMER');
      navigate(isStaff && from === '/' ? '/admin' : from, { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Login failed');
    } finally {
      setSubmitting(false);
    }
  };

  const handleSendOtp = async (e: React.FormEvent) => {
    e.preventDefault();
    if (submitting) return;
    setError('');
    setDemoOtp(null);
    setSubmitting(true);
    try {
      const res = await authApi.sendOtp(mobile.trim(), 'LOGIN');
      setOtpSent(true);
      if (res.demoOtpCode) {
        setDemoOtp(res.demoOtpCode);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to send OTP');
    } finally {
      setSubmitting(false);
    }
  };

  const handleVerifyOtp = async (e: React.FormEvent) => {
    e.preventDefault();
    if (submitting) return;
    setError('');
    setSubmitting(true);
    try {
      const user = await loginWithOtp(mobile.trim(), otpCode.trim());
      const isStaff = user.roles.some((r) => r !== 'CUSTOMER');
      navigate(isStaff && from === '/' ? '/admin' : from, { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'OTP verification failed');
    } finally {
      setSubmitting(false);
    }
  };

  const handleGoogle = async (idToken: string) => {
    setError('');
    setSubmitting(true);
    try {
      const user = await loginWithGoogle(idToken);
      const isStaff = user.roles.some((r) => r !== 'CUSTOMER');
      navigate(isStaff && from === '/' ? '/admin' : from, { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Google Sign-In failed');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="container" style={{ padding: '56px 24px', maxWidth: 460 }}>
      <div className="card card-pad">
        <h1 style={{ fontSize: '1.8rem', marginBottom: 6 }}>Welcome Back</h1>
        <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginBottom: 18 }}>
          Sign in to your Golden Life account
        </p>

        <div style={{ display: 'flex', gap: 8, marginBottom: 20 }}>
          <button
            type="button"
            className={`btn btn-sm ${mode === 'password' ? 'btn-primary' : 'btn-outline'}`}
            style={{ flex: 1 }}
            onClick={() => { setMode('password'); setError(''); }}
          >
            Password
          </button>
          <button
            type="button"
            className={`btn btn-sm ${mode === 'otp' ? 'btn-primary' : 'btn-outline'}`}
            style={{ flex: 1 }}
            onClick={() => { setMode('otp'); setError(''); }}
          >
            Mobile OTP
          </button>
        </div>

        {error && <div className="gl-alert gl-alert-error">{error}</div>}

        {demoOtp && (
          <div className="gl-alert gl-alert-success" style={{ borderStyle: 'dashed' }}>
            <strong>[PROTOTYPE DEMO MODE]</strong> Your OTP is:{' '}
            <code style={{ fontSize: '1.05rem', fontWeight: 700, letterSpacing: '0.1em' }}>{demoOtp}</code>
          </div>
        )}

        {mode === 'password' ? (
          <form onSubmit={handlePasswordSubmit}>
            <div className="form-group">
              <label className="form-label">Email or Mobile Number</label>
              <input
                className="form-input"
                required
                value={identifier}
                onChange={(e) => setIdentifier(e.target.value)}
                placeholder="name@example.com or 9876543210"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Password</label>
              <input
                type="password"
                className="form-input"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Enter password"
              />
            </div>

            <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={submitting}>
              {submitting ? 'Signing in...' : 'Sign In'}
            </button>
          </form>
        ) : !otpSent ? (
          <form onSubmit={handleSendOtp}>
            <div className="form-group">
              <label className="form-label">10-Digit Mobile Number</label>
              <input
                className="form-input"
                required
                pattern="^[6-9][0-9]{9}$"
                value={mobile}
                onChange={(e) => setMobile(e.target.value)}
                placeholder="9876543210"
              />
            </div>
            <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={submitting}>
              {submitting ? 'Sending OTP...' : 'Send Demo OTP'}
            </button>
          </form>
        ) : (
          <form onSubmit={handleVerifyOtp}>
            <div className="form-group">
              <label className="form-label">Enter 6-Digit OTP for {mobile}</label>
              <input
                className="form-input"
                required
                pattern="^[0-9]{6}$"
                maxLength={6}
                value={otpCode}
                onChange={(e) => setOtpCode(e.target.value)}
                placeholder="123456"
              />
            </div>
            <div style={{ display: 'flex', gap: 8 }}>
              <button type="button" className="btn btn-outline" onClick={() => { setOtpSent(false); setDemoOtp(null); }}>
                Back
              </button>
              <button type="submit" className="btn btn-primary" style={{ flex: 1 }} disabled={submitting}>
                {submitting ? 'Verifying...' : 'Verify & Sign In'}
              </button>
            </div>
          </form>
        )}

        <div style={{ margin: '20px 0', display: 'flex', alignItems: 'center', gap: 12, color: 'var(--text-muted)', fontSize: '0.8rem' }}>
          <div style={{ flex: 1, height: 1, background: 'var(--border-light)' }} />
          <span>OR</span>
          <div style={{ flex: 1, height: 1, background: 'var(--border-light)' }} />
        </div>

        <GoogleSignInButton onCredential={handleGoogle} onError={setError} />

        <p style={{ textAlign: 'center', fontSize: '0.86rem', color: 'var(--text-secondary)', marginTop: 20, marginBottom: 0 }}>
          New to Golden Life? <Link to="/register" style={{ color: 'var(--brand-emerald)', fontWeight: 700 }}>Create an account</Link>
        </p>
      </div>
    </div>
  );
}
