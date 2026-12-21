import { Navigate } from 'react-router-dom';
import { isLoggedIn } from '../utils/token';

// Shows the page only when a token exists, otherwise sends the user to login
function ProtectedRoute({ children }) {
  return isLoggedIn() ? children : <Navigate to="/login" replace />;
}

export default ProtectedRoute;
