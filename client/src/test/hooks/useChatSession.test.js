import { describe, it, expect, vi, beforeEach } from 'vitest'
import { renderHook, act } from '@testing-library/react'
import { useChatSession } from '../../hooks/useChatSession'
import { useChatStore } from '../../store/chatStore'
import * as api from '../../services/api'

vi.mock('../../services/api', () => ({
  chatAPI: {
    createSession: vi.fn(),
  },
}))

describe('useChatSession', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    act(() => {
      useChatStore.setState({
        activeSessionId: null,
        sessions: [],
        messages: [],
        chatMode: 'general',
      })
    })
  })

  it('returns existing sessionId if one exists', async () => {
    act(() => {
      useChatStore.setState({ activeSessionId: 'existing-session' })
    })

    const { result } = renderHook(() => useChatSession())

    const id = await act(async () => result.current.ensureSession('general'))
    expect(id).toBe('existing-session')
    expect(api.chatAPI.createSession).not.toHaveBeenCalled()
  })

  it('creates new session when none exists', async () => {
    api.chatAPI.createSession.mockResolvedValue({ data: { id: 'new-session-123' } })

    const { result } = renderHook(() => useChatSession())

    const id = await act(async () => result.current.ensureSession('general'))

    expect(id).toBe('new-session-123')
    expect(api.chatAPI.createSession).toHaveBeenCalledWith({ mode: 'general' })
    expect(useChatStore.getState().activeSessionId).toBe('new-session-123')
  })
})
