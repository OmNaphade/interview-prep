import React from 'react'
import CodeBlock from '../components/chat/CodeBlock'

export const renderContent = (text) => {
  const parts = []
  const codeRegex = /```(\w*)\n([\s\S]*?)```/g
  let lastIndex = 0
  let match

  while ((match = codeRegex.exec(text)) !== null) {
    if (match.index > lastIndex) {
      parts.push(
        <p key={`text-${lastIndex}`} className="mb-2">
          {text.substring(lastIndex, match.index)}
        </p>
      )
    }
    parts.push(
      <CodeBlock
        key={`code-${match.index}`}
        code={match[2]}
        language={match[1] || 'javascript'}
      />
    )
    lastIndex = codeRegex.lastIndex
  }

  if (lastIndex < text.length) {
    parts.push(
      <p key={`text-end`} className="mb-2">
        {text.substring(lastIndex)}
      </p>
    )
  }

  return parts.length > 0 ? parts : <p>{text}</p>
}
