import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { compteService } from '../services/compteService'
import './FormPages.css'

const CreateAccount = () => {
  const { hasRole } = useAuth()
  const [formData, setFormData] = useState({
    rib: '',
    numeroIdentite: '',
  })
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)

  if (!hasRole('AGENT_GUICHET')) {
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
      const response = await compteService.createCompte(formData)
      if (response.success) {
        setSuccess('Compte créé avec succès!')
        setFormData({
          rib: '',
          numeroIdentite: '',
        })
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors de la création du compte')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="form-container">
      <div className="form-card">
        <h2>Nouveau compte bancaire</h2>
        
        {error && <div className="alert alert-error">{error}</div>}
        {success && <div className="alert alert-success">{success}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>RIB (IBAN) *</label>
            <input
              type="text"
              name="rib"
              value={formData.rib}
              onChange={handleChange}
              required
              placeholder="FR7630001007941234567890185"
              maxLength="24"
            />
            <small>Format IBAN: 24 caractères (ex: FR7630001007941234567890185)</small>
          </div>

          <div className="form-group">
            <label>Numéro d'identité du client *</label>
            <input
              type="text"
              name="numeroIdentite"
              value={formData.numeroIdentite}
              onChange={handleChange}
              required
            />
          </div>

          <button type="submit" className="submit-btn" disabled={loading}>
            {loading ? 'Création...' : 'Créer'}
          </button>
        </form>
      </div>
    </div>
  )
}

export default CreateAccount

