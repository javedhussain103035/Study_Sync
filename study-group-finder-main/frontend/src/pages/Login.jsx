import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function Login() {
  const [form, setForm] = useState({ email: '', password: '' });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();
  const toast = useToast();

  const handleChange = e => setForm(p => ({ ...p, [e.target.name]: e.target.value }));

  const handleSubmit = async e => {
    e.preventDefault();
    setLoading(true); setError('');
    try {
      const res = await authAPI.login(form);
      login(res.data);
      toast('Welcome back, ' + res.data.name + '!', 'success');
      navigate('/groups');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid email or password');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-shell">
      <div className="auth-left">
        <div className="auth-brand">Study<span>Sync</span></div>
        <p className="auth-pitch">
          Connect with fellow students, form study groups, schedule sessions, and ace your courses together.
        </p>
        <div className="auth-features">
          {[
            { icon: '◈', text: 'Find groups by subject and availability' },
            { icon: '◷', text: 'Schedule sessions with meet links' },
            { icon: '✦', text: 'Rate groups and climb the leaderboard' },
            { icon: '◉', text: 'Real-time group chat via WebSocket' },
          ].map(f => (
            <div className="auth-feature" key={f.text}>
              <div className="auth-feature-icon">{f.icon}</div>
              <div className="auth-feature-text">{f.text}</div>
            </div>
          ))}
        </div>
      </div>

      <div className="auth-right">
        <div className="auth-box">
          <h2>Welcome back</h2>
          <p className="auth-sub">Sign in to your account to continue</p>

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label className="form-label">Email address</label>
              <input className="form-input" type="email" name="email"
                value={form.email} onChange={handleChange}
                placeholder="you@example.com" required />
            </div>
            <div className="form-group">
              <label className="form-label">Password</label>
              <input className="form-input" type="password" name="password"
                value={form.password} onChange={handleChange}
                placeholder="••••••••" required />
            </div>

            {error && <div className="form-error" style={{ marginBottom: 16 }}>{error}</div>}

            <button className="btn btn-primary" style={{ width: '100%' }}
              disabled={loading}>
              {loading ? <span className="spinner" /> : 'Sign in'}
            </button>
          </form>

          <div style={{ marginTop: 20, padding: 14, background: '#f0f4ff', borderRadius: 8, fontSize: 13, color: '#555' }}>
            <strong>Demo accounts:</strong><br />
            alice@example.com / password123<br />
            bob@example.com / password123
          </div>

          <div className="auth-switch">
            Don't have an account? <Link to="/register">Sign up</Link>
          </div>
        </div>
      </div>
    </div>
  );
}
