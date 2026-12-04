import { Navigate } from 'react-router';

import { getAuthToken } from '../../services/authStorage';

function ProtectedRoute({ children }) {
  if (!getAuthToken()) {
    return <Navigate to="/login" replace />;
  }

  return children;
}

export default ProtectedRoute;
