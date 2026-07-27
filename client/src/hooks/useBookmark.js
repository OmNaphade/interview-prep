import { useState } from 'react'
import { progressAPI } from '../services/api'
import { useUIStore } from '../store/uiStore'

export const useBookmark = () => {
  const { addToast } = useUIStore()
  const [bookmarks, setBookmarks] = useState([])

  const addBookmark = async (data) => {
    try {
      const res = await progressAPI.addBookmark(data)
      setBookmarks((prev) => [...prev, res.data])
      addToast({ type: 'success', message: 'Bookmarked!' })
    } catch (error) {
      console.error('Bookmark add failed:', error)
      addToast({ type: 'error', message: 'Failed to bookmark' })
    }
  }

  const removeBookmark = async (bookmarkId) => {
    try {
      await progressAPI.removeBookmark(bookmarkId)
      setBookmarks((prev) => prev.filter((b) => b.id !== bookmarkId))
      addToast({ type: 'success', message: 'Bookmark removed!' })
    } catch (error) {
      console.error('Bookmark remove failed:', error)
      addToast({ type: 'error', message: 'Failed to remove bookmark' })
    }
  }

  return { bookmarks, addBookmark, removeBookmark }
}
