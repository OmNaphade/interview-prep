import { useState } from 'react'
import { documentsAPI } from '../services/api'
import { useUIStore } from '../store/uiStore'

export const useDocuments = () => {
  const [documents, setDocuments] = useState([])
  const [loading, setLoading] = useState(false)
  const { addToast } = useUIStore()

  const ingestDocument = async (formData) => {
    setLoading(true)
    try {
      const res = await documentsAPI.ingestDocument(formData)
      setDocuments((prev) => [...prev, res.data])
      addToast({ type: 'success', message: 'Document ingested!' })
    } catch (error) {
      console.error('Document ingest failed:', error)
      addToast({ type: 'error', message: 'Failed to ingest document' })
    } finally {
      setLoading(false)
    }
  }

  return { documents, loading, ingestDocument, setDocuments }
}
