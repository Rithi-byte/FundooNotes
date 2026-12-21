import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';
import './index.css';

/*
Create the React project and clean the default starter files.
Set up folders for pages, components, services, utilities, and routing.
Configure the reusable API client with the backend base URL.
*/
createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>
);
