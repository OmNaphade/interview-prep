import { describe, it, expect, beforeEach } from 'vitest'
import { useAuthStore } from '../../store/authStore'
import { act } from '@testing-library/react'

describe('authStore', () => {
  beforeEach(() => {
    localStorage.clear()
    act(() => {
      useAuthStore.setState({ user: null, token: null, checked: false })
    })
  })

  it('setUser sets the current user', () => {
    const user = { id: 'user-1', email: 'test@example.com', name: 'Test' }
    act(() => {
      useAuthStore.getState().setUser(user)
    })
    expect(useAuthStore.getState().user).toEqual(user)
  })

  it('setToken saves token to state and localStorage', () => {
    act(() => {
      useAuthStore.getState().setToken('jwt-token-abc')
    })
    expect(useAuthStore.getState().token).toBe('jwt-token-abc')
    expect(localStorage.getItem('auth_token')).toBe('jwt-token-abc')
  })

  it('setToken with null removes token from localStorage', () => {
    localStorage.setItem('auth_token', 'old-token')
    act(() => {
      useAuthStore.getState().setToken(null)
    })
    expect(useAuthStore.getState().token).toBeNull()
    expect(localStorage.getItem('auth_token')).toBeNull()
  })

  it('clearUser clears user, token, and localStorage', () => {
    act(() => {
      useAuthStore.getState().setUser({ id: '1', email: 'a@b.com' })
      useAuthStore.getState().setToken('some-token')
      useAuthStore.getState().clearUser()
    })
    expect(useAuthStore.getState().user).toBeNull()
    expect(useAuthStore.getState().token).toBeNull()
    expect(localStorage.getItem('auth_token')).toBeNull()
  })

  it('setChecked updates the checked flag', () => {
    act(() => {
      useAuthStore.getState().setChecked(true)
    })
    expect(useAuthStore.getState().checked).toBe(true)
  })
})
