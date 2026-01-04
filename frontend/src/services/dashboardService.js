import api from './api'

export const dashboardService = {
  getDashboard: async (rib = null) => {
    const url = rib ? `/dashboard?rib=${rib}` : '/dashboard'
    const response = await api.get(url)
    return response.data
  },

  getOperations: async (rib, page = 0, size = 10) => {
    const response = await api.get(
      `/dashboard/operations?rib=${rib}&page=${page}&size=${size}`
    )
    return response.data
  },
}

