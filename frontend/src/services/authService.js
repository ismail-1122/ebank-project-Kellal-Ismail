import api from './api'

export const authService = {
  login: async (login, password) => {
    const response = await api.post('/auth/login', { login, password })
    return response.data
  },

  changePassword: async (oldPassword, newPassword) => {
    const response = await api.post('/auth/change-password', {
      oldPassword,
      newPassword,
    })
    return response.data
  },
}

