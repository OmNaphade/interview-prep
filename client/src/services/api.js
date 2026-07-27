import axios from 'axios'

const API_BASE_URL = '/api/v1'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Attach JWT token from localStorage to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('auth_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// On 401, clear stale token
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('auth_token')
    }
    return Promise.reject(error)
  }
)

// ─── AUTH ENDPOINTS ───────────────────────────────────

export const authAPI = {
  // Java backend doesn't expose a config endpoint — return sensible defaults
  config: () => Promise.resolve({ data: { passwordAuth: true, github: false, google: false } }),

  signup: (data) => api.post('/auth/signup', data),
  login: (data) => api.post('/auth/login', data),

  // JWT is stateless — logout only clears the local token
  logout: () => {
    localStorage.removeItem('auth_token')
    return Promise.resolve({ data: {} })
  },

  me: () => api.get('/users/me'),
  updateProfile: (data) => api.put('/users/me', data),
  changePassword: (data) => api.post('/auth/change-password', data),
  forgotPassword: ({ email }) =>
    api.post('/auth/forgot-password', null, { params: { email } }),
  resetPassword: ({ token, newPassword }) =>
    api.post('/auth/reset-password', null, { params: { token, newPassword } }),
}

// ─── CHAT ENDPOINTS ───────────────────────────────────

export const chatAPI = {
  getSessions: () => api.get('/chat/sessions'),

  // Java keeps messages at a separate endpoint
  getSessionMessages: (sessionId) =>
    api.get(`/chat/sessions/${sessionId}/messages`),

  // Java uses query params, not a JSON body
  createSession: (data) =>
    api.post('/chat/sessions', null, {
      params: { title: data?.title, topic: data?.mode },
    }),

  deleteSession: (sessionId) => api.delete(`/chat/sessions/${sessionId}`),

  // These moved to /playground in the Java backend
  getHint: (data) =>
    api.post('/playground/hint', null, {
      params: { topic: data.topic, question: data.question },
    }),
  getCodeReview: (data) =>
    api.post('/playground/review', null, {
      params: { code: data.code, language: data.language || 'javascript' },
    }),

  // Non-streaming message send (Java has no SSE endpoint)
  sendMessage: (data) => api.post('/chat/messages', data),
}

// ─── QUESTIONS ENDPOINTS ──────────────────────────────

export const questionsAPI = {
  // Java: GET /questions/category/:category  (returns paginated)
  getQuestionsByTopic: (topic) => api.get(`/questions/category/${topic}`),

  // Java: GET /questions/:questionId  (topic param is not needed)
  getQuestion: (_topic, questionId) => api.get(`/questions/${questionId}`),

  // Roadmap is not implemented in the Java backend
  getRoadmap: (_topic) => Promise.resolve({ data: [] }),
}

// ─── INTERVIEW ENDPOINTS ──────────────────────────────

export const interviewAPI = {
  startInterview: ({ topic, difficulty } = {}) =>
    api.post('/interviews/start', null, {
      params: { topic, difficulty: difficulty || 'easy' },
    }),

  submitAnswer: ({ sessionId, questionsAttempted, correctAnswers } = {}) =>
    api.put(`/interviews/${sessionId}/progress`, null, {
      params: { questionsAttempted, correctAnswers },
    }),

  getInterviewSummary: (sessionId) => api.get(`/interviews/${sessionId}`),
}

// ─── DOCUMENTS ENDPOINTS ──────────────────────────────

export const documentsAPI = {
  // Java expects multipart/form-data with a "file" field
  ingestDocument: (formData) =>
    api.post('/documents/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }),

  getDocuments: () => api.get('/documents'),

  getChunks: (documentId) => api.get(`/documents/${documentId}/chunks`),

  deleteDocument: (documentId) => api.delete(`/documents/${documentId}`),

  // Not implemented in the Java backend
  generateQuestions: () => Promise.resolve({ data: [] }),
  searchDocuments: () => Promise.resolve({ data: [] }),
}

// ─── PROGRESS ENDPOINTS ───────────────────────────────

export const progressAPI = {
  getAllProgress: () => api.get('/progress'),

  updateProgress: (topic, stepName, data) =>
    api.put(`/progress/${topic}/${stepName}`, data),

  // Bookmarks live under /bookmarks in Java
  getBookmarks: () => api.get('/bookmarks'),
  addBookmark: ({ questionId }) =>
    api.post('/bookmarks', null, { params: { questionId } }),
  removeBookmark: (questionId) =>
    api.delete('/bookmarks', { params: { questionId } }),
}

// ─── STATUS ENDPOINTS ─────────────────────────────────

export const statusAPI = {
  // Java: GET /status/health  — normalise response for the Navbar indicator
  ping: () =>
    api
      .get('/status/health')
      .then((res) => ({
        ...res,
        data: {
          groq: typeof res.data === 'string' && res.data.includes('running') ? 'running' : 'offline',
          database: typeof res.data === 'string' && res.data.includes('running') ? 'connected' : 'offline',
        },
      }))
      .catch(() => ({ data: { groq: 'offline', database: 'offline' } })),
}

// ─── ADMIN ENDPOINTS ──────────────────────────────────

export const adminAPI = {
  // Map Java /admin/statistics to the shape the AdminPage expects
  dashboard: () =>
    api.get('/admin/statistics').then((res) => ({
      ...res,
      data: {
        stats: {
          totalUsers: res.data.totalUsers ?? 0,
          activeUsers: 0,
          totalSessions: 0,
          totalMessages: 0,
          totalQuestions: 0,
          totalRoadmapItems: 0,
        },
      },
    })),

  // Monitoring metrics are not implemented in the Java backend
  monitoring: () => Promise.resolve({ data: null }),

  getUsers: () =>
    api.get('/admin/users').then((res) => ({
      ...res,
      data: Array.isArray(res.data) ? res.data : res.data?.content ?? [],
    })),

  deleteUser: (userId) => api.delete(`/admin/users/${userId}`),

  // These Java admin endpoints are not implemented — return empty results
  getProgress: () => Promise.resolve({ data: [] }),
  deleteProgress: () => Promise.resolve({ data: {} }),
  clearUserProgress: () => Promise.resolve({ data: {} }),
  getQuestions: () => Promise.resolve({ data: [] }),
  createQuestion: () => Promise.resolve({ data: {} }),
  updateQuestion: () => Promise.resolve({ data: {} }),
  deleteQuestion: () => Promise.resolve({ data: {} }),
  getRoadmap: () => Promise.resolve({ data: [] }),
  createRoadmapItem: () => Promise.resolve({ data: {} }),
  updateRoadmapItem: () => Promise.resolve({ data: {} }),
  deleteRoadmapItem: () => Promise.resolve({ data: {} }),
}

// ─── PLAYGROUND ENDPOINTS ────────────────────────────

export const playgroundAPI = {
  // Java backend does not expose a language list or Docker code runner
  getLanguages: () => Promise.resolve({ data: [] }),
  runCode: () =>
    Promise.reject(
      new Error('Code execution is not available. The Java backend does not include a Docker runner.')
    ),
}

export default api
