import { create } from 'zustand'
import { persist } from 'zustand/middleware'

export const useChatStore = create(
  persist(
    (set) => ({
      sessions: [],
      activeSessionId: null,
      messages: [],
      chatMode: 'general',
      isLoading: false,
      error: null,

      setActiveSession: (sessionId) => set({ activeSessionId: sessionId }),
      setChatMode: (mode) => set({ chatMode: mode }),
      setMessages: (messages) => set({ messages }),
      addMessage: (message) =>
        set((state) => ({ messages: [...state.messages, message] })),

      appendAssistantMessage: (content) =>
        set((state) => ({
          messages: [...state.messages, { role: 'assistant', content, streaming: true }],
        })),

      updateLastMessage: (content) =>
        set((state) => {
          const messages = [...state.messages]
          const lastIndex = messages.length - 1
          if (lastIndex >= 0 && messages[lastIndex].streaming) {
            messages[lastIndex] = { ...messages[lastIndex], content }
          }
          return { messages }
        }),

      finishStreamingMessage: () =>
        set((state) => ({
          messages: state.messages.map((message, index) =>
            index === state.messages.length - 1 && message.streaming
              ? { ...message, streaming: false }
              : message
          ),
        })),
      setLoading: (loading) => set({ isLoading: loading }),
      setError: (error) => set({ error }),
      setSessions: (sessions) => set({ sessions }),
      clearChat: () => set({ messages: [], activeSessionId: null }),
    }),
    {
      name: 'chat-storage',
      version: 2,
      partialize: (state) => ({
        activeSessionId: state.activeSessionId,
        chatMode: state.chatMode,
      }),
      migrate: (persistedState) => ({
        activeSessionId: persistedState?.activeSessionId || null,
        chatMode: persistedState?.chatMode || 'general',
      }),
    }
  )
)
