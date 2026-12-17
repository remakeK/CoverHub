import { post, request } from './api'

export const register = (data) => post('/auth/register', data)
export const login = (data) => post('/auth/login', data)
export const refresh = () => post('/auth/refresh')
export const logout = () => post('/auth/logout')
export const getAccount = (token) => request('/auth/me', { token })
