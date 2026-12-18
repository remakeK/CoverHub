import { useEffect, useRef, useState } from 'react'
import { AuthContext } from './authSession'
import { getAccount, logout, refresh } from '../services/authService'
import { apiUrl } from '../services/api'
import { getProfile } from '../services/userService'
import { writeRefreshSession } from '../utils/sessionStorage'

async function loadSession({ accessToken }) {
  if (!accessToken) throw new Error('Сервер не вернул данные сессии.')
  const account = await getAccount(accessToken)
  const profile = await getProfile(account.id)
  return { accessToken, account, profile }
}

function expiresAt(token) {
  try {
    const claims = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')))
    return claims.exp * 1000
  } catch {
    return 0
  }
}

export function AuthProvider({ children }) {
  const [session, setSession] = useState(null)
  const [restoring, setRestoring] = useState(true)
  const [avatarVersion, setAvatarVersion] = useState(0)
  const [sessionError, setSessionError] = useState('')
  const restoreRequest = useRef(null)
  const revision = useRef(0)
  const renewal = useRef(null)
  const token = session?.accessToken

  useEffect(() => {
    let active = true
    writeRefreshSession(null)
    restoreRequest.current ??= refresh().then(loadSession)
    restoreRequest.current.then((next) => {
      if (active) setSession(next)
    }).catch(() => {}).finally(() => {
      if (active) setRestoring(false)
    })
    return () => { active = false }
  }, [])

  useEffect(() => {
    const expiry = token && expiresAt(token)
    if (!expiry) return
    const currentRevision = revision.current
    let active = true
    let timer
    async function renew() {
      const pending = refresh()
      renewal.current = pending
      try {
        const { accessToken } = await pending
        if (active && revision.current === currentRevision) {
          setSession((current) => current ? { ...current, accessToken } : current)
        }
      } catch (error) {
        if (!active || revision.current !== currentRevision) return
        if (error.status === 401 || error.status === 403) setSession(null)
        else timer = setTimeout(renew, 15000)
      } finally {
        if (renewal.current === pending) renewal.current = null
      }
    }
    timer = setTimeout(renew, Math.max(1000, expiry - Date.now() - 30000))
    return () => { active = false; clearTimeout(timer) }
  }, [token])

  async function signIn(tokens) {
    const next = await loadSession(tokens)
    revision.current += 1
    setSessionError('')
    setSession(next)
  }

  async function reloadProfile(avatarChanged) {
    const profile = await getProfile(session.account.id)
    setSession((current) => current?.account.id === profile.id ? { ...current, profile } : current)
    if (avatarChanged) setAvatarVersion((value) => value + 1)
    return profile
  }

  async function signOut() {
    revision.current += 1
    try {
      await renewal.current?.catch(() => {})
      await logout()
    } catch (error) {
      if (error.status !== 401) {
        setSessionError('Не удалось выйти. Попробуйте ещё раз.')
        return false
      }
    }
    setSessionError('')
    setSession(null)
    return true
  }

  const user = session && {
    ...session.account,
    name: session.profile.name,
    profile: {
      name: session.profile.name,
      bio: session.profile.description,
      photo: session.profile.avatarUrl ? apiUrl(session.profile.avatarUrl) + '?v=' + avatarVersion : null,
    },
    publicProfile: session.profile,
  }

  if (restoring) return <p className="auth-main" role="status">Восстанавливаем вход…</p>

  return (
    <AuthContext.Provider value={{ user, token, signIn, signOut, reloadProfile, sessionError }}>
      {children}
    </AuthContext.Provider>
  )
}
