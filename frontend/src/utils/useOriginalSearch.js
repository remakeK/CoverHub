import { useEffect, useRef, useState } from 'react'
import { searchOriginalTracks } from '../services/trackSearch'

export function useOriginalSearch() {
  const [results, setResults] = useState(null)
  const [pending, setPending] = useState(false)
  const [error, setError] = useState('')
  const request = useRef(null)
  useEffect(() => () => request.current?.abort(), [])

  function clear() {
    request.current?.abort()
    setResults(null)
    setPending(false)
    setError('')
  }

  async function search(query, previous = null) {
    const text = query.trim()
    if (!text) return
    request.current?.abort()
    const controller = new AbortController()
    request.current = controller
    const { signal } = controller
    setPending(true)
    setError('')
    if (!previous) setResults(null)
    try {
      const result = await searchOriginalTracks(text, previous ? previous.page + 1 : 0, signal)
      if (!signal.aborted) {
        setResults({ ...result, query: text, content: [...(previous?.content ?? []), ...result.content] })
      }
    } catch (error) {
      if (!signal.aborted) setError(error.message)
    } finally {
      if (!signal.aborted) setPending(false)
    }
  }

  return { results, pending, error, clear, search,
    hasMore: Boolean(results && results.page + 1 < results.totalPages),
    loadMore: () => { if (results && !pending) return search(results.query, results) },
  }
}
