import { useEffect, useRef, useState } from 'react';
import { useOutletContext } from 'react-router-dom';
import EditNoteModal from './EditNoteModal';
import NoteEditor from './NoteEditor';
import NoteList from './NoteList';
import Toast from './Toast';
import { useNotes } from '../hooks/useNotes';
import { errorMessage } from '../utils/apiClient';
import * as noteService from '../services/noteService';

// Shared by every notes page: loads the list, runs the note actions and refreshes the list after each one.
// mode is "active" (normal notes) or "trash"
function NotesView({ title, load, mode = 'active', showEditor = false, emptyText }) {
  const { notes, loading, error, reload } = useNotes(load);
  const { labels = [], reloadLabels } = useOutletContext() || {};
  const [editing, setEditing] = useState(null);
  const [toast, setToast] = useState({ message: '', error: false });
  const timer = useRef();

  useEffect(() => () => clearTimeout(timer.current), []);

  const show = (message, isError = false) => {
    clearTimeout(timer.current);
    setToast({ message, error: isError });
    timer.current = setTimeout(() => setToast({ message: '', error: false }), 3500);
  };

  // Runs one API call, shows the result and reloads the list. Returns true if it worked
  const run = async (call, successText) => {
    try {
      await call();
      if (successText) show(successText);
      await reload();
      return true;
    } catch (err) {
      show(errorMessage(err), true);
      return false;
    }
  };

  const actions = {
    onEdit: (note) => setEditing(note),
    onPin: (id) => run(() => noteService.pinNote(id)),
    onArchive: (id) => run(() => noteService.archiveNote(id), 'Note archive state changed'),
    onTrash: (id) => run(() => noteService.moveToTrash(id), 'Note moved to trash'),
    onRestore: (id) => run(() => noteService.restoreNote(id), 'Note restored'),
    onDeleteForever: (id) => {
      if (window.confirm('Delete this note forever? This cannot be undone.')) {
        run(() => noteService.deleteForever(id), 'Note deleted forever');
      }
    },
    onSetReminder: (id, value) => run(() => noteService.setReminder(id, value), 'Reminder saved'),
    onRemoveReminder: (id) => run(() => noteService.removeReminder(id), 'Reminder removed'),
    onToggleLabel: (note, labelId) => {
      const has = note.labels?.some((label) => label.id === labelId);
      return run(() => (has ? noteService.removeLabelFromNote(note.id, labelId) : noteService.addLabelToNote(note.id, labelId)));
    },
  };

  const handleCreate = (note) => run(() => noteService.createNote(note), 'Note saved');
  const handleUpdate = (id, note) => run(() => noteService.updateNote(id, note), 'Note updated');

  return (
    <div className="notes-view">
      {title && <h2 className="page-title">{title}</h2>}
      {showEditor && <NoteEditor onSave={handleCreate} />}
      {loading && <p className="empty">Loading...</p>}
      {!loading && error && <p className="error">{error}</p>}
      {!loading && !error && (
        <NoteList notes={notes} mode={mode} labels={labels} actions={actions} emptyText={emptyText} />
      )}
      {editing && <EditNoteModal note={editing} onSave={handleUpdate} onClose={() => setEditing(null)} />}
      <Toast message={toast.message} error={toast.error} onClose={() => setToast({ message: '', error: false })} />
    </div>
  );
}

export default NotesView;
