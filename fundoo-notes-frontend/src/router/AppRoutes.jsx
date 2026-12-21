import { Navigate, Route, Routes } from 'react-router-dom';
import WelcomePage from '../pages/WelcomePage';

// Which page is shown for which URL
function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<WelcomePage />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default AppRoutes;
