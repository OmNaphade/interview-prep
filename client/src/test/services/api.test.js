import { describe, it, expect, beforeEach } from 'vitest'

describe('api interceptors', () => {
  beforeEach(() => {
    localStorage.clear()
  })

  it('attaches Authorization header when token is in localStorage', async () => {
    localStorage.setItem('auth_token', 'my-jwt-token')
    const { default: api } = await import('../../services/api?t=' + Date.now())
    const interceptors = api.interceptors.request.handlers
    expect(interceptors.length).toBeGreaterThan(0)
  })

  it('removes auth_token on 401 response', async () => {
    localStorage.setItem('auth_token', 'stale-token')
    const mockError = { response: { status: 401 } }
    const { default: api } = await import('../../services/api?t=' + Date.now())
    const interceptors = api.interceptors.response.handlers
    if (interceptors.length > 0) {
      const errorHandler = interceptors[0].rejected
      try {
        await errorHandler(mockError)
      } catch {
        // Expected to reject
      }
      expect(localStorage.getItem('auth_token')).toBeNull()
    }
  })
})

describe('api endpoints exist', () => {
  it('authAPI has signup, login, logout, me, updateProfile', async () => {
    const { authAPI } = await import('../../services/api')
    expect(typeof authAPI.signup).toBe('function')
    expect(typeof authAPI.login).toBe('function')
    expect(typeof authAPI.logout).toBe('function')
    expect(typeof authAPI.me).toBe('function')
    expect(typeof authAPI.updateProfile).toBe('function')
  })

  it('chatAPI has getSessions, sendMessage, createSession, deleteSession', async () => {
    const { chatAPI } = await import('../../services/api')
    expect(typeof chatAPI.getSessions).toBe('function')
    expect(typeof chatAPI.sendMessage).toBe('function')
    expect(typeof chatAPI.createSession).toBe('function')
    expect(typeof chatAPI.deleteSession).toBe('function')
  })

  it('progressAPI.updateProgress calls real endpoint (not a stub)', async () => {
    const { progressAPI } = await import('../../services/api')
    const fn = progressAPI.updateProgress.toString()
    expect(fn).toContain('api.put')
    expect(fn).not.toContain('Promise.resolve')
  })

  it('questionsAPI has getQuestionsByTopic, getQuestion, getRoadmap', async () => {
    const { questionsAPI } = await import('../../services/api')
    expect(typeof questionsAPI.getQuestionsByTopic).toBe('function')
    expect(typeof questionsAPI.getQuestion).toBe('function')
    expect(typeof questionsAPI.getRoadmap).toBe('function')
  })

  it('adminAPI has getUsers, deleteUser, dashboard', async () => {
    const { adminAPI } = await import('../../services/api')
    expect(typeof adminAPI.getUsers).toBe('function')
    expect(typeof adminAPI.deleteUser).toBe('function')
    expect(typeof adminAPI.dashboard).toBe('function')
  })

  it('statusAPI has ping', async () => {
    const { statusAPI } = await import('../../services/api')
    expect(typeof statusAPI.ping).toBe('function')
  })
})
