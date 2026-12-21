import { useState } from 'react';
import { createLabel, deleteLabel, renameLabel } from '../services/labelService';
import { errorMessage } from '../utils/apiClient';

// Create, rename and delete labels
function LabelModal({ labels, onChanged, onClose }) {
  const [newName, setNewName] = useState('');
  const [names, setNames] = useState({});
  const [error, setError] = useState('');

  const call = async (request) => {
    try {
      await request();
      setError('');
      await onChanged();
      return true;
    } catch (err) {
      setError(errorMessage(err));
      return false;
    }
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!newName.trim()) return;
    if (await call(() => createLabel(newName.trim()))) setNewName('');
  };

  const handleRename = (label) => {
    const name = (names[label.id] ?? label.name).trim();
    if (name && name !== label.name) call(() => renameLabel(label.id, name));
  };

  const handleDelete = (label) => {
    if (window.confirm(`Delete the label "${label.name}"? Notes keep their text.`)) {
      call(() => deleteLabel(label.id));
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal label-modal" onClick={(e) => e.stopPropagation()}>
        <h3>Edit labels</h3>
        <form onSubmit={handleCreate} className="label-row">
          <input value={newName} onChange={(e) => setNewName(e.target.value)} placeholder="Create new label" maxLength={50} />
          <button type="submit" className="text-button strong">Add</button>
        </form>
        {labels.map((label) => (
          <div key={label.id} className="label-row">
            <input
              value={names[label.id] ?? label.name}
              onChange={(e) => setNames((prev) => ({ ...prev, [label.id]: e.target.value }))}
              onBlur={() => handleRename(label)}
              onKeyDown={(e) => e.key === 'Enter' && e.currentTarget.blur()}
              maxLength={50}
              aria-label={`Rename ${label.name}`}
            />
            <button type="button" className="text-button danger" onClick={() => handleDelete(label)}>Delete</button>
          </div>
        ))}
        {error && <p className="error">{error}</p>}
        <div className="modal-footer">
          <button type="button" className="text-button strong" onClick={onClose}>Done</button>
        </div>
      </div>
    </div>
  );
}

export default LabelModal;
