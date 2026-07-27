import { create } from 'zustand'
import { persist } from 'zustand/middleware'

export const useUIStore = create(
  persist(
    (set) => ({
      darkMode: true,
      sidebarOpen: true,
      toasts: [],

      toggleDarkMode: () => set((state) => ({ darkMode: !state.darkMode })),

      toggleSidebar: () =>
        set((state) => ({ sidebarOpen: !state.sidebarOpen })),

      addToast: (toast) =>
        set((state) => {
          const randomValues = new Uint8Array(16)
          crypto.getRandomValues(randomValues)
          const id = Array.from(randomValues, b => b.toString(16).padStart(2, '0')).join('')
          return {
            toasts: [...state.toasts, { id, ...toast }],
          }
        }),

      removeToast: (id) =>
        set((state) => ({
          toasts: state.toasts.filter((t) => t.id !== id),
        })),
    }),
    {
      name: 'ui-storage',
    }
  )
)
