import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { forgotPassword } from '../services/authService';
import { errorMessage } from '../utils/apiClient';
import { validateEmail } from '../utils/validators';

function ForgotPasswordPage() {
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const emailError = validateEmail(email);
    if (emailError) {
      setError(emailError);
      return;
    }
    setError('');
    setLoading(true);
    try {
      await forgotPassword(email.trim());
      navigate('/reset-password', { state: { email: email.trim(), message: 'A 6 digit OTP was sent to your email.' } });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="center-page">
      <form className="auth-card" onSubmit={handleSubmit} noValidate>
        <h1 className="brand">Fundoo Notes</h1>
        <h2>Forgot password</h2>
        <p className="hint">Enter your email and we will send you an OTP.</p>
        <label>
          Email
          <input name="email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        </label>
        {error && <p className="error">{error}</p>}
        <button type="submit" className="primary" disabled={loading}>{loading ? 'Sending...' : 'Send OTP'}</button>
        <div className="auth-links">
          <Link to="/login">Back to sign in</Link>
        </div>
      </form>
    </div>
  );
}

export default ForgotPasswordPage;
