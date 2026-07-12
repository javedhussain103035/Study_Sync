// ── CreateGroup.jsx ──────────────────────────────────────────
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { groupAPI } from '../services/api';
import { useToast } from '../context/ToastContext';
import Sidebar from '../components/layout/Sidebar';

export function CreateGroup() {
  const [form, setForm] = useState({ name: '', subject: '', description: '', location: '', isOnline: false, maxMembers: 10 });
  const [loading, setLoading] = useState(false);
  const toast = useToast();
  const navigate = useNavigate();

  const handleChange = e => {
    const { name, value, type, checked } = e.target;
    setForm(p => ({ ...p, [name]: type === 'checkbox' ? checked : value }));
  };

  const handleSubmit = async e => {
    e.preventDefault(); setLoading(true);
    try {
      const res = await groupAPI.create({ ...form, maxMembers: Number(form.maxMembers) });
      toast('Group created!', 'success');
      navigate(`/groups/${res.data.id}`);
    } catch (err) {
      toast(err.response?.data?.message || 'Failed to create group', 'error');
    } finally { setLoading(false); }
  };

  return (
    <div className="app-shell">
      <Sidebar />
      <div className="main-content">
        <div className="page-header">
          <div><h1>Create Group</h1><div className="subtitle">Start a new study group for others to join</div></div>
        </div>
        <div className="page-body">
          <div style={{ maxWidth: 600 }}>
            <div className="card">
              <form onSubmit={handleSubmit}>
                <div className="form-group">
                  <label className="form-label">Group name *</label>
                  <input className="form-input" name="name" value={form.name} onChange={handleChange} placeholder="e.g. DSA Warriors" required />
                </div>
                <div className="form-group">
                  <label className="form-label">Subject *</label>
                  <input className="form-input" name="subject" value={form.subject} onChange={handleChange} placeholder="e.g. Data Structures & Algorithms" required />
                </div>
                <div className="form-group">
                  <label className="form-label">Description</label>
                  <textarea className="form-input" name="description" value={form.description} onChange={handleChange} placeholder="What will you study? What's the vibe?" rows={4} />
                </div>
                <div className="form-row">
                  <div className="form-group">
                    <label className="form-label">Location</label>
                    <input className="form-input" name="location" value={form.location} onChange={handleChange} placeholder="Library Room 3" disabled={form.isOnline} />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Max members</label>
                    <input className="form-input" type="number" name="maxMembers" value={form.maxMembers} onChange={handleChange} min={2} max={50} />
                  </div>
                </div>
                <div className="form-group">
                  <label className="checkbox-group">
                    <input type="checkbox" name="isOnline" checked={form.isOnline} onChange={handleChange} />
                    <span>This is an online group</span>
                  </label>
                </div>
                <div style={{ display: 'flex', gap: 10, marginTop: 8 }}>
                  <button className="btn btn-primary" type="submit" disabled={loading}>
                    {loading ? <span className="spinner" /> : 'Create Group'}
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

// ── MyGroups.jsx ─────────────────────────────────────────────
import { useEffect } from 'react';

export function MyGroups() {
  const [groups, setGroups] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();
  const toast = useToast();

  useEffect(() => {
    groupAPI.getMyGroups()
      .then(r => setGroups(r.data))
      .catch(() => toast('Failed to load your groups', 'error'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="app-shell">
      <Sidebar />
      <div className="main-content">
        <div className="page-header">
          <div><h1>My Groups</h1><div className="subtitle">{groups.length} group{groups.length !== 1 ? 's' : ''} you've joined</div></div>
          <button className="btn btn-primary btn-sm" onClick={() => navigate('/create-group')}>+ New Group</button>
        </div>
        <div className="page-body">
          {loading ? <div className="page-loading"><div className="spinner" style={{ width: 36, height: 36, borderWidth: 3 }} /></div> :
            groups.length === 0 ? (
              <div className="empty-state">
                <div className="empty-icon">◈</div>
                <h3>No groups yet</h3>
                <p>Join a group from Discover or create your own</p>
                <div style={{ display: 'flex', gap: 10, justifyContent: 'center', marginTop: 20 }}>
                  <button className="btn btn-primary" onClick={() => navigate('/groups')}>Discover groups</button>
                  <button className="btn btn-ghost" onClick={() => navigate('/create-group')}>Create group</button>
                </div>
              </div>
            ) : (
              <div className="groups-grid">
                {groups.map(g => (
                  <div className="group-card" key={g.id} onClick={() => navigate(`/groups/${g.id}`)}>
                    <div className="group-card-header">
                      <span className="group-subject-pill">{g.subject}</span>
                      <span className={`status-badge status-${g.status}`}>{g.status}</span>
                    </div>
                    <div className="group-card-title">{g.name}</div>
                    <div className="group-card-desc">{g.description?.slice(0, 100) || 'No description.'}</div>
                    <div className="group-card-meta">
                      <span className="meta-item">👥 {g.currentMembers}/{g.maxMembers}</span>
                      <span className="meta-item">{g.isOnline ? '🌐 Online' : '📍 ' + (g.location || 'Campus')}</span>
                    </div>
                    <div className="group-card-footer">
                      <span style={{ fontSize: 12, color: 'var(--ink-muted)' }}>
                        {g.creator?.email === JSON.parse(localStorage.getItem('user') || '{}').email ? '👑 Creator' : 'Member'}
                      </span>
                      <button className="btn btn-ghost btn-sm">View →</button>
                    </div>
                  </div>
                ))}
              </div>
            )}
        </div>
      </div>
    </div>
  );
}

// ── Leaderboard.jsx ──────────────────────────────────────────
export function Leaderboard() {
  const [groups, setGroups] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    groupAPI.getLeaderboard().then(r => setGroups(r.data)).finally(() => setLoading(false));
  }, []);

  const medals = ['🥇', '🥈', '🥉'];

  return (
    <div className="app-shell">
      <Sidebar />
      <div className="main-content">
        <div className="page-header">
          <div><h1>Leaderboard</h1><div className="subtitle">Top-rated study groups ranked by average rating</div></div>
        </div>
        <div className="page-body">
          {loading ? <div className="page-loading"><div className="spinner" style={{ width: 36, height: 36, borderWidth: 3 }} /></div> :
            <div style={{ display: 'flex', flexDirection: 'column', gap: 12, maxWidth: 720 }}>
              {groups.map((g, i) => (
                <div key={g.id} className="card card-sm"
                  style={{ display: 'flex', alignItems: 'center', gap: 16, cursor: 'pointer', transition: 'all 0.15s' }}
                  onClick={() => navigate(`/groups/${g.id}`)}>
                  <div style={{ fontSize: i < 3 ? 28 : 18, width: 40, textAlign: 'center', fontFamily: 'var(--font-display)', fontWeight: 800, color: 'var(--ink-muted)' }}>
                    {i < 3 ? medals[i] : `#${i + 1}`}
                  </div>
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div style={{ fontFamily: 'var(--font-display)', fontWeight: 700, fontSize: 16 }}>{g.name}</div>
                    <div style={{ fontSize: 13, color: 'var(--ink-muted)' }}>{g.subject} · {g.currentMembers} members</div>
                  </div>
                  <div style={{ textAlign: 'right', flexShrink: 0 }}>
                    <div style={{ fontSize: 22, fontWeight: 800, fontFamily: 'var(--font-display)', color: g.averageRating ? '#f59e0b' : 'var(--ink-muted)' }}>
                      {g.averageRating?.toFixed(1) || '—'}
                    </div>
                    <div className="stars" style={{ fontSize: 12 }}>
                      {g.averageRating ? '★'.repeat(Math.round(g.averageRating)) + '☆'.repeat(5 - Math.round(g.averageRating)) : '☆☆☆☆☆'}
                    </div>
                  </div>
                  <span className={`status-badge status-${g.status}`}>{g.status}</span>
                </div>
              ))}
              {groups.length === 0 && <div className="empty-state"><div className="empty-icon">★</div><h3>No ratings yet</h3><p>Be the first to rate a study group!</p></div>}
            </div>
          }
        </div>
      </div>
    </div>
  );
}
