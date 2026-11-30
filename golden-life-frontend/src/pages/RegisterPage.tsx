import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../api/services';
import { GoogleSignInButton } from '../components/GoogleSignInButton';
import { useAuth } from '../context/AuthContext';

export function RegisterPage() {
  const { loginWithGoogle } = useAuth();
  const navigate = useNavigate();

  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [mobileNumber, setMobileNumber] = useState('');
  const [password, setPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (submitting) return;
    setError('');
    setSuccess('');
    setSubmitting(true);
    try {
      await authApi.registerCustomer({
        fullName: fullName.trim(),
        email: email.trim(),
        mobileNumber: mobileNumber.trim(),
        password,
      });
      setSuccess('Account created! Please verify your mobile/email or sign in.');
      setTimeout(() => navigate('/login'), 1500);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Registration failed');
    } finally {
      setSubmitting(false);
    }
  };

  const handleGoogle = async (idToken: string) => {
    setError('');
    setSubmitting(true);
    try {
      await loginWithGoogle(idToken);
      navigate('/account');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Google Sign-In failed');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="container" style={{ padding: '48px 24px', maxWidth: 480 }}>
      <div className="card card-pad">
        <h1 style={{ fontSize: '1.8rem', marginBottom: 6 }}>Create Account</h1>
        <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginBottom: 22 }}>
          Join Golden Life for pure essentials and membership benefits
        </p>

        {error && <div className="gl-alert gl-alert-error">{error}</div>}
        {success && <div className="gl-alert gl-alert-success">{success}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Full Name</label>
            <input className="form-input" required value={fullName} onChange={(e) => setFullName(e.target.value)} placeholder="Aarav Sharma" />
          </div>
          <div className="form-group">
            <label className="form-label">Email Address</label>
            <input type="email" className="form-input" required value={email} onChange={(e) => setEmail(e.target.value)} placeholder="aarav@example.com" />
          </div>
          <div className="form-group">
            <label className="form-label">Mobile Number (10 digits)</label>
            <input className="form-input" required minLength={10} maxLength={15} value={mobileNumber} onChange={(e) => setMobileNumber(e.target.value)} placeholder="9876543210" />
          </div>
          <div className="form-group">
            <label className="form-label">Password</label>
            <input type="password" className="form-input" required minLength={8} value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Minimum 8 characters" />
          </div>

          <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={submitting}>
            {submitting ? 'Creating account...' : 'Create Customer Account'}
          </button>
        </form>

        <div style={{ margin: '20px 0', display: 'flex', alignItems: 'center', gap: 12, color: 'var(--text-muted)', fontSize: '0.8rem' }}>
          <div style={{ flex: 1, height: 1, background: 'var(--border-light)' }} />
          <span>OR</span>
          <div style={{ flex: 1, height: 1, background: 'var(--border-light)' }} />
        </div>

        <GoogleSignInButton onCredential={handleGoogle} onError={setError} />

        <p style={{ textAlign: 'center', fontSize: '0.86rem', color: 'var(--text-secondary)', marginTop: 20, marginBottom: 0 }}>
          Already registered? <Link to="/login" style={{ color: 'var(--brand-emerald)', fontWeight: 700 }}>Sign in</Link>
        </p>
      </div>
    </div>
  );
}
