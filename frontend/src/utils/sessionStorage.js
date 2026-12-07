const sessionKey = 'coverhub:refresh-session'

export function readRefreshSession() {
  try {
    const saved = JSON.parse(sessionStorage.getItem(sessionKey))
    return typeof saved?.email === 'string' && typeof saved?.refreshToken === 'string' ? saved : null
  } catch {
    return null
  }
}

export function writeRefreshSession(saved) {
  try {
    if (saved) {
      sessionStorage.setItem(sessionKey, JSON.stringify(saved))
    } else {
      sessionStorage.removeItem(sessionKey)
    }
  } catch {
    // The current session can still work in memory.
  }
}
