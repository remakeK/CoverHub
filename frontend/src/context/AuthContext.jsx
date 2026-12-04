import { useEffect, useRef, useState } from 'react'
import { AuthContext } from './authSession'
import { logout, refresh } from '../services/authService'
import { readAccountName } from '../utils/accountName'
import { readProfile, writeProfile } from '../utils/profileStorage'
import { readRefreshSession, writeRefreshSession } from '../utils/sessionStorage'

function createSession(tokens, email) {
  writeRefreshSession(tokens.refreshToken ? { email, refreshToken: tokens.refreshToken } : null)
  return { tokens, user: { email, name: readAccountName(email), profile: readProfile(email) } }
}

export function AuthProvider({ children }) {
  const [session, setSession] = useState(null)
  const [savedSession] = useState(readRefreshSession)
  const [restoring, setRestoring] = useState(Boolean(savedSession))
  const restoreRequest = useRef(null)

  useEffect(() => {
    if (!savedSession) return
    let active = true
    // A refresh rotates the token, so StrictMode must reuse the in-flight request.
    restoreRequest.current ??= refresh(savedSession.refreshToken)
    restoreRequest.current
      .then((tokens) => {
        if (!active) return
        if (tokens?.accessToken && tokens.refreshToken) {
          setSession(createSession(tokens, savedSession.email))
        } else {
          writeRefreshSession(null)
        }
      })
      .catch((error) => {
        if (active && (error.status === 401 || error.status === 403)) writeRefreshSession(null)
      })
      .finally(() => {
        if (active) setRestoring(false)
      })
    return () => { active = false }
  }, [savedSession])

  function signIn(tokens, email) {
    setSession(createSession(tokens, email))
  }

  function saveProfile(profile) {
    writeProfile(session.user.email, profile)
    setSession({ ...session, user: { ...session.user, profile } })
  }

  async function signOut() {
    const refreshToken = session?.tokens.refreshToken
    writeRefreshSession(null)
    setSession(null)
    if (refreshToken) {
      try {
        await logout(refreshToken)
      } catch {
        // The local session has already been cleared.
      }
    }
  }

  if (restoring) return <p className="auth-main" role="status">Восстанавливаем вход…</p>

  return (
    <AuthContext.Provider value={{ user: session?.user ?? null, signIn, signOut, saveProfile }}>
      {children}
    </AuthContext.Provider>
  )
}
