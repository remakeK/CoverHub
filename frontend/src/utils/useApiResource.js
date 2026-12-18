import { useEffect, useState } from 'react'
import { get } from '../services/api'

export function useApiResource(path) {
  const [response, setResponse] = useState(null)
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    if (!path) return
    const controller = new AbortController()
    const { signal } = controller
    get(path, signal)
      .then((data) => { if (!signal.aborted) setResponse({ path, attempt, data }) })
      .catch((error) => { if (!signal.aborted) setResponse({ path, attempt, error }) })
    return () => controller.abort()
  }, [path, attempt])

  const current = response && response.path === path && response.attempt === attempt ? response : null
  return { data: current?.data, error: current?.error, retry: () => setAttempt((value) => value + 1) }
}
