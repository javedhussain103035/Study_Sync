import { useState, useEffect, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { groupAPI, sessionAPI, ratingAPI, chatAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import Sidebar from '../components/layout/Sidebar';

function formatDate(dt) {
  const d = new Date(dt);
  return { day: d.getDate(), month: d.toLocaleString('en', { month: 'short' }), time: d.toLocaleTimeString('en', { hour: '2-digit', minute: '2-digit' }) };
}

function initials(name) {
  return name?.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase() || '?';
}

// ── Members Tab ──────────────────────────────────────────────
function MembersTab({ groupId }) {
  const [members, setMembers] = useState([]);
  useEffect(() => { groupAPI.getMembers(groupId).then(r => setMembers(r.data)); }, [groupId]);
  return (
    <div className="members-list">
      {members.map(m => (
        <div className="member-row" key={m.id}>
          <div className="member-avatar">{initials(m.name)}</div>
          <div>
            <div className="member-name">{m.name}</div>
            <div className="member-dept">{m.department || 'Student'}</div>
          </div>
        </div>
      ))}
    </div>
  );
}

// ── Sessions Tab ─────────────────────────────────────────────
function SessionsTab({ groupId, isCreator }) {
  const [sessions, setSessions] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ scheduledAt: '', durationMinutes: 60, topic: '', meetLink: '' });
  const [loading, setLoading] = useState(false);
  const toast = useToast();

  const load = () => sessionAPI.getByGroup(groupId).then(r => setSessions(r.data));
  useEffect(() => { load(); }, [groupId]);

  const handleSubmit = async e => {
    e.preventDefault(); setLoading(true);
    try {
      await sessionAPI.create({ ...form, groupId, durationMinutes: Number(form.durationMinutes) });
      toast('Session scheduled!', 'success');
      setShowForm(false); load();
    } catch (err) {
      toast(err.response?.data?.message || 'Failed to schedule session', 'error');
    } finally { setLoading(false); }
  };

  const cancel = async id => {
    if (!window.confirm('Cancel this session?')) return;
    try { await sessionAPI.cancel(id); toast('Session cancelled', 'success'); load(); }
    catch { toast('Failed to cancel', 'error'); }
  };

  return (
    <div>
      {isCreator && (
        <div style={{ marginBottom: 20 }}>
          {!showForm ? (
            <button className="btn btn-primary btn-sm" onClick={() => setShowForm(true)}>+ Schedule Session</button>
          ) : (
            <div className="card">
              <div style={{ fontFamily: 'var(--font-display)', fontWeight: 700, fontSize: 16, marginBottom: 16 }}>New Session</div>
              <form onSubmit={handleSubmit}>
                <div className="form-row">
                  <div className="form-group">
                    <label className="form-label">Date & Time</label>
                    <input className="form-input" type="datetime-local" value={form.scheduledAt}
                      onChange={e => setForm(p => ({ ...p, scheduledAt: e.target.value }))} required />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Duration (minutes)</label>
                    <input className="form-input" type="number" value={form.durationMinutes}
                      onChange={e => setForm(p => ({ ...p, durationMinutes: e.target.value }))} min="15" max="480" />
                  </div>
                </div>
                <div className="form-group">
                  <label className="form-label">Topic</label>
                  <input className="form-input" value={form.topic}
                    onChange={e => setForm(p => ({ ...p, topic: e.target.value }))} placeholder="What will you study?" />
                </div>
                <div className="form-group">
                  <label className="form-label">Meet Link (optional)</label>
                  <input className="form-input" value={form.meetLink}
                    onChange={e => setForm(p => ({ ...p, meetLink: e.target.value }))} placeholder="https://meet.google.com/..." />
                </div>
                <div style={{ display: 'flex', gap: 10 }}>
                  <button className="btn btn-primary" type="submit" disabled={loading}>{loading ? <span className="spinner" /> : 'Schedule'}</button>
                  <button className="btn btn-ghost" type="button" onClick={() => setShowForm(false)}>Cancel</button>
                </div>
              </form>
            </div>
          )}
        </div>
      )}
      <div className="sessions-list">
        {sessions.length === 0 ? <div className="empty-state" style={{ padding: 40 }}><div className="empty-icon">◷</div><h3>No sessions yet</h3></div> :
          sessions.map(s => {
            const d = formatDate(s.scheduledAt);
            return (
              <div className="session-card" key={s.id}>
                <div className="session-date-block"><div className="day">{d.day}</div><div className="month">{d.month}</div></div>
                <div className="session-info">
                  <div className="session-topic">{s.topic || 'Study session'}</div>
                  <div className="session-meta">
                    <span>⏰ {d.time}</span>
                    <span>⏱ {s.durationMinutes} min</span>
                    {s.meetLink && <a href={s.meetLink} target="_blank" rel="noopener noreferrer" style={{ color: 'var(--accent)' }} onClick={e => e.stopPropagation()}>Join link</a>}
                    <span className={`status-badge status-${s.status}`}>{s.status}</span>
                  </div>
                </div>
                {isCreator && s.status === 'UPCOMING' && (
                  <button className="btn btn-danger btn-sm" onClick={() => cancel(s.id)}>Cancel</button>
                )}
              </div>
            );
          })}
      </div>
    </div>
  );
}

// ── Chat Tab ─────────────────────────────────────────────────
function ChatTab({ groupId, user }) {
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState('');
  const [connected, setConnected] = useState(false);
  const clientRef = useRef(null);
  const bottomRef = useRef(null);
  const toast = useToast();

  useEffect(() => {
    chatAPI.getHistory(groupId).then(r => setMessages(r.data)).catch(() => {});
    const client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      onConnect: () => {
        setConnected(true);
        client.subscribe(`/topic/group/${groupId}`, msg => {
          const m = JSON.parse(msg.body);
          setMessages(p => [...p, m]);
        });
        if (user) {
          client.publish({ destination: '/app/chat.join', body: JSON.stringify({ groupId: Number(groupId), senderEmail: user.email }) });
        }
      },
      onDisconnect: () => setConnected(false),
      reconnectDelay: 3000,
    });
    client.activate();
    clientRef.current = client;
    return () => {
      if (user && client.connected) {
        client.publish({ destination: '/app/chat.leave', body: JSON.stringify({ groupId: Number(groupId), senderEmail: user.email }) });
      }
      client.deactivate();
    };
  }, [groupId]);

  useEffect(() => { bottomRef.current?.scrollIntoView({ behavior: 'smooth' }); }, [messages]);

  const sendMessage = () => {
    if (!input.trim() || !clientRef.current?.connected) return;
    if (!user) { toast('Please login to chat', 'error'); return; }
    clientRef.current.publish({
      destination: '/app/chat.send',
      body: JSON.stringify({ groupId: Number(groupId), content: input.trim(), senderEmail: user.email, type: 'CHAT' }),
    });
    setInput('');
  };

  return (
    <div className="chat-container">
      <div style={{ padding: '10px 16px', borderBottom: '1px solid var(--border)', display: 'flex', alignItems: 'center', gap: 8, fontSize: 13, color: 'var(--ink-muted)' }}>
        <span style={{ width: 8, height: 8, borderRadius: '50%', background: connected ? 'var(--success)' : '#ccc', display: 'inline-block' }} />
        {connected ? 'Connected' : 'Connecting…'}
      </div>
      <div className="chat-messages">
        {messages.length === 0 && <div className="empty-state" style={{ padding: 40 }}><div className="empty-icon">◉</div><h3>No messages yet</h3><p>Be the first to say hello!</p></div>}
        {messages.map((m, i) => {
          if (m.type === 'JOIN' || m.type === 'LEAVE') {
            return <div className="chat-system-msg" key={i}>{m.content}</div>;
          }
          const isOwn = m.senderEmail === user?.email;
          const time = m.sentAt ? new Date(m.sentAt).toLocaleTimeString('en', { hour: '2-digit', minute: '2-digit' }) : '';
          return (
            <div className={`chat-msg ${isOwn ? 'own' : ''}`} key={i}>
              {!isOwn && <div className="chat-avatar-sm">{initials(m.senderName)}</div>}
              <div>
                {!isOwn && <div className="chat-sender">{m.senderName}</div>}
                <div className="chat-bubble">{m.content}</div>
              </div>
              <div className="chat-time">{time}</div>
            </div>
          );
        })}
        <div ref={bottomRef} />
      </div>
      <div className="chat-input-bar">
        <input value={input} onChange={e => setInput(e.target.value)}
          onKeyDown={e => e.key === 'Enter' && sendMessage()}
          placeholder={user ? 'Type a message…' : 'Login to chat'} disabled={!user} />
        <button className="chat-send-btn" onClick={sendMessage} disabled={!input.trim()}>➤</button>
      </div>
    </div>
  );
}

// ── Ratings Tab ──────────────────────────────────────────────
function RatingsTab({ groupId, isMember }) {
  const [ratings, setRatings] = useState([]);
  const [avg, setAvg] = useState(null);
  const [form, setForm] = useState({ score: 5, comment: '' });
  const [showForm, setShowForm] = useState(false);
  const toast = useToast();

  const load = () => {
    ratingAPI.getByGroup(groupId).then(r => setRatings(r.data));
    ratingAPI.getAverage(groupId).then(r => setAvg(r.data));
  };
  useEffect(() => { load(); }, [groupId]);

  const submit = async e => {
    e.preventDefault();
    try {
      await ratingAPI.create({ groupId: Number(groupId), ...form });
      toast('Rating submitted!', 'success'); setShowForm(false); load();
    } catch (err) {
      toast(err.response?.data?.message || 'Failed to submit rating', 'error');
    }
  };

  const stars = n => '★'.repeat(n) + '☆'.repeat(5 - n);

  return (
    <div>
      {avg !== null && (
        <div className="rating-bar">
          <div className="avg-score">{avg?.toFixed(1) || '–'}</div>
          <div className="avg-info">
            <div className="stars" style={{ fontSize: 20 }}>{avg ? stars(Math.round(avg)) : '☆☆☆☆☆'}</div>
            <div style={{ fontSize: 13, color: 'var(--ink-muted)' }}>{ratings.length} review{ratings.length !== 1 ? 's' : ''}</div>
          </div>
        </div>
      )}
      {isMember && !showForm && (
        <button className="btn btn-primary btn-sm" style={{ marginBottom: 20 }} onClick={() => setShowForm(true)}>Leave a rating</button>
      )}
      {showForm && (
        <div className="card" style={{ marginBottom: 20 }}>
          <form onSubmit={submit}>
            <div className="form-group">
              <label className="form-label">Rating</label>
              <div style={{ display: 'flex', gap: 8 }}>
                {[1,2,3,4,5].map(n => (
                  <button type="button" key={n} onClick={() => setForm(p => ({ ...p, score: n }))}
                    style={{ fontSize: 24, background: 'none', border: 'none', cursor: 'pointer', color: n <= form.score ? '#f59e0b' : '#ddd' }}>★</button>
                ))}
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">Comment (optional)</label>
              <textarea className="form-input" value={form.comment}
                onChange={e => setForm(p => ({ ...p, comment: e.target.value }))}
                placeholder="Share your experience…" rows={3} />
            </div>
            <div style={{ display: 'flex', gap: 10 }}>
              <button className="btn btn-primary" type="submit">Submit</button>
              <button className="btn btn-ghost" type="button" onClick={() => setShowForm(false)}>Cancel</button>
            </div>
          </form>
        </div>
      )}
      <div className="ratings-list">
        {ratings.length === 0 ? <div className="empty-state" style={{ padding: 40 }}><div className="empty-icon">★</div><h3>No ratings yet</h3></div> :
          ratings.map(r => (
            <div className="rating-item" key={r.id}>
              <div className="rating-item-header">
                <span className="rating-name">{r.raterName}</span>
                <span className="stars">{stars(r.score)}</span>
              </div>
              {r.comment && <div className="rating-comment">{r.comment}</div>}
            </div>
          ))}
      </div>
    </div>
  );
}

// ── Main Group Detail Page ────────────────────────────────────
export default function GroupDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const toast = useToast();
  const [group, setGroup] = useState(null);
  const [loading, setLoading] = useState(true);
  const [tab, setTab] = useState('members');
  const [isMember, setIsMember] = useState(false);

  useEffect(() => {
    groupAPI.getById(id).then(r => { setGroup(r.data); setLoading(false); }).catch(() => navigate('/groups'));
    if (user) {
      groupAPI.getMyGroups().then(r => { setIsMember(r.data.some(g => g.id === Number(id))); });
    }
  }, [id]);

  const handleJoin = async () => {
    try { await groupAPI.join(id); toast('Joined!', 'success'); setIsMember(true); groupAPI.getById(id).then(r => setGroup(r.data)); }
    catch (err) { toast(err.response?.data?.message || 'Failed to join', 'error'); }
  };

  const handleLeave = async () => {
    if (!window.confirm('Leave this group?')) return;
    try { await groupAPI.leave(id); toast('Left group', 'success'); setIsMember(false); groupAPI.getById(id).then(r => setGroup(r.data)); }
    catch (err) { toast(err.response?.data?.message || 'Failed to leave', 'error'); }
  };

  const handleDelete = async () => {
    if (!window.confirm('Delete this group permanently?')) return;
    try { await groupAPI.delete(id); toast('Group deleted', 'success'); navigate('/groups'); }
    catch { toast('Failed to delete', 'error'); }
  };

  if (loading) return <div className="app-shell"><Sidebar /><div className="main-content"><div className="page-loading"><div className="spinner" style={{ width: 40, height: 40, borderWidth: 3 }} /></div></div></div>;

  const isCreator = user?.email === group.creator?.email;
  const stars = group.averageRating ? '★'.repeat(Math.round(group.averageRating)) : null;

  return (
    <div className="app-shell">
      <Sidebar />
      <div className="main-content">
        <div className="page-body">
          <div className="group-detail-hero">
            <button className="btn btn-ghost btn-sm" style={{ marginBottom: 16, color: 'rgba(255,255,255,0.6)', borderColor: 'rgba(255,255,255,0.2)' }} onClick={() => navigate('/groups')}>← Back</button>
            <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', gap: 20, flexWrap: 'wrap' }}>
              <div style={{ flex: 1 }}>
                <span className="group-subject-pill" style={{ background: 'rgba(255,255,255,0.15)', color: '#fff' }}>{group.subject}</span>
                <h1 style={{ marginTop: 10 }}>{group.name}</h1>
                {group.description && <p style={{ color: 'rgba(255,255,255,0.65)', marginTop: 8, fontWeight: 300, maxWidth: 600 }}>{group.description}</p>}
              </div>
              <div style={{ display: 'flex', gap: 10, flexShrink: 0, flexWrap: 'wrap' }}>
                {isCreator && <button className="btn btn-danger btn-sm" onClick={handleDelete}>Delete</button>}
                {user && !isCreator && (
                  isMember
                    ? <button className="btn btn-ghost btn-sm" onClick={handleLeave} style={{ color: '#fff', borderColor: 'rgba(255,255,255,0.3)' }}>Leave group</button>
                    : <button className="btn btn-primary btn-sm" onClick={handleJoin} disabled={group.status !== 'OPEN'}>Join group</button>
                )}
              </div>
            </div>
            <div className="hero-meta">
              <span className="hero-meta-item">{group.isOnline ? '🌐 Online' : `📍 ${group.location || 'Campus'}`}</span>
              <span className="hero-meta-item">👥 {group.currentMembers}/{group.maxMembers} members</span>
              <span className={`status-badge status-${group.status}`}>{group.status}</span>
              {stars && <span className="hero-meta-item stars">{stars} {group.averageRating?.toFixed(1)}</span>}
            </div>
          </div>

          <div className="tabs">
            {['members','sessions','chat','ratings'].map(t => (
              <button key={t} className={`tab-btn ${tab === t ? 'active' : ''}`} onClick={() => setTab(t)}>
                {t.charAt(0).toUpperCase() + t.slice(1)}
              </button>
            ))}
          </div>

          {tab === 'members' && <MembersTab groupId={id} />}
          {tab === 'sessions' && <SessionsTab groupId={id} isCreator={isCreator} />}
          {tab === 'chat' && <ChatTab groupId={id} user={user} />}
          {tab === 'ratings' && <RatingsTab groupId={id} isMember={isMember} />}
        </div>
      </div>
    </div>
  );
}
