import { useState, useEffect } from 'react'
import { questionsAPI, progressAPI } from '../services/api'

export function useTopicData(topic) {
  const [questions, setQuestions] = useState([])
  const [roadmap, setRoadmap] = useState([])
  const [progress, setProgress] = useState({})
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const load = async () => {
      setLoading(true)
      try {
        const [questionRes, roadmapRes, progressRes] = await Promise.all([
          questionsAPI.getQuestionsByTopic(topic),
          questionsAPI.getRoadmap(topic),
          progressAPI.getAllProgress(),
        ])
        const rawQuestions = Array.isArray(questionRes.data)
          ? questionRes.data
          : Array.isArray(questionRes.data?.content)
          ? questionRes.data.content
          : []
        setQuestions(rawQuestions)
        setRoadmap(Array.isArray(roadmapRes.data) ? roadmapRes.data : [])

        // Backend returns List<TopicProgress>; each entry has topic + completedSteps (comma-separated)
        const progressList = Array.isArray(progressRes.data) ? progressRes.data : []
        const topicEntry = progressList.find((item) => item.topic === topic)
        if (topicEntry && topicEntry.completedSteps) {
          const stepMap = {}
          topicEntry.completedSteps.split(',').filter(Boolean).forEach((step) => {
            stepMap[step] = 'done'
          })
          setProgress(stepMap)
        } else {
          setProgress({})
        }
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [topic])

  const markDone = async (stepName) => {
    await progressAPI.updateProgress(topic, stepName, { status: 'done' })
    setProgress((current) => ({ ...current, [stepName]: 'done' }))
  }

  return { questions, roadmap, progress, loading, markDone }
}
