import React from 'react'
import { useUIStore } from '../../store/uiStore'
import { useNavigate } from 'react-router-dom'
import { Trash2, MessageSquare } from 'lucide-react'
import { groupByDate } from '../../utils/groupByDate'

const ChatSidebar = ({ sessions, onDelete, onSelect }) => {
  const { darkMode } = useUIStore()
  const navigate = useNavigate()

  const grouped = groupByDate(sessions)

  const renderSection = (title, items) => {
    if (!items || items.length === 0) return null
    return (
      <div key={title}>
        <h3 className="text-xs font-semibold text-gray-500 mb-2">{title.toUpperCase()}</h3>
        {items.map((session) => (
          <button
            type="button"
            key={session.id}
            onClick={() => onSelect(session.id)}
            className="w-full text-left p-2 rounded cursor-pointer group flex items-center justify-between hover:bg-gray-700 transition-colors"
          >
            <div className="flex items-center gap-2 flex-1 min-w-0">
              <MessageSquare size={16} />
              <span className="text-sm truncate">{session.title}</span>
            </div>
            <button
              onClick={(e) => { e.stopPropagation(); onDelete(session.id) }}
              className="opacity-0 group-hover:opacity-100 p-1"
              type="button"
            >
              <Trash2 size={14} />
            </button>
          </button>
        ))}
      </div>
    )
  }

  return (
    <div className={`w-64 ${darkMode ? 'bg-gray-800' : 'bg-gray-50'} p-4 space-y-4 max-h-screen overflow-y-auto`}>
      <button
        onClick={() => navigate('/chat')}
        className="w-full p-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
      >
        + New Chat
      </button>

      {renderSection('Today', grouped['Today'])}
      {renderSection('Yesterday', grouped['Yesterday'])}
      {renderSection('Last 7 days', grouped['Last 7 days'])}
      {renderSection('Older', grouped['Older'])}
    </div>
  )
}

export default ChatSidebar
