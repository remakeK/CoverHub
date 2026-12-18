import { useState, useSyncExternalStore } from 'react'
import { useAuth } from '../context/authSession'
import { rateCover } from '../services/coverService'

const responses = new Map()
const requests = new Set()
const listeners = new Set()

function subscribe(listener) {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

function rememberedRating(key) {
  if (responses.has(key)) return responses.get(key)
  try {
    const saved = localStorage.getItem(key)
    if (saved === 'true') return true
    if (saved === 'false') return false
  } catch {
    // The response can still be shared for this page session.
  }
  return null
}

export function useCoverRating(cover) {
  const { user, token } = useAuth()
  const key = token && user ? 'coverhub:rating:' + user.id + ':' + cover.id : null
  const remembered = useSyncExternalStore(subscribe, () => key ? rememberedRating(key) : null)
  const [pending, setPending] = useState(false)
  const [error, setError] = useState('')
  const result = remembered !== null && typeof remembered === 'object' ? remembered : null
  const currentRating = key && (result ? result.currentUserRating
    : Object.hasOwn(cover, 'currentUserRating') ? cover.currentUserRating : remembered)

  async function toggleRating(next) {
    if (!key || requests.has(key)) return
    requests.add(key)
    setPending(true)
    setError('')
    try {
      const updated = await rateCover(token, cover.id, currentRating === next ? null : next)
      responses.set(key, updated)
      try {
        if (typeof updated.currentUserRating === 'boolean') {
          localStorage.setItem(key, String(updated.currentUserRating))
        } else {
          localStorage.removeItem(key)
        }
      } catch {
        // Keep the confirmed response in memory if storage is unavailable.
      }
      listeners.forEach((listener) => listener())
    } catch (error) {
      setError(error.message)
    } finally {
      requests.delete(key)
      setPending(false)
    }
  }

  return {
    currentRating,
    likes: result?.likes ?? cover.likes,
    dislikes: result?.dislikes ?? cover.dislikes,
    pending, error, toggleRating,
  }
}
