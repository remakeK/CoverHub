import { post } from './api'

export const register = (data) => post('/auth/register', data)
export const login = (data) => post('/auth/login', data)
export const refresh = (refreshToken) => post('/auth/refresh', { refreshToken })
export const logout = (refreshToken) => post('/auth/logout', { refreshToken })
