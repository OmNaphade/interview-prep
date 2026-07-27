import { describe, it, expect } from 'vitest'
import { DIFFICULTY_COLORS } from '../../constants/ui'

describe('DIFFICULTY_COLORS constant', () => {
  it('has colors for easy, medium, and hard', () => {
    expect(DIFFICULTY_COLORS).toHaveProperty('easy')
    expect(DIFFICULTY_COLORS).toHaveProperty('medium')
    expect(DIFFICULTY_COLORS).toHaveProperty('hard')
  })

  it('all values are non-empty strings (CSS classes)', () => {
    Object.values(DIFFICULTY_COLORS).forEach((cls) => {
      expect(typeof cls).toBe('string')
      expect(cls.length).toBeGreaterThan(0)
    })
  })

  it('easy is green, medium is yellow, hard is red', () => {
    expect(DIFFICULTY_COLORS.easy).toContain('green')
    expect(DIFFICULTY_COLORS.medium).toContain('yellow')
    expect(DIFFICULTY_COLORS.hard).toContain('red')
  })
})
