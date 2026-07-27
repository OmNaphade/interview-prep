import { describe, it, expect } from 'vitest'
import { TOPICS } from '../../constants/topics'

describe('TOPICS constant', () => {
  it('is a non-empty array', () => {
    expect(Array.isArray(TOPICS)).toBe(true)
    expect(TOPICS.length).toBeGreaterThan(0)
  })

  it('contains expected topics', () => {
    expect(TOPICS).toContain('dsa')
    expect(TOPICS).toContain('python')
    expect(TOPICS).toContain('javascript')
    expect(TOPICS).toContain('java')
    expect(TOPICS).toContain('system_design')
  })

  it('has no duplicate topics', () => {
    const unique = new Set(TOPICS)
    expect(unique.size).toBe(TOPICS.length)
  })

  it('all topics are non-empty strings', () => {
    TOPICS.forEach((topic) => {
      expect(typeof topic).toBe('string')
      expect(topic.length).toBeGreaterThan(0)
    })
  })
})
