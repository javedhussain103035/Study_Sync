import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import Sidebar from '../components/layout/Sidebar';

export default function Profile() {
  const { user, login } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({ name: '', department: '', bio: '', currentPassword: '', newPassword: '' });
  const [myGroups, setMyGroups] = useState([]);

  useEffect(() => {
    Promise.all([
      api.get('/users/me'),
      api.get('/groups/my'),
    ]).then(([u, g]) => {
      setProfile(u.data);
      setMyGroups(g.data);
      setForm(f => ({ ...f, name: u.data.name, department: u.data.department || '', bio: u.data.bio || '' }));
    }).catch(() => toast('Failed to load profile', 'error'))
      .finally(() => setLoading(false));
  }, []);

  const handleSave = async e => {
    e.preventDefault();
    setSaving(true);
    try {
      const res = await api.put('/users/me', form);
      setProfile(res.data);
      // Update stored user name
      const stored = JSON.parse(localStorage.getItem('user') || '{}');
      localStorage.setItem('user', JSON.stringify({ ...stored, name: res.data.name }));
      toast('Profile updated!', 'success');
      setForm(f => ({ ...f, currentPassword: '', newPassword: '' }));
    } catch (err) {
      toast(err.response?.data?.message || 'Failed to update profile', 'error');
    } finally {
      setSaving(false);
    }
  };

  const initials = name => name?.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase() || '?';

  if (loading) return (
    <div className="app-shell"><Sidebar />
      <div className="main-content"><div className="page-loading">
        <div className="spinner" style={{ width: 40, height: 40, borderWidth: 3 }} />
      </div></div>
    </div>
  );

  return (
    <div className="app-shell">
      <Sidebar />
      <div className="main-content">
        <div className="page-header">
          <div><h1>My Profile</h1><div className="subtitle">Manage your account details</div></div>
        </div>
        <div className="page-body">
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 2fr', gap: 28, maxWidth: 900 }}>

            {/* Left — Stats card */}
            <div>
              <div className="card" style={{ textAlign: 'center', padding: '32px 24px' }}>
                <div style={{ width: 80, height: 80, borderRadius: '50%', background: 'var(--accent)', color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: 28, fontWeight: 800, fontFamily: 'var(--font-display)', margin: '0 auto 16px' }}>
                  {initials(profile?.name)}
                </div>
                <div style={{ fontFamily: 'var(--font-display)', fontSize: 20, fontWeight: 700 }}>{profile?.name}</div>
                <div style={{ fontSize: 13, color: 'var(--ink-muted)', marginTop: 4 }}>{profile?.department || 'Student'}</div>
                {profile?.bio && <div style={{ fontSize: 13, color: 'var(--ink-light)', marginTop: 12, fontStyle: 'italic', fontWeight: 300 }}>"{profile.bio}"</div>}
              </div>

              <div className="stats-grid" style={{ gridTemplateColumns: '1fr 1fr', marginTop: 16 }}>
                <div className="stat-card">
                  <div className="stat-value" style={{ fontSize: 28 }}>{myGroups.length}</div>
                  <div className="stat-label">Groups joined</div>
                </div>
                <div className="stat-card">
                  <div className="stat-value" style={{ fontSize: 28 }}>
                    {myGroups.filter(g => g.creator?.email === user?.email).length}
                  </div>
                  <div className="stat-label">Groups created</div>
                </div>
              </div>

              {myGroups.length > 0 && (
                <div className="card" style={{ marginTop: 16 }}>
                  <div style={{ fontWeight: 600, fontSize: 14, marginBottom: 12 }}>My groups</div>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                    {myGroups.slice(0, 4).map(g => (
                      <div key={g.id} onClick={() => navigate(`/groups/${g.id}`)}
                        style={{ padding: '8px 10px', background: 'var(--paper)', borderRadius: 8, cursor: 'pointer', fontSize: 13, fontWeight: 500 }}>
                        {g.name}
                        <div style={{ fontSize: 11, color: 'var(--ink-muted)', fontWeight: 300 }}>{g.subject}</div>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>

            {/* Right — Edit form */}
            <div className="card">
              <div style={{ fontFamily: 'var(--font-display)', fontWeight: 700, fontSize: 18, marginBottom: 24 }}>Edit profile</div>
              <form onSubmit={handleSave}>
                <div className="form-row">
                  <div className="form-group">
                    <label className="form-label">Full name</label>
                    <input className="form-input" value={form.name}
                      onChange={e => setForm(f => ({ ...f, name: e.target.value }))}
                      placeholder="Your full name" required />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Department</label>
                    <input className="form-input" value={form.department}
                      onChange={e => setForm(f => ({ ...f, department: e.target.value }))}
                      placeholder="e.g. Computer Science" />
                  </div>
                </div>
                <div className="form-group">
                  <label className="form-label">Bio</label>
                  <textarea className="form-input" value={form.bio}
                    onChange={e => setForm(f => ({ ...f, bio: e.target.value }))}
                    placeholder="Tell others about yourself…" rows={3} />
                </div>

                <div style={{ borderTop: '1px solid var(--border)', paddingTop: 20, marginTop: 4, marginBottom: 16 }}>
                  <div style={{ fontSize: 14, fontWeight: 600, marginBottom: 16, color: 'var(--ink-light)' }}>Change password</div>
                  <div className="form-row">
                    <div className="form-group">
                      <label className="form-label">Current password</label>
                      <input className="form-input" type="password" value={form.currentPassword}
                        onChange={e => setForm(f => ({ ...f, currentPassword: e.target.value }))}
                        placeholder="••••••••" />
                    </div>
                    <div className="form-group">
                      <label className="form-label">New password</label>
                      <input className="form-input" type="password" value={form.newPassword}
                        onChange={e => setForm(f => ({ ...f, newPassword: e.target.value }))}
                        placeholder="Min. 6 characters" />
                    </div>
                  </div>
                  <p className="form-hint">Leave both blank to keep your current password.</p>
                </div>

                <div style={{ display: 'flex', gap: 10 }}>
                  <button className="btn btn-primary" type="submit" disabled={saving}>
                    {saving ? <span className="spinner" /> : 'Save changes'}
                  </button>
                  <button className="btn btn-ghost" type="button" onClick={() => navigate('/groups')}>Cancel</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
