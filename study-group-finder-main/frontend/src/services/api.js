import axios from 'axios';

const api = axios.create({ baseURL: '/api' });

api.interceptors.request.use(cfg => {
  const token = localStorage.getItem('token');
  if (token) cfg.headers.Authorization = `Bearer ${token}`;
  return cfg;
});

api.interceptors.response.use(
  r => r,
  err => {
    if (err.response?.status === 401) {
      localStorage.clear();
      window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

// Auth
export const authAPI = {
  register: d => api.post('/auth/register', d),
  login: d => api.post('/auth/login', d),
};

// Groups
export const groupAPI = {
  search: (params) => api.get('/groups', { params }),
  getById: id => api.get(`/groups/${id}`),
  create: d => api.post('/groups', d),
  update: (id, d) => api.put(`/groups/${id}`, d),
  delete: id => api.delete(`/groups/${id}`),
  join: id => api.post(`/groups/${id}/join`),
  leave: id => api.post(`/groups/${id}/leave`),
  getMembers: id => api.get(`/groups/${id}/members`),
  getMyGroups: () => api.get('/groups/my'),
  getLeaderboard: () => api.get('/groups/leaderboard'),
};

// Sessions
export const sessionAPI = {
  create: d => api.post('/sessions', d),
  getByGroup: id => api.get(`/sessions/group/${id}`),
  cancel: id => api.patch(`/sessions/${id}/cancel`),
};

// Ratings
export const ratingAPI = {
  create: d => api.post('/ratings', d),
  getByGroup: id => api.get(`/ratings/group/${id}`),
  getAverage: id => api.get(`/ratings/group/${id}/average`),
};

// Chat
export const chatAPI = {
  getHistory: (id, limit = 50) => api.get(`/chat/group/${id}`, { params: { limit } }),
};

export default api;
