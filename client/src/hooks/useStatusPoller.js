import { useState, useEffect } from 'react'
import { statusAPI } from '../services/api'

export function useStatusPoller(intervalMs = 30000) {
  const [status, setStatus] = useState({ groq: 'checking', database: 'checking' })

  useEffect(() => {
    const check = async () => {
      try {
        const res = await statusAPI.ping()
        setStatus(res.data)
      } catch {
        setStatus({ groq: 'offline', database: 'offline' })
      }
    }
    check()
    const id = setInterval(check, intervalMs)
    return () => clearInterval(id)
  }, [intervalMs])

  return status
}
