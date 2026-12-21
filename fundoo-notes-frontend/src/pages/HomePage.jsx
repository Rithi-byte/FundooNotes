import { useEffect, useState } from 'react';
import { useAuth } from '../hooks/useAuth';
import { getProfile } from '../services/authService';

// Placeholder page after login; the notes dashboard replaces it in the next step
function HomePage() {
  const { user, logout } = useAuth();
  const [profile, setProfile] = useState(null);

  useEffect(() => {
    getProfile().then((response) => setProfile(response.data)).catch(() => {});
  }, []);

  return (
    <div className="center-page">
      <div className="auth-card">
        <h1 className="brand">Fundoo Notes</h1>
        <h2>Welcome, {user.firstName}</h2>
        <p>You are signed in as {user.email}.</p>
        {profile && <p>Account verified: {profile.verified ? 'yes' : 'not yet'}</p>}
        <button type="button" className="primary" onClick={logout}>Sign out</button>
      </div>
    </div>
  );
}

export default HomePage;
