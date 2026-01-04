import api from './api'

export const virementService = {
  effectuerVirement: async (rib, virementData) => {
    const response = await api.post(`/virements?rib=${rib}`, virementData)
    return response.data
  },
}

