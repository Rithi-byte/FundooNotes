import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { registerUser } from '../services/authService';
import { errorMessage } from '../utils/apiClient';
import { validateRegister } from '../utils/validators';

function RegisterPage() {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({ firstName: '', lastName: '', email: '', password: '', confirmPassword: '' });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const found = validateRegister(formData);
    setErrors(found);
    if (Object.keys(found).length) return;
    setServerError('');
    setLoading(true);
    try {
      const { confirmPassword, ...data } = formData;
      await registerUser(data);
      navigate('/login', { state: { message: 'Account created. A verification link was sent to your email. You can sign in now.' } });
    } catch (err) {
      setServerError(errorMessage(err, 'Registration failed'));
    } finally {
      setLoading(false);
    }
  };

  const field = (name, label, type = 'text') => (
    <label>
      {label}
      <input name={name} type={type} value={formData[name]} onChange={handleChange} />
      {errors[name] && <span className="field-error">{errors[name]}</span>}
    </label>
  );

  return (
    <div className="center-page">
      <form className="auth-card" onSubmit={handleSubmit} noValidate>
        <h1 className="brand">Fundoo Notes</h1>
        <h2>Create your account</h2>
        <div className="row">
          {field('firstName', 'First name')}
          {field('lastName', 'Last name')}
        </div>
        {field('email', 'Email', 'email')}
        {field('password', 'Password', 'password')}
        {field('confirmPassword', 'Confirm password', 'password')}
        {serverError && <p className="error">{serverError}</p>}
        <button type="submit" className="primary" disabled={loading}>{loading ? 'Creating...' : 'Create account'}</button>
        <div className="auth-links">
          <Link to="/login">Sign in instead</Link>
        </div>
      </form>
    </div>
  );
}

export default RegisterPage;
