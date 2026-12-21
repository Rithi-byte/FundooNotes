import { useState } from 'react';

// "2027-01-15T09:30" style text for the datetime-local input
const toInputValue = (date) => {
  const pad = (n) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
};

function ReminderPicker({ value, onSave, onCancel }) {
  const tomorrow = new Date(Date.now() + 24 * 60 * 60 * 1000);
  tomorrow.setHours(9, 0, 0, 0);
  const [when, setWhen] = useState(value ? value.slice(0, 16) : toInputValue(tomorrow));
  const [error, setError] = useState('');

  const save = () => {
    if (!when || new Date(when) <= new Date()) {
      setError('Pick a time in the future');
      return;
    }
    setError('');
    onSave(when);
  };

  return (
    <div className="card-panel">
      <label>
        Remind me at
        <input type="datetime-local" value={when} min={toInputValue(new Date())} onChange={(e) => setWhen(e.target.value)} />
      </label>
      {error && <span className="field-error">{error}</span>}
      <div>
        <button type="button" className="text-button" onClick={onCancel}>Cancel</button>
        <button type="button" className="text-button strong" onClick={save}>Save</button>
      </div>
    </div>
  );
}

export default ReminderPicker;
