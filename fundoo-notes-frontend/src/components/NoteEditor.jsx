import { useState } from 'react';
import ColorPicker from './ColorPicker';

const EMPTY = { title: '', description: '', color: '#ffffff' };

// "Take a note..." box. It opens when clicked and saves on Save
function NoteEditor({ onSave }) {
  const [open, setOpen] = useState(false);
  const [note, setNote] = useState(EMPTY);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setNote((prev) => ({ ...prev, [name]: value }));
  };

  const close = () => {
    setOpen(false);
    setNote(EMPTY);
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!note.title.trim()) {
      setError('Title is required');
      return;
    }
    setSaving(true);
    const ok = await onSave({ ...note, title: note.title.trim() });
    setSaving(false);
    if (ok) close();
  };

  if (!open) {
    return (
      <button type="button" className="editor-collapsed" onClick={() => setOpen(true)}>Take a note...</button>
    );
  }

  return (
    <form className="editor" style={{ background: note.color }} onSubmit={handleSubmit}>
      <input name="title" placeholder="Title" value={note.title} onChange={handleChange} autoFocus maxLength={200} />
      <textarea name="description" placeholder="Take a note..." value={note.description} onChange={handleChange} rows={3} maxLength={5000} />
      {error && <p className="error">{error}</p>}
      <div className="editor-bar">
        <ColorPicker value={note.color} onChange={(color) => setNote((prev) => ({ ...prev, color }))} />
        <div>
          <button type="button" className="text-button" onClick={close}>Cancel</button>
          <button type="submit" className="text-button strong" disabled={saving}>Save</button>
        </div>
      </div>
    </form>
  );
}

export default NoteEditor;
