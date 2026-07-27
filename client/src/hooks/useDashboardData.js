import { useState, useEffect } from 'react'
import { questionsAPI, progressAPI } from '../services/api'
import { useAuthStore } from '../store/authStore'
import { TOPICS } from '../constants/topics'

export function useDashboardData() {
  const { user } = useAuthStore()
  const [topicStats, setTopicStats] = useState({})
  const [progressByTopic, setProgressByTopic] = useState({})
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const load = async () => {
      setLoading(true)
      const stats = {}
      for (const topic of TOPICS) {
        try {
          const res = await questionsAPI.getQuestionsByTopic(topic)
          const questions = Array.isArray(res.data)
            ? res.data
            : Array.isArray(res.data?.content)
            ? res.data.content
            : []
          stats[topic] = {
            total: questions.length,
            easy: questions.filter((q) => q.difficulty === 'easy').length,
            medium: questions.filter((q) => q.difficulty === 'medium').length,
            hard: questions.filter((q) => q.difficulty === 'hard').length,
          }
        } catch {
          stats[topic] = { total: 0, easy: 0, medium: 0, hard: 0 }
        }
      }
      setTopicStats(stats)

      if (user) {
        try {
          const progressRes = await progressAPI.getAllProgress()
          const grouped = {}
          ;(Array.isArray(progressRes.data) ? progressRes.data : []).forEach((item) => {
            if (!grouped[item.topic]) grouped[item.topic] = []
            grouped[item.topic].push(item)
          })
          setProgressByTopic(grouped)
        } catch {
          setProgressByTopic({})
        }
      }
      setLoading(false)
    }
    load()
  }, [user])

  return { topicStats, progressByTopic, loading }
}
