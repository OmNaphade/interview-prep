import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { renderHook, act } from '@testing-library/react'
import { useStatusPoller } from '../../hooks/useStatusPoller'
import * as api from '../../services/api'

vi.mock('../../services/api', () => ({
  statusAPI: {
    ping: vi.fn(),
  },
}))

describe('useStatusPoller', () => {
  beforeEach(() => {
    vi.useFakeTimers()
  })

  afterEach(() => {
    vi.useRealTimers()
    vi.clearAllMocks()
  })

  it('starts with checking status', () => {
    api.statusAPI.ping.mockResolvedValue({ data: { groq: 'running', database: 'connected' } })

    const { result } = renderHook(() => useStatusPoller(30000))

    expect(result.current.groq).toBe('checking')
    expect(result.current.database).toBe('checking')
  })

  it('updates status after successful ping', async () => {
    api.statusAPI.ping.mockResolvedValue({ data: { groq: 'running', database: 'connected' } })

    const { result } = renderHook(() => useStatusPoller(30000))

    // Advance by 0ms to flush the initial check() microtasks without triggering the interval
    await act(async () => {
      await vi.advanceTimersByTimeAsync(0)
    })

    expect(result.current.groq).toBe('running')
    expect(result.current.database).toBe('connected')
  })

  it('sets offline status when ping fails', async () => {
    api.statusAPI.ping.mockRejectedValue(new Error('Network error'))

    const { result } = renderHook(() => useStatusPoller(30000))

    await act(async () => {
      await vi.advanceTimersByTimeAsync(0)
    })

    expect(result.current.groq).toBe('offline')
    expect(result.current.database).toBe('offline')
  })

  it('polls at the specified interval', async () => {
    api.statusAPI.ping.mockResolvedValue({ data: { groq: 'running', database: 'connected' } })

    renderHook(() => useStatusPoller(5000))

    await act(async () => {
      await vi.advanceTimersByTimeAsync(5001)
    })

    // Called once on mount + once after interval
    expect(api.statusAPI.ping).toHaveBeenCalledTimes(2)
  })
})
