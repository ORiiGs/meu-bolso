import { NavLink, useNavigate } from 'react-router';

import { clearAuthData, getAuthUser } from '../../services/authStorage';

import './AppSideBar.css';

const menuItems = [
  { to: '/dashboard', label: 'Dashboard', icon: '◧' },
  { to: '/transactions', label: 'Lançamentos', icon: '⇅' },
  { to: '/categories', label: 'Categorias', icon: '◉' },
  { to: '/profile', label: 'Perfil', icon: '☺' },
];

function AppSideBar() {
  const navigate = useNavigate();
  const user = getAuthUser();

  function handleLogout() {
    clearAuthData();
    navigate('/login');
  }

  return (
    <aside className="sidebar">
      <div className="sidebar__brand">
        <span className="sidebar__logo">R$</span>
        <strong>Meu Bolso</strong>
      </div>

      <nav className="sidebar__nav">
        {menuItems.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            className={({ isActive }) => `sidebar__link${isActive ? ' sidebar__link--active' : ''}`}
          >
            <span aria-hidden="true">{item.icon}</span>
            {item.label}
          </NavLink>
        ))}
      </nav>

      <div className="sidebar__footer">
        <div className="sidebar__user">
          <span className="sidebar__avatar">{user?.name?.charAt(0).toUpperCase() || '?'}</span>
          <div>
            <strong>{user?.name}</strong>
            <small>{user?.email}</small>
          </div>
        </div>

        <button type="button" className="button button--ghost button--small" onClick={handleLogout}>
          Sair
        </button>
      </div>
    </aside>
  );
}

export default AppSideBar;
