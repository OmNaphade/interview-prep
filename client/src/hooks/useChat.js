import { useChatStore } from '../store/chatStore'

export const useChat = () => {
  const {
    sessions,
    activeSessionId,
    messages,
    chatMode,
    setActiveSession,
    setChatMode,
    setMessages,
    addMessage,
    setSessions,
  } = useChatStore()

  return {
    sessions,
    activeSessionId,
    messages,
    chatMode,
    setActiveSession,
    setChatMode,
    setMessages,
    addMessage,
    setSessions,
  }
}
