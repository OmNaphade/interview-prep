import { describe, it, expect, beforeAll, afterAll, vi } from 'vitest'
import { groupByDate } from '../../utils/groupByDate'

describe('groupByDate', () => {
  const now = new Date('2024-01-15T12:00:00Z')

  beforeAll(() => {
    vi.useFakeTimers()
    vi.setSystemTime(now)
  })

  afterAll(() => {
    vi.useRealTimers()
  })

  it('groups session from today into Today', () => {
    const sessions = [{ id: '1', createdAt: '2024-01-15T08:00:00Z' }]
    const groups = groupByDate(sessions)
    expect(groups['Today']).toHaveLength(1)
    expect(groups['Today'][0].id).toBe('1')
  })

  it('groups session from yesterday into Yesterday', () => {
    const sessions = [{ id: '2', createdAt: '2024-01-14T10:00:00Z' }]
    const groups = groupByDate(sessions)
    expect(groups['Yesterday']).toHaveLength(1)
  })

  it('groups session from last 7 days', () => {
    const sessions = [{ id: '3', createdAt: '2024-01-10T10:00:00Z' }]
    const groups = groupByDate(sessions)
    expect(groups['Last 7 days']).toHaveLength(1)
  })

  it('groups old session into Older', () => {
    const sessions = [{ id: '4', createdAt: '2023-12-01T10:00:00Z' }]
    const groups = groupByDate(sessions)
    expect(groups['Older']).toHaveLength(1)
  })

  it('handles empty sessions array', () => {
    const groups = groupByDate([])
    expect(groups['Today']).toHaveLength(0)
    expect(groups['Yesterday']).toHaveLength(0)
    expect(groups['Last 7 days']).toHaveLength(0)
    expect(groups['Older']).toHaveLength(0)
  })

  it('does not mutate the input array', () => {
    const sessions = [{ id: '1', createdAt: '2024-01-15T08:00:00Z' }]
    const original = [...sessions]
    groupByDate(sessions)
    expect(sessions).toEqual(original)
  })
})
