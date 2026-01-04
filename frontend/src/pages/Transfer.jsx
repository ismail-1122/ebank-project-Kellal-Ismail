import { useState, useEffect } from 'react'
import { useAuth } from '../context/AuthContext'
import { virementService } from '../services/virementService'
import { dashboardService } from '../services/dashboardService'
import './FormPages.css'

const Transfer = () => {
  const { hasRole } = useAuth()
  const [formData, setFormData] = useState({
    rib: '',
    montant: '',
    ribDestinataire: '',
    motif: '',
  })
  const [comptes, setComptes] = useState([])
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)
  const [loadingComptes, setLoadingComptes] = useState(true)

  useEffect(() => {
    loadComptes()
  }, [])

  const loadComptes = async () => {
    try {
      setLoadingComptes(true)
      const response = await dashboardService.getDashboard()
      if (response.success && response.data) {
        setComptes(response.data.comptes || [])
        if (response.data.rib) {
          setFormData((prev) => ({ ...prev, rib: response.data.rib }))
        }
      }
    } catch (err) {
      console.error('Erreur lors du chargement des comptes:', err)
    } finally {
      setLoadingComptes(false)
    }
  }

  if (!hasRole('CLIENT')) {
    return (
      <div className="error-container">
        <p>Vous n'avez pas le droit d'accéder à cette fonctionnalité. Veuillez contacter votre administrateur.</p>
      </div>
    )
  }

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    })
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setSuccess('')
    setLoading(true)

    try {
      const virementData = {
        montant: parseFloat(formData.montant),
        ribDestinataire: formData.ribDestinataire,
        motif: formData.motif,
      }
      const response = await virementService.effectuerVirement(formData.rib, virementData)
      if (response.success) {
        setSuccess('Virement effectué avec succès!')
        setFormData({
          ...formData,
          montant: '',
          ribDestinataire: '',
          motif: '',
        })
        // Recharger les comptes pour mettre à jour les soldes
        loadComptes()
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors du virement')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="form-container">
      <div className="form-card">
        <h2>Nouveau virement</h2>
        
        {error && <div className="alert alert-error">{error}</div>}
        {success && <div className="alert alert-success">{success}</div>}

        {loadingComptes ? (
          <p>Chargement des comptes...</p>
        ) : (
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>RIB (Compte émetteur) *</label>
              {comptes.length > 1 ? (
                <select
                  name="rib"
                  value={formData.rib}
                  onChange={handleChange}
                  required
                >
                  <option value="">Sélectionner un compte</option>
                  {comptes.map((compte) => (
                    <option key={compte.id} value={compte.rib}>
                      {compte.rib} - Solde: {compte.solde.toFixed(2)} €
                    </option>
                  ))}
                </select>
              ) : (
                <input
                  type="text"
                  name="rib"
                  value={formData.rib}
                  onChange={handleChange}
                  required
                  readOnly
                  style={{ backgroundColor: '#f5f5f5', cursor: 'not-allowed' }}
                />
              )}
            </div>

            <div className="form-group">
              <label>Montant *</label>
              <input
                type="number"
                name="montant"
                value={formData.montant}
                onChange={handleChange}
                required
                min="0.01"
                step="0.01"
                placeholder="0.00"
              />
            </div>

            <div className="form-group">
              <label>RIB destinataire *</label>
              <input
                type="text"
                name="ribDestinataire"
                value={formData.ribDestinataire}
                onChange={handleChange}
                required
                placeholder="FR7630001007941234567890185"
                maxLength="24"
              />
            </div>

            <div className="form-group">
              <label>Motif</label>
              <textarea
                name="motif"
                value={formData.motif}
                onChange={handleChange}
                rows="3"
                placeholder="Raison du virement (optionnel)"
              />
            </div>

            <button type="submit" className="submit-btn" disabled={loading}>
              {loading ? 'Traitement...' : 'Valider'}
            </button>
          </form>
        )}
      </div>
    </div>
  )
}

export default Transfer

