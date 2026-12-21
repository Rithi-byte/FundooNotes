import NotesView from '../components/NotesView';
import { getArchivedNotes } from '../services/noteService';

/*
Build archive, trash, reminder, and label pages.
*/
function ArchivePage() {
  return <NotesView title="Archive" load={getArchivedNotes} emptyText="Your archived notes appear here" />;
}

export default ArchivePage;
