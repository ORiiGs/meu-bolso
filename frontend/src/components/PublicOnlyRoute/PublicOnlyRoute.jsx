import { Navigate } from 'react-router';

import { getAuthToken } from '../../services/authStorage';

// Login e cadastro: quem já está logado vai direto para o dashboard.
function PublicOnlyRoute({ children }) {
  if (getAuthToken()) {
    return <Navigate to="/dashboard" replace />;
  }

  return children;
}

export default PublicOnlyRoute;
