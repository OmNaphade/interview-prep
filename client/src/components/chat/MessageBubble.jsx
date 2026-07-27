import React from 'react'
import { useUIStore } from '../../store/uiStore'
import { renderContent } from '../../utils/parseMessageContent'

const MessageBubble = ({ role, content, sources }) => {
  const { darkMode } = useUIStore()
  const isUserMessage = role === 'user'
  const messageClasses = isUserMessage
    ? `${darkMode ? 'bg-blue-600' : 'bg-blue-500'} text-white`
    : `${darkMode ? 'bg-gray-800' : 'bg-gray-200'} ${darkMode ? 'text-white' : 'text-gray-900'}`

  return (
    <div className={`flex ${isUserMessage ? 'justify-end' : 'justify-start'} mb-4`}>
      <div className={`max-w-2xl p-4 rounded-lg ${messageClasses}`}>
        <div className="text-sm">{renderContent(content)}</div>
        {sources && sources.length > 0 && (
          <div className="mt-4 pt-4 border-t border-gray-400">
            <p className="text-xs font-semibold mb-2">Sources:</p>
            <div className="space-y-1">
              {sources.map((source) => (
                <div key={source.filename} className="text-xs">
                  📄 {source.filename}
                  {source.pageNum && ` - Page ${source.pageNum}`}
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  )
}

export default MessageBubble
