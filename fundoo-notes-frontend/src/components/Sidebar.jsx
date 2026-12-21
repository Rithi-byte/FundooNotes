import { NavLink } from 'react-router-dom';

// Links to the note pages; the active page is highlighted
function Sidebar({ open }) {
  const link = ({ isActive }) => (isActive ? 'side-link active' : 'side-link');

  return (
    <nav className={open ? 'sidebar' : 'sidebar closed'}>
      <NavLink to="/dashboard" className={link}>&#128161; <span>Notes</span></NavLink>
    </nav>
  );
}

export default Sidebar;
