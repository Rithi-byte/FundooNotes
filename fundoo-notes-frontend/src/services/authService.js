import apiClient from '../utils/apiClient';

/*
Build RegisterPage and LoginPage with controlled forms.
Integrate authentication endpoints and token storage.
Configure routing and protected routes.
*/
export const registerUser = (data) => apiClient.post('/api/users/register', data);

export const loginUser = (data) => apiClient.post('/api/users/login', data);

export const getProfile = () => apiClient.get('/api/users/profile');

export const forgotPassword = (email) => apiClient.post('/api/users/forgot-password', { email });

export const resetPassword = (data) => apiClient.post('/api/users/reset-password', data);

export const logoutUser = () => apiClient.post('/api/users/logout');
