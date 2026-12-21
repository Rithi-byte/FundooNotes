import { useAuth } from '../hooks/useAuth';
import SearchBar from './SearchBar';

function Navbar({ onMenu }) {
  const { user, logout } = useAuth();

  return (
    <header className="navbar">
      <button type="button" className="icon-button" onClick={onMenu} title="Show or hide the menu" aria-label="Menu">&#9776;</button>
      <span className="logo">&#128221;</span>
      <span className="brand">Fundoo Notes</span>
      <SearchBar />
      <span className="user" title={user.email}>{user.firstName}</span>
      <button type="button" className="text-button" onClick={logout}>Sign out</button>
    </header>
  );
}

export default Navbar;
