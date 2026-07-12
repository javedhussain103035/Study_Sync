import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { groupAPI } from '../services/api';
import Sidebar from '../components/layout/Sidebar';
import { useToast } from '../context/ToastContext';
import { useAuth } from '../context/AuthContext';

function GroupCard({ group, onJoin }) {
  const navigate = useNavigate();
  const stars = group.averageRating
    ? '★'.repeat(Math.round(group.averageRating)) + '☆'.repeat(5 - Math.round(group.averageRating))
    : null;

  return (
    <div className="group-card" onClick={() => navigate(`/groups/${group.id}`)}>
      <div className="group-card-header">
        <span className="group-subject-pill">{group.subject}</span>
        <span className={`status-badge status-${group.status}`}>{group.status}</span>
      </div>
      <div className="group-card-title">{group.name}</div>
      <div className="group-card-desc">
        {group.description ? group.description.slice(0, 100) + (group.description.length > 100 ? '…' : '') : 'No description provided.'}
      </div>
      <div className="group-card-meta">
        <span className="meta-item"><span className="icon">{group.isOnline ? '🌐' : '📍'}</span>{group.isOnline ? 'Online' : group.location || 'Campus'}</span>
        <span className="meta-item"><span className="icon">👥</span>{group.currentMembers}/{group.maxMembers} members</span>
        {stars && <span className="meta-item stars">{stars} <span style={{ color: 'var(--ink-muted)', fontFamily: 'var(--font-body)' }}>({group.averageRating?.toFixed(1)})</span></span>}
      </div>
      <div className="group-card-footer">
        <span style={{ fontSize: 12, color: 'var(--ink-muted)' }}>by {group.creator?.name}</span>
        <button className="btn btn-primary btn-sm"
          onClick={e => { e.stopPropagation(); onJoin(group.id); }}
          disabled={group.status !== 'OPEN'}>
          {group.status === 'OPEN' ? 'Join' : group.status === 'FULL' ? 'Full' : 'Closed'}
        </button>
      </div>
    </div>
  );
}

export default function Groups() {
  const [groups, setGroups] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [isOnline, setIsOnline] = useState('');
  const [status, setStatus] = useState('OPEN');
  const toast = useToast();
  const { user } = useAuth();

  const fetchGroups = async () => {
    setLoading(true);
    try {
      const params = {};
      if (search) params.subject = search;
      if (isOnline !== '') params.isOnline = isOnline;
      if (status) params.status = status;
      const res = await groupAPI.search(params);
      setGroups(res.data);
    } catch {
      toast('Failed to load groups', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchGroups(); }, [search, isOnline, status]);

  const handleJoin = async id => {
    if (!user) { toast('Please login to join groups', 'error'); return; }
    try {
      await groupAPI.join(id);
      toast('Joined group successfully!', 'success');
      fetchGroups();
    } catch (err) {
      toast(err.response?.data?.message || 'Could not join group', 'error');
    }
  };

  return (
    <div className="app-shell">
      <Sidebar />
      <div className="main-content">
        <div className="page-header">
          <div>
            <h1>Discover Groups</h1>
            <div className="subtitle">{groups.length} groups found</div>
          </div>
        </div>
        <div className="page-body">
          <div className="filter-bar">
            <div className="search-box">
              <span className="search-icon">⊙</span>
              <input placeholder="Search by subject…" value={search}
                onChange={e => setSearch(e.target.value)} />
            </div>
            <select className="filter-select" value={isOnline} onChange={e => setIsOnline(e.target.value)}>
              <option value="">All modes</option>
              <option value="false">In-person</option>
              <option value="true">Online</option>
            </select>
            <select className="filter-select" value={status} onChange={e => setStatus(e.target.value)}>
              <option value="">All status</option>
              <option value="OPEN">Open</option>
              <option value="FULL">Full</option>
              <option value="CLOSED">Closed</option>
            </select>
          </div>

          {loading ? (
            <div className="page-loading"><div className="spinner" style={{ width: 36, height: 36, borderWidth: 3 }} /></div>
          ) : groups.length === 0 ? (
            <div className="empty-state">
              <div className="empty-icon">◈</div>
              <h3>No groups found</h3>
              <p>Try adjusting your filters or create a new group</p>
            </div>
          ) : (
            <div className="groups-grid">
              {groups.map(g => <GroupCard key={g.id} group={g} onJoin={handleJoin} />)}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
