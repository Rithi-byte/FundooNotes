// The login token and the user's name are kept in localStorage
const TOKEN_KEY = 'token';
const NAME_KEY = 'firstName';
const EMAIL_KEY = 'email';

export const saveAuth = (token, firstName, email) => {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(NAME_KEY, firstName || '');
  localStorage.setItem(EMAIL_KEY, email || '');
};

export const getToken = () => localStorage.getItem(TOKEN_KEY);

export const getUser = () => ({
  firstName: localStorage.getItem(NAME_KEY) || '',
  email: localStorage.getItem(EMAIL_KEY) || ''
});

export const clearAuth = () => {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(NAME_KEY);
  localStorage.removeItem(EMAIL_KEY);
};

export const isLoggedIn = () => Boolean(getToken());
