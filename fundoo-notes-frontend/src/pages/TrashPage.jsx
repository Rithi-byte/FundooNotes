import NotesView from '../components/NotesView';
import { getTrashedNotes } from '../services/noteService';

// Notes in the trash can be restored or deleted forever
function TrashPage() {
  return <NotesView title="Trash" load={getTrashedNotes} mode="trash" emptyText="No notes in the trash" />;
}

export default TrashPage;
