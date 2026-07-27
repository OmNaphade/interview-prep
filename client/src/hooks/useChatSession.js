import { useState } from 'react'
import { chatAPI } from '../services/api'
import { useChatStore } from '../store/chatStore'

export function useChatSession() {
  const { activeSessionId, setActiveSession } = useChatStore()
  const [creating, setCreating] = useState(false)

  const ensureSession = async (chatMode) => {
    if (activeSessionId) return activeSessionId
    setCreating(true)
    try {
      const res = await chatAPI.createSession({ mode: chatMode })
      const sessionId = res.data.id
      setActiveSession(sessionId)
      return sessionId
    } finally {
      setCreating(false)
    }
  }

  return { activeSessionId, ensureSession, creating }
}
