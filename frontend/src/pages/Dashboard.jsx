import { useState, useEffect } from 'react'
import { useAuth } from '../context/AuthContext'
import { dashboardService } from '../services/dashboardService'
import './Dashboard.css'

const Dashboard = () => {
  const { hasRole } = useAuth()
  const [dashboard, setDashboard] = useState(null)
  const [selectedRib, setSelectedRib] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [currentPage, setCurrentPage] = useState(0)
  const [operations, setOperations] = useState([])
  const [hasMore, setHasMore] = useState(false)

  useEffect(() => {
    loadDashboard()
  }, [selectedRib])

  const loadDashboard = async () => {
    try {
      setLoading(true)
      setError('')
      const response = await dashboardService.getDashboard(selectedRib || null)
      if (response.success) {
        setDashboard(response.data)
        if (!selectedRib && response.data.rib) {
          setSelectedRib(response.data.rib)
        }
        loadMoreOperations(response.data.rib || selectedRib, 0)
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors du chargement du tableau de bord')
    } finally {
      setLoading(false)
    }
  }

  const loadMoreOperations = async (rib, page) => {
    try {
      const response = await dashboardService.getOperations(rib, page, 10)
      if (response.success) {
        const newOps = response.data.content || []
        if (page === 0) {
          setOperations(newOps)
        } else {
          setOperations([...operations, ...newOps])
        }
        setHasMore(!response.data.last)
        setCurrentPage(page)
      }
    } catch (err) {
      console.error('Erreur lors du chargement des opérations:', err)
    }
  }

  const handleRibChange = (e) => {
    setSelectedRib(e.target.value)
    setCurrentPage(0)
    setOperations([])
  }

  const loadNextPage = () => {
    if (hasMore && !loading) {
      loadMoreOperations(selectedRib, currentPage + 1)
    }
  }

  if (!hasRole('CLIENT')) {
    return (
      <div className="error-container">
        <p>Vous n'avez pas le droit d'accéder à cette fonctionnalité. Veuillez contacter votre administrateur.</p>
      </div>
    )
  }

  if (loading && !dashboard) {
    return <div className="loading">Chargement...</div>
  }

  if (error && !dashboard) {
    return <div className="error-container">{error}</div>
  }

  if (!dashboard) {
    return <div className="error-container">Aucune donnée disponible</div>
  }

  return (
    <div className="dashboard-container">
      <h2>Tableau de bord</h2>

      {dashboard.hasMultipleAccounts && (
        <div className="account-selector">
          <label>Sélectionner un compte:</label>
          <select value={selectedRib} onChange={handleRibChange}>
            {dashboard.comptes.map((compte) => (
              <option key={compte.id} value={compte.rib}>
                {compte.rib} - Solde: {compte.solde.toFixed(2)} €
              </option>
            ))}
          </select>
        </div>
      )}

      <div className="dashboard-info">
        <div className="info-card">
          <h3>RIB</h3>
          <p className="rib-value">{dashboard.rib}</p>
        </div>
        <div className="info-card">
          <h3>Solde</h3>
          <p className="balance-value">{dashboard.solde.toFixed(2)} €</p>
        </div>
      </div>

      <div className="operations-section">
        <h3>Dernières opérations</h3>
        {dashboard.dernieresOperations && dashboard.dernieresOperations.length > 0 ? (
          <>
            <table className="operations-table">
              <thead>
                <tr>
                  <th>Intitulé</th>
                  <th>Type</th>
                  <th>Date</th>
                  <th>Montant</th>
                </tr>
              </thead>
              <tbody>
                {dashboard.dernieresOperations.map((op) => (
                  <tr key={op.id}>
                    <td>{op.intitule}</td>
                    <td>
                      <span className={`badge ${op.typeOperation === 'CREDIT' ? 'credit' : 'debit'}`}>
                        {op.typeOperation}
                      </span>
                    </td>
                    <td>{new Date(op.dateOperation).toLocaleString('fr-FR')}</td>
                    <td className={op.typeOperation === 'CREDIT' ? 'credit-amount' : 'debit-amount'}>
                      {op.typeOperation === 'CREDIT' ? '+' : '-'}{op.montant.toFixed(2)} €
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            {hasMore && (
              <button onClick={loadNextPage} className="load-more-btn">
                Charger plus d'opérations
              </button>
            )}
          </>
        ) : (
          <p className="no-operations">Aucune opération disponible</p>
        )}
      </div>
    </div>
  )
}

export default Dashboard

