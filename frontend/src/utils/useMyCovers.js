import { useCallback, useEffect, useRef, useState } from 'react'
import { myCovers } from '../services/coverService'

export const processing = (status) => status === 'QUEUED' || status === 'PROCESSING'

export function mediaState(statuses) {
  const available = statuses.filter(Boolean)
  if (available.includes('PROCESSING_FAILED')) return 'failed'
  if (available.some(processing)) return 'processing'
  if (available.includes('UPLOADED')) return 'uploaded'
  if (available.length && available.every((status) => status === 'PROCESSING_COMPLETED')) return 'ready'
  return 'empty'
}

export const coverStatusLabels = {
  DRAFT: 'Черновик', UPLOADED: 'Загружен', PROCESSING: 'В обработке',
  PROCESSING_COMPLETED: 'Обработан', PUBLISHED: 'Опубликован',
}

export const mediaStatusLabels = {
  DRAFT: 'Черновик', UPLOADED: 'Загружен', QUEUED: 'В очереди',
  PROCESSING: 'В обработке', PROCESSING_FAILED: 'Ошибка обработки', PROCESSING_COMPLETED: 'Готов',
}

export function useMyCovers(token) {
  const [covers, setCovers] = useState(null)
  const [error, setError] = useState('')
  const latest = useRef(null)

  const reload = useCallback(() => {
    latest.current?.abort()
    const controller = new AbortController()
    latest.current = controller
    const { signal } = controller

    return myCovers(token, signal).then((next) => {
      if (!signal.aborted) {
        setCovers(next)
        setError('')
      }
    }).catch((error) => {
      if (!signal.aborted) setError(error.message)
    }).finally(() => {
      if (latest.current === controller) latest.current = null
    })
  }, [token])

  const active = Boolean(covers?.some((cover) => Object.values(cover.mediaStatuses).some(processing)))

  useEffect(() => {
    if (!token) return
    reload()
    return () => latest.current?.abort()
  }, [token, reload])

  useEffect(() => {
    if (!token || !active) return
    const timer = setInterval(() => { if (!latest.current) reload() }, 4000)
    return () => clearInterval(timer)
  }, [token, active, reload])

  return { covers, error, reload }
}
