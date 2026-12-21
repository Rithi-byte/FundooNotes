import { useState } from 'react';
import ColorPicker from './ColorPicker';

// Opens when a note is clicked, to change its title, text and colour
function EditNoteModal({ note, onSave, onClose }) {
  const [form, setForm] = useState({
    title: note.title, description: note.description || '', color: note.color || '#ffffff'
  });
  const [error, setError] = useState('');

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.title.trim()) {
      setError('Title is required');
      return;
    }
    const ok = await onSave(note.id, { ...form, title: form.title.trim() });
    if (ok) onClose();
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <form className="modal editor" style={{ background: form.color }} onSubmit={handleSubmit} onClick={(e) => e.stopPropagation()}>
        <input name="title" value={form.title} onChange={handleChange} maxLength={200} aria-label="Title" />
        <textarea name="description" value={form.description} onChange={handleChange} rows={6} maxLength={5000} aria-label="Note text" />
        {error && <p className="error">{error}</p>}
        <div className="editor-bar">
          <ColorPicker value={form.color} onChange={(color) => setForm((prev) => ({ ...prev, color }))} />
          <div>
            <button type="button" className="text-button" onClick={onClose}>Cancel</button>
            <button type="submit" className="text-button strong">Save</button>
          </div>
        </div>
      </form>
    </div>
  );
}

export default EditNoteModal;
