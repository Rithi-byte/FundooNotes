import NotesView from '../components/NotesView';
import { getAllNotes } from '../services/noteService';

// Main page: notes that are not archived and not in the trash
function DashboardPage() {
  return (
    <NotesView load={getAllNotes} showEditor emptyText="Notes you add appear here" />
  );
}

export default DashboardPage;
