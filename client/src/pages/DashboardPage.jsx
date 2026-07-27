import React from 'react'
import { useUIStore } from '../store/uiStore'
import { useAuthStore } from '../store/authStore'
import { useNavigate } from 'react-router-dom'
import Navbar from '../components/ui/Navbar'
import Sidebar from '../components/ui/Sidebar'
import TopicCard from '../components/interview/TopicCard'
import { TOPICS } from '../constants/topics'
import { useDashboardData } from '../hooks/useDashboardData'
import { topicProgress } from '../utils/progress'

const DashboardPage = () => {
  const { darkMode, sidebarOpen } = useUIStore()
  const { user } = useAuthStore()
  const navigate = useNavigate()
  const { topicStats, progressByTopic } = useDashboardData()

  const requireLogin = (path) => {
    if (user) {
      navigate(path)
      return
    }
    navigate('/login', { state: { from: { pathname: path } } })
  }

  return (
    <div className={`h-screen flex flex-col ${darkMode ? 'bg-gray-900 text-white' : 'bg-white text-gray-900'}`}>
      <Navbar />
      <div className="flex flex-1 overflow-hidden">
        <Sidebar />
        <div className={`flex-1 ${sidebarOpen ? 'ml-64' : 'ml-20'} overflow-y-auto`}>
          <div className="p-8 max-w-7xl mx-auto">
            <h1 className="text-4xl font-bold mb-2">Dashboard</h1>
            <p className="text-gray-400 mb-8">Select a topic to start preparing</p>

            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {TOPICS.map((topic) => (
                <TopicCard
                  key={topic}
                  topic={topic.replaceAll('_', ' ').toUpperCase()}
                  questionCount={topicStats[topic]?.total || 0}
                  difficulty={{
                    easy: topicStats[topic]?.easy || 0,
                    medium: topicStats[topic]?.medium || 0,
                    hard: topicStats[topic]?.hard || 0,
                  }}
                  progress={topicProgress(progressByTopic[topic])}
                  onClick={() => requireLogin(`/topics/${topic}`)}
                />
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default DashboardPage
