import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { resetPassword } from '../services/authService';
import { errorMessage } from '../utils/apiClient';
import { validateEmail, validatePassword } from '../utils/validators';

function ResetPasswordPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const [formData, setFormData] = useState({
    email: location.state?.email || '', otp: '', newPassword: '', confirmPassword: ''
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const problem = validateEmail(formData.email)
      || (/^\d{6}$/.test(formData.otp) ? '' : 'OTP must have 6 digits')
      || validatePassword(formData.newPassword)
      || (formData.newPassword === formData.confirmPassword ? '' : 'Passwords do not match');
    if (problem) {
      setError(problem);
      return;
    }
    setError('');
    setLoading(true);
    try {
      const { confirmPassword, ...data } = formData;
      await resetPassword(data);
      navigate('/login', { state: { message: 'Password changed. Sign in with the new password.' } });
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
        <h2>Reset password</h2>
        {location.state?.message && <p className="success">{location.state.message}</p>}
        <label>
          Email
          <input name="email" type="email" value={formData.email} onChange={handleChange} />
        </label>
        <label>
          OTP
          <input name="otp" inputMode="numeric" maxLength={6} value={formData.otp} onChange={handleChange} />
        </label>
        <label>
          New password
          <input name="newPassword" type="password" value={formData.newPassword} onChange={handleChange} />
        </label>
        <label>
          Confirm new password
          <input name="confirmPassword" type="password" value={formData.confirmPassword} onChange={handleChange} />
        </label>
        {error && <p className="error">{error}</p>}
        <button type="submit" className="primary" disabled={loading}>{loading ? 'Saving...' : 'Reset password'}</button>
        <div className="auth-links">
          <Link to="/forgot-password">Send a new OTP</Link>
          <Link to="/login">Back to sign in</Link>
        </div>
      </form>
    </div>
  );
}

export default ResetPasswordPage;
