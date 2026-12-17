import { request } from './api'

export const myCovers = (token, signal) => request('/covers/me', { token, signal })
export const createDraft = (token, payload) => request('/covers/draft', { method: 'POST', token, payload })
export const publishCover = (token, id) => request('/covers/' + id + '/publish', { method: 'POST', token })
export const deleteCover = (token, id) => request('/covers/' + id, { method: 'DELETE', token })

const mediaPath = (id, type) => '/covers/media/' + id + '/' + type

export function uploadMedia(token, id, type, file) {
  const payload = new FormData()
  payload.append('file', file)
  return request(mediaPath(id, type), { method: 'POST', token, payload })
}

export const removeMedia = (token, id, type) => request(mediaPath(id, type), { method: 'DELETE', token })
export const processMedia = (token, id, type) => request(mediaPath(id, type) + '/process', { method: 'POST', token })
export const downloadMedia = (token, id, type) => request(mediaPath(id, type) + '/download', { token, responseType: 'blob' })
export const saveYoutube = (token, id, url) =>
  request(mediaPath(id, 'youtube') + '?' + new URLSearchParams({ youtubeUrl: url }), { method: 'PUT', token })
export const addView = (token, id) => request('/covers/' + id, { method: 'POST', token })

export const rateCover = (token, id, rating) => request(
  '/covers/' + id + '/rating' + (rating === null ? '' : '?rating=' + rating),
  { method: rating === null ? 'DELETE' : 'PUT', token },
)

export const listCovers = (token, params, page, signal) =>
  request('/covers?' + params + '&page=' + page, { token, signal })
