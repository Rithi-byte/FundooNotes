import { useNavigate } from 'react-router-dom';
import { logoutUser } from '../services/authService';
import { clearAuth, getUser, isLoggedIn } from '../utils/token';

// Who is logged in, and a logout that also blocks the token on the backend
export function useAuth() {
  const navigate = useNavigate();

  const logout = async () => {
    try {
      await logoutUser();
    } catch {
      // Even if the call fails, forget the token here
    }
    clearAuth();
    navigate('/login', { replace: true, state: { message: 'You have logged out' } });
  };

  return { user: getUser(), loggedIn: isLoggedIn(), logout };
}
