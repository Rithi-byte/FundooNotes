import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import Navbar from './Navbar';
import Sidebar from './Sidebar';
import LabelModal from './LabelModal';
import { useLabels } from '../hooks/useLabels';

// Navbar on top, sidebar on the left, the current page on the right
function Layout() {
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const { labels, reloadLabels } = useLabels();
  const [editingLabels, setEditingLabels] = useState(false);

  return (
    <div className="app">
      <Navbar onMenu={() => setSidebarOpen((open) => !open)} />
      <div className="app-body">
        <Sidebar open={sidebarOpen} labels={labels} onEditLabels={() => setEditingLabels(true)} />
        <main className="content">
          {/* Pages read the labels with useOutletContext() */}
          <Outlet context={{ labels, reloadLabels }} />
        </main>
      </div>
      {editingLabels && (
        <LabelModal labels={labels} onChanged={reloadLabels} onClose={() => setEditingLabels(false)} />
      )}
    </div>
  );
}

export default Layout;
