import { describe, it, expect, beforeEach } from 'vitest'
import { useUIStore } from '../../store/uiStore'
import { act } from '@testing-library/react'

describe('uiStore', () => {
  beforeEach(() => {
    act(() => {
      useUIStore.setState({ darkMode: false, sidebarOpen: true, toasts: [] })
    })
    document.documentElement.classList.remove('dark')
  })

  it('toggleDarkMode flips darkMode state', () => {
    act(() => {
      useUIStore.getState().toggleDarkMode()
    })
    expect(useUIStore.getState().darkMode).toBe(true)
  })

  it('toggleDarkMode updates state (DOM mutation is App.jsx responsibility)', () => {
    act(() => {
      useUIStore.getState().toggleDarkMode()
    })
    expect(useUIStore.getState().darkMode).toBe(true)
  })

  it('toggleSidebar flips sidebarOpen', () => {
    act(() => {
      useUIStore.getState().toggleSidebar()
    })
    expect(useUIStore.getState().sidebarOpen).toBe(false)
  })

  it('addToast appends a toast', () => {
    act(() => {
      useUIStore.getState().addToast({ type: 'success', message: 'Done!' })
    })
    expect(useUIStore.getState().toasts).toHaveLength(1)
    expect(useUIStore.getState().toasts[0].message).toBe('Done!')
  })

  it('removeToast removes toast by id', () => {
    act(() => {
      useUIStore.getState().addToast({ type: 'info', message: 'Hello' })
    })
    const id = useUIStore.getState().toasts[0].id
    act(() => {
      useUIStore.getState().removeToast(id)
    })
    expect(useUIStore.getState().toasts).toHaveLength(0)
  })
})
