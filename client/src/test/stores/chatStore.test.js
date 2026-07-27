import { describe, it, expect, beforeEach } from 'vitest'
import { useChatStore } from '../../store/chatStore'
import { act } from '@testing-library/react'

describe('chatStore', () => {
  beforeEach(() => {
    act(() => {
      useChatStore.setState({
        sessions: [],
        messages: [],
        activeSessionId: null,
        chatMode: 'general',
      })
    })
  })

  it('setActiveSession sets the activeSessionId', () => {
    act(() => {
      useChatStore.getState().setActiveSession('session-abc')
    })
    expect(useChatStore.getState().activeSessionId).toBe('session-abc')
  })

  it('addMessage appends a message to messages', () => {
    act(() => {
      useChatStore.getState().addMessage({ role: 'user', content: 'Hello' })
    })
    expect(useChatStore.getState().messages).toHaveLength(1)
    expect(useChatStore.getState().messages[0].content).toBe('Hello')
  })

  it('appendAssistantMessage adds streaming assistant message', () => {
    act(() => {
      useChatStore.getState().appendAssistantMessage('...')
    })
    const msgs = useChatStore.getState().messages
    expect(msgs).toHaveLength(1)
    expect(msgs[0].role).toBe('assistant')
    expect(msgs[0].streaming).toBe(true)
  })

  it('updateLastMessage updates the last streaming message content', () => {
    act(() => {
      useChatStore.getState().appendAssistantMessage('')
      useChatStore.getState().updateLastMessage('Updated content')
    })
    const msgs = useChatStore.getState().messages
    expect(msgs[msgs.length - 1].content).toBe('Updated content')
  })

  it('finishStreamingMessage marks last message as not streaming', () => {
    act(() => {
      useChatStore.getState().appendAssistantMessage('final content')
      useChatStore.getState().finishStreamingMessage()
    })
    const msgs = useChatStore.getState().messages
    expect(msgs[msgs.length - 1].streaming).toBe(false)
  })

  it('setMessages replaces the messages array', () => {
    act(() => {
      useChatStore.getState().addMessage({ role: 'user', content: 'Old' })
      useChatStore.getState().setMessages([{ role: 'user', content: 'New' }])
    })
    const msgs = useChatStore.getState().messages
    expect(msgs).toHaveLength(1)
    expect(msgs[0].content).toBe('New')
  })

  it('setSessions sets the sessions array', () => {
    act(() => {
      useChatStore.getState().setSessions([{ id: 'session-1', title: 'Test' }])
    })
    expect(useChatStore.getState().sessions).toHaveLength(1)
    expect(useChatStore.getState().sessions[0].id).toBe('session-1')
  })

  it('setActiveSession exists (no typo)', () => {
    expect(typeof useChatStore.getState().setActiveSession).toBe('function')
  })
})
