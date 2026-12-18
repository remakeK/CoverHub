import { get, request } from './api'

export const getProfile = (id, signal) => get('/users/' + id, signal)
export const getProfileCovers = (id, page, signal) =>
  get('/covers/user/' + id + '?size=8&page=' + page, signal)
export const updateProfile = (token, payload) =>
  request('/users/me', { method: 'PATCH', token, payload })

export function uploadAvatar(token, file) {
  const payload = new FormData()
  payload.append('file', file)
  return request('/users/media/avatar', { method: 'PUT', token, payload })
}
