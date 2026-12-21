import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { loginUser } from '../services/authService';
import { errorMessage } from '../utils/apiClient';
import { saveAuth } from '../utils/token';
import { validateEmail } from '../utils/validators';

function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const [formData, setFormData] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  // One handler for every input, using the input's name
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const emailError = validateEmail(formData.email);
    if (emailError || !formData.password) {
      setError(emailError || 'Password is required');
      return;
    }
    setError('');
    setLoading(true);
    try {
      const response = await loginUser(formData);
      const { token, firstName, email } = response.data;
      saveAuth(token, firstName, email);
      navigate('/dashboard', { replace: true });
    } catch (err) {
      setError(errorMessage(err, 'Invalid credentials'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="center-page">
      <form className="auth-card" onSubmit={handleSubmit} noValidate>
        <h1 className="brand">Fundoo Notes</h1>
        <h2>Sign in</h2>
        {location.state?.message && <p className="success">{location.state.message}</p>}
        <label>
          Email
          <input name="email" type="email" value={formData.email} onChange={handleChange} autoComplete="email" />
        </label>
        <label>
          Password
          <input name="password" type="password" value={formData.password} onChange={handleChange} autoComplete="current-password" />
        </label>
        {error && <p className="error">{error}</p>}
        <button type="submit" className="primary" disabled={loading}>{loading ? 'Signing in...' : 'Sign in'}</button>
        <div className="auth-links">
          <Link to="/register">Create account</Link>
          <Link to="/forgot-password">Forgot password?</Link>
        </div>
      </form>
    </div>
  );
}

export default LoginPage;
