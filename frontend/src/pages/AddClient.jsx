import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { clientService } from '../services/clientService'
import './FormPages.css'

const AddClient = () => {
  const { hasRole } = useAuth()
  const [formData, setFormData] = useState({
    nom: '',
    prenom: '',
    numeroIdentite: '',
    dateAnniversaire: '',
    adresseMail: '',
    adressePostale: '',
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
      const response = await clientService.createClient(formData)
      if (response.success) {
        setSuccess('Client créé avec succès! Un email avec les identifiants a été envoyé au client.')
        setFormData({
          nom: '',
          prenom: '',
          numeroIdentite: '',
          dateAnniversaire: '',
          adresseMail: '',
          adressePostale: '',
        })
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors de la création du client')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="form-container">
      <div className="form-card">
        <h2>Ajouter un nouveau client</h2>
        
        {error && <div className="alert alert-error">{error}</div>}
        {success && <div className="alert alert-success">{success}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Nom *</label>
            <input
              type="text"
              name="nom"
              value={formData.nom}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label>Prénom *</label>
            <input
              type="text"
              name="prenom"
              value={formData.prenom}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label>Numéro d'identité *</label>
            <input
              type="text"
              name="numeroIdentite"
              value={formData.numeroIdentite}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label>Date d'anniversaire *</label>
            <input
              type="date"
              name="dateAnniversaire"
              value={formData.dateAnniversaire}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label>Adresse mail *</label>
            <input
              type="email"
              name="adresseMail"
              value={formData.adresseMail}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label>Adresse postale *</label>
            <textarea
              name="adressePostale"
              value={formData.adressePostale}
              onChange={handleChange}
              required
              rows="3"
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

export default AddClient

