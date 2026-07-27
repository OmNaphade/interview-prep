import { create } from 'zustand'

export const useAuthStore = create((set) => ({
  user: null,
  token: localStorage.getItem('auth_token') || null,
  checked: false,

  setUser: (user) => set({ user, checked: true }),

  setToken: (token) => {
    if (token) {
      localStorage.setItem('auth_token', token)
    } else {
      localStorage.removeItem('auth_token')
    }
    set({ token })
  },

  clearUser: () => {
    localStorage.removeItem('auth_token')
    set({ user: null, token: null, checked: true })
  },

  setChecked: (checked) => set({ checked }),
}))
