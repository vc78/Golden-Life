import { Link, NavLink, useNavigate } from 'react-router-dom';
import { LogOut, ShieldCheck, ShoppingBag, User as UserIcon } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';

export function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const { items } = useCart();
  const navigate = useNavigate();

  const totalQty = items.reduce((sum, i) => sum + i.quantity, 0);

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <header className="gl-navbar">
      <div className="container gl-navbar-inner">
        <Link to="/" className="gl-logo">
          <span className="gl-logo-mark">GL</span>
          <span>Golden Life</span>
        </Link>

        <nav className="gl-nav-links">
          <NavLink to="/catalog">Shop</NavLink>
          <NavLink to="/memberships">Membership</NavLink>
          {user && <NavLink to="/account">My Account</NavLink>}
          {isAdmin && (
            <NavLink to="/admin" style={{ display: 'inline-flex', alignItems: 'center', gap: 5 }}>
              <ShieldCheck size={16} /> Admin Console
            </NavLink>
          )}
        </nav>

        <div className="gl-nav-actions">
          <Link to="/cart" className="btn btn-outline btn-sm">
            <ShoppingBag size={16} />
            <span>Cart ({totalQty})</span>
          </Link>

          {user ? (
            <>
              <Link to="/account" className="btn btn-ghost btn-sm">
                <UserIcon size={16} />
                <span>{user.fullName.split(' ')[0]}</span>
              </Link>
              <button type="button" className="btn btn-ghost btn-sm" onClick={handleLogout} title="Logout">
                <LogOut size={16} />
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn btn-ghost btn-sm">Sign In</Link>
              <Link to="/register" className="btn btn-primary btn-sm">Join Free</Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
