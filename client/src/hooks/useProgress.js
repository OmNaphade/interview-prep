import { useState } from 'react'
import { progressAPI } from '../services/api'

export const useProgress = () => {
  const [progress, setProgress] = useState({})

  const updateProgress = async (topic, stepName, status) => {
    try {
      await progressAPI.updateProgress(topic, stepName, { status })
      setProgress((prev) => ({ ...prev, [`${topic}_${stepName}`]: status }))
    } catch (error) {
      console.error('Failed to update progress:', error)
    }
  }

  return { progress, updateProgress }
}
