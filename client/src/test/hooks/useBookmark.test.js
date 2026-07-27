import { describe, it, expect, vi, beforeEach } from 'vitest'
import { renderHook, act } from '@testing-library/react'
import { useBookmark } from '../../hooks/useBookmark'
import * as api from '../../services/api'

vi.mock('../../services/api', () => ({
  progressAPI: {
    addBookmark: vi.fn(),
    removeBookmark: vi.fn(),
    getBookmarks: vi.fn(),
  },
}))

// Mock uiStore so addToast doesn't cause issues
vi.mock('../../store/uiStore', () => ({
  useUIStore: () => ({ addToast: vi.fn() }),
}))

describe('useBookmark', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('addBookmark calls progressAPI.addBookmark with correct data', async () => {
    api.progressAPI.addBookmark.mockResolvedValue({ data: { id: 'bm-1' } })
    const { result } = renderHook(() => useBookmark())

    await act(async () => {
      await result.current.addBookmark({ questionId: 'q-123' })
    })

    expect(api.progressAPI.addBookmark).toHaveBeenCalledWith({ questionId: 'q-123' })
  })

  it('removeBookmark calls progressAPI.removeBookmark with bookmarkId', async () => {
    api.progressAPI.removeBookmark.mockResolvedValue({})
    const { result } = renderHook(() => useBookmark())

    await act(async () => {
      await result.current.removeBookmark('bm-1')
    })

    expect(api.progressAPI.removeBookmark).toHaveBeenCalledWith('bm-1')
  })

  it('addBookmark updates bookmarks state on success', async () => {
    api.progressAPI.addBookmark.mockResolvedValue({ data: { id: 'bm-1', questionId: 'q-123' } })
    const { result } = renderHook(() => useBookmark())

    await act(async () => {
      await result.current.addBookmark({ questionId: 'q-123' })
    })

    expect(result.current.bookmarks).toHaveLength(1)
    expect(result.current.bookmarks[0].id).toBe('bm-1')
  })

  it('removeBookmark removes bookmark from state on success', async () => {
    api.progressAPI.addBookmark.mockResolvedValue({ data: { id: 'bm-1', questionId: 'q-123' } })
    api.progressAPI.removeBookmark.mockResolvedValue({})
    const { result } = renderHook(() => useBookmark())

    await act(async () => {
      await result.current.addBookmark({ questionId: 'q-123' })
    })
    await act(async () => {
      await result.current.removeBookmark('bm-1')
    })

    expect(result.current.bookmarks).toHaveLength(0)
  })
})
