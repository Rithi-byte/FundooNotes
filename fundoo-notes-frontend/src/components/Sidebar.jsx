import { NavLink } from 'react-router-dom';

// Links to the note pages; the active page is highlighted
function Sidebar({ open, labels, onEditLabels }) {
  const link = ({ isActive }) => (isActive ? 'side-link active' : 'side-link');

  return (
    <nav className={open ? 'sidebar' : 'sidebar closed'}>
      <NavLink to="/dashboard" className={link}>&#128161; <span>Notes</span></NavLink>
      <NavLink to="/reminders" className={link}>&#128276; <span>Reminders</span></NavLink>
      {labels.map((label) => (
        <NavLink key={label.id} to={`/labels/${label.id}`} className={link}>&#127991; <span>{label.name}</span></NavLink>
      ))}
      <button type="button" className="side-link" onClick={onEditLabels}>&#9998; <span>Edit labels</span></button>
      <NavLink to="/archive" className={link}>&#128230; <span>Archive</span></NavLink>
      <NavLink to="/trash" className={link}>&#128465; <span>Trash</span></NavLink>
    </nav>
  );
}

export default Sidebar;
