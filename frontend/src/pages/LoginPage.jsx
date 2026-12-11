import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Lock, Mail, Plane } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const DEMO_ROLES = [
  { label: 'Super Admin', email: 'superadmin@aeromaintain.demo' },
  { label: 'Maint Manager', email: 'manager@aeromaintain.demo' },
  { label: 'Aircraft Eng', email: 'engineer@aeromaintain.demo' },
  { label: 'Quality Mgr', email: 'quality@aeromaintain.demo' },
  { label: 'Inventory Mgr', email: 'inventory@aeromaintain.demo' },
  { label: 'Procurement Mgr', email: 'procurement@aeromaintain.demo' },
  { label: 'Technician', email: 'technician@aeromaintain.demo' },
  { label: 'Finance Mgr', email: 'finance@aeromaintain.demo' },
  { label: 'Auditor', email: 'auditor@aeromaintain.demo' }
];

export default function LoginPage() {
  const [email, setEmail] = useState('superadmin@aeromaintain.demo');
  const [password, setPassword] = useState('Aero@1234');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await login(email, password);
      navigate('/amms');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid credentials');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-bg">
      <div className="login-card">
        <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 14 }}>
          <div className="brand-logo"><Plane size={20} /></div>
          <div>
            <h1 style={{ margin: 0, fontSize: 21 }}>AeroMaintain AMMS</h1>
            <div style={{ fontSize: 12, color: '#64748b' }}>Enterprise Aviation Maintenance Management Platform</div>
          </div>
        </div>

        <div className="disclaimer-box">
          Administrative &amp; traceability ERP only. Inspection acceptance, technical procedures, and flight releases remain strictly under authorized aviation personnel.
        </div>

        {error && <div className="toast toast-err">{error}</div>}

        <form onSubmit={submit} style={{ display: 'grid', gap: 12 }}>
          <label style={{ fontSize: 13, fontWeight: 600 }}>
            Corporate Aviation Email
            <div className="search-box" style={{ width: '100%', marginTop: 4 }}>
              <Mail size={15} color="#64748b" />
              <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
            </div>
          </label>
          <label style={{ fontSize: 13, fontWeight: 600 }}>
            Password
            <div className="search-box" style={{ width: '100%', marginTop: 4 }}>
              <Lock size={15} color="#64748b" />
              <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
            </div>
          </label>
          <button type="submit" className="btn btn-primary" style={{ justifyContent: 'center', padding: 11 }} disabled={loading}>
            {loading ? 'Authenticating...' : 'Sign In to AeroMaintain'}
          </button>
        </form>

        <div style={{ marginTop: 16, paddingTop: 12, borderTop: '1px solid #e2e8f0' }}>
          <div style={{ fontSize: 11, fontWeight: 700, color: '#64748b', textTransform: 'uppercase' }}>
            Quick Role Switcher (Demo Password: Aero@1234)
          </div>
          <div className="role-grid">
            {DEMO_ROLES.map((r) => (
              <button key={r.email} type="button" className="role-chip" onClick={() => { setEmail(r.email); setPassword('Aero@1234'); }}>
                {r.label}
              </button>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
