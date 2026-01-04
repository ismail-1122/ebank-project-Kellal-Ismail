import api from './api'

export const compteService = {
  createCompte: async (compteData) => {
    const response = await api.post('/comptes', compteData)
    return response.data
  },

  getCompteByRib: async (rib) => {
    const response = await api.get(`/comptes/rib/${rib}`)
    return response.data
  },

  getComptesByClientId: async (clientId) => {
    const response = await api.get(`/comptes/client/${clientId}`)
    return response.data
  },
}

