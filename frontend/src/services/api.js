const baseUrl = (import.meta.env.VITE_API_URL || '').replace(/\/+$/, '').replace(/\/api$/, '')

export const apiUrl = (path) => baseUrl + path

export async function request(path, { method = 'GET', payload, token, signal, responseType } = {}) {
  const headers = {}
  const multipart = payload instanceof FormData
  if (payload !== undefined && !multipart) headers['Content-Type'] = 'application/json'
  if (token) headers.Authorization = 'Bearer ' + token

  let response
  try {
    response = await fetch(apiUrl('/api' + path), {
      method, headers, signal, credentials: 'include',
      body: multipart ? payload : JSON.stringify(payload),
    })
  } catch (error) {
    if (signal?.aborted) throw error
    throw new Error('Не удалось подключиться к серверу. Попробуйте ещё раз.', { cause: error })
  }

  const json = response.headers.get('content-type')?.includes('json')
  if (!response.ok) {
    const body = json ? await response.json().catch(() => null) : await response.text()
    const errors = Array.isArray(body?.errors) ? body.errors : []
    const message = errors[0]?.message || body?.message || body?.detail || (typeof body === 'string' ? body : '')
    const error = new Error(response.status < 500 && message ? message : 'Не удалось выполнить запрос. Попробуйте ещё раз.')
    error.status = response.status
    error.errors = errors
    throw error
  }

  if (response.status === 204) return null
  if (responseType === 'blob') return response.blob()
  return json ? response.json() : response.text()
}

export const get = (path, signal) => request(path, { signal })
export const post = (path, payload) => request(path, { method: 'POST', payload })

export function formErrors(error, names) {
  const fields = Object.fromEntries((error.errors ?? [])
    .filter(({ field }) => names.includes(field))
    .map(({ field, message }) => [field, message]))
  const general = (error.errors ?? []).find(({ field }) => !names.includes(field))
  if (general || !Object.keys(fields).length) fields.server = general?.message ?? error.message
  return fields
}
