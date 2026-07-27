import React, { useEffect, useRef, useState } from 'react'
import { useUIStore } from '../store/uiStore'
import { useChatStore } from '../store/chatStore'
import { chatAPI } from '../services/api'
import Navbar from '../components/ui/Navbar'
import Sidebar from '../components/ui/Sidebar'
import ChatSidebar from '../components/chat/ChatSidebar'
import ChatInput from '../components/chat/ChatInput'
import MessageBubble from '../components/chat/MessageBubble'
import TypingIndicator from '../components/chat/TypingIndicator'
import ModeSelector from '../components/chat/ModeSelector'
import { useChatSession } from '../hooks/useChatSession'
import { Plus } from 'lucide-react'

const ChatPage = () => {
  const { darkMode, sidebarOpen } = useUIStore()
  const {
    sessions,
    messages,
    chatMode,
    setMessages,
    addMessage,
    appendAssistantMessage,
    updateLastMessage,
    finishStreamingMessage,
    setSessions,
    setActiveSession,
  } = useChatStore()
  const { ensureSession, activeSessionId } = useChatSession()
  const messagesEndRef = useRef(null)
  const [isStreaming, setIsStreaming] = useState(false)

  useEffect(() => {
    const loadSessions = async () => {
      try {
        const res = await chatAPI.getSessions()
        let list = res.data
        if (!Array.isArray(list)) {
          list = Array.isArray(res.data?.content) ? res.data.content : []
        }
        setSessions(list)
      } catch (error) {
        console.error('Failed to load sessions:', error)
      }
    }

    loadSessions()
  }, [setSessions])

  useEffect(() => {
    const loadMessages = async () => {
      if (activeSessionId) {
        try {
          const res = await chatAPI.getSessionMessages(activeSessionId)
          let msgs = res.data
          if (!Array.isArray(msgs)) {
            msgs = Array.isArray(res.data?.content) ? res.data.content : []
          }
          setMessages(msgs)
        } catch (error) {
          console.error('Failed to load messages:', error)
        }
      }
    }

    loadMessages()
  }, [activeSessionId, setMessages])

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  const handleSendMessage = async (message) => {
    let sessionId
    try {
      sessionId = await ensureSession(chatMode)
    } catch (error) {
      console.error('Failed to create session:', error)
      return
    }

    addMessage({ role: 'user', content: message })

    try {
      setIsStreaming(true)
      appendAssistantMessage('')

      const res = await chatAPI.sendMessage({
        sessionId,
        message,
        model: chatMode,
      })

      const aiContent =
        res.data?.content ||
        res.data?.message ||
        res.data?.response ||
        'No response'

      updateLastMessage(aiContent)
      finishStreamingMessage()
      setIsStreaming(false)
    } catch (error) {
      console.error('Failed to send message:', error)
      setIsStreaming(false)
      finishStreamingMessage()
    }
  }

  const handleStopStreaming = () => {
    setIsStreaming(false)
    finishStreamingMessage()
  }

  const handleDeleteSession = async (id) => {
    await chatAPI.deleteSession(id)
    setSessions(sessions.filter((s) => s.id !== id))
  }

  return (
    <div className={`h-screen flex flex-col ${darkMode ? 'bg-gray-900 text-white' : 'bg-white text-gray-900'}`}>
      <Navbar />
      <div className="flex flex-1 overflow-hidden">
        <Sidebar />
        <div className={`flex flex-1 ${sidebarOpen ? 'ml-64' : 'ml-20'}`}>
          <div className="hidden lg:block">
            <ChatSidebar
              sessions={sessions}
              onDelete={handleDeleteSession}
              onSelect={(id) => setActiveSession(id)}
            />
          </div>

          <div className="flex-1 flex flex-col">
            <div className="p-4 border-b border-gray-700">
              <ModeSelector />
            </div>

            <div className="flex-1 overflow-y-auto p-4">
              {messages.length === 0 ? (
                <div className="flex items-center justify-center h-full">
                  <div className="text-center">
                    <Plus size={48} className="mx-auto mb-4 opacity-50" />
                    <p className="text-xl font-semibold mb-2">Start a new conversation</p>
                    <p className="text-gray-500">Ask me anything or select a mode above</p>
                  </div>
                </div>
              ) : (
                <>
                  {messages.map((msg) => (
                    <MessageBubble
                      key={`${msg.role}-${msg.createdAt || ''}-${msg.content || ''}`}
                      role={msg.role}
                      content={msg.content}
                      sources={msg.sources}
                    />
                  ))}
                  {isStreaming && <TypingIndicator />}
                  <div ref={messagesEndRef} />
                </>
              )}
            </div>

            <ChatInput
              onSend={handleSendMessage}
              isStreaming={isStreaming}
              onStop={handleStopStreaming}
            />
          </div>
        </div>
      </div>
    </div>
  )
}

export default ChatPage
