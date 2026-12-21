// First page, only to check that the setup works. Login and notes pages come next
function WelcomePage() {
  return (
    <div className="center-page">
      <div className="auth-card">
        <h1 className="brand">Fundoo Notes</h1>
        <p>React frontend is running. It talks to the backend at {import.meta.env.VITE_API_URL || 'http://localhost:8080'}.</p>
      </div>
    </div>
  );
}

export default WelcomePage;
