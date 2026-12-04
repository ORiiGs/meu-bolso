import { Navigate } from 'react-router';

import { getAuthToken } from '../../services/authStorage';

function PublicOnlyRoute({ children }) {
  if (getAuthToken()) {
    return <Navigate to="/dashboard" replace />;
  }

  return children;
}

export default PublicOnlyRoute;
