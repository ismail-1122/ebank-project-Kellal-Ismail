import { Outlet, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import './Layout.css'

const Layout = () => {
  const { user, logout, hasRole } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const isActive = (path) => location.pathname === path

  return (
    <div className="layout">
      <header className="header">
        <div className="header-content">
          <h1 className="bank-name">Ismail&Saad Bank</h1>
          <nav className="nav">
            {hasRole('AGENT_GUICHET') && (
              <>
                <button
                  className={isActive('/add-client') ? 'nav-btn active' : 'nav-btn'}
                  onClick={() => navigate('/add-client')}
                >
                  Ajouter nouveau client
                </button>
                <button
                  className={isActive('/create-account') ? 'nav-btn active' : 'nav-btn'}
                  onClick={() => navigate('/create-account')}
                >
                  Nouveau compte bancaire
                </button>
              </>
            )}
            {hasRole('CLIENT') && (
              <>
                <button
                  className={isActive('/dashboard') ? 'nav-btn active' : 'nav-btn'}
                  onClick={() => navigate('/dashboard')}
                >
                  Consulter Tableau de bord
                </button>
                <button
                  className={isActive('/transfer') ? 'nav-btn active' : 'nav-btn'}
                  onClick={() => navigate('/transfer')}
                >
                  Nouveau virement
                </button>
              </>
            )}
            <button
              className={isActive('/change-password') ? 'nav-btn active' : 'nav-btn'}
              onClick={() => navigate('/change-password')}
            >
              Changer mot de passe
            </button>
            <button className="nav-btn logout" onClick={handleLogout}>
              Déconnexion
            </button>
          </nav>
        </div>
      </header>
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  )
}

export default Layout

