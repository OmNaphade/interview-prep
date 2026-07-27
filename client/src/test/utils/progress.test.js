import { describe, it, expect } from 'vitest'
import { topicProgress } from '../../utils/progress'

describe('topicProgress', () => {
  it('returns 0 when items is empty', () => {
    expect(topicProgress([])).toBe(0)
  })

  it('returns 0 when no steps are done', () => {
    const items = [{ stepName: 'theory', status: 'pending' }]
    expect(topicProgress(items)).toBe(0)
  })

  it('returns 25 when 1 of 4 steps is done', () => {
    const items = [{ stepName: 'theory', status: 'done' }]
    expect(topicProgress(items)).toBe(25)
  })

  it('returns 50 when 2 of 4 steps are done', () => {
    const items = [
      { stepName: 'theory', status: 'done' },
      { stepName: 'coding', status: 'done' },
    ]
    expect(topicProgress(items)).toBe(50)
  })

  it('returns 100 when all 4 steps are done', () => {
    const items = [
      { stepName: 'theory', status: 'done' },
      { stepName: 'coding', status: 'done' },
      { stepName: 'interview', status: 'done' },
      { stepName: 'roadmap', status: 'done' },
    ]
    expect(topicProgress(items)).toBe(100)
  })

  it('ignores duplicate step names (only counts unique done steps)', () => {
    const items = [
      { stepName: 'theory', status: 'done' },
      { stepName: 'theory', status: 'done' }, // duplicate
    ]
    // only 1 unique done step out of 4
    expect(topicProgress(items)).toBe(25)
  })
})
