import { useState } from 'react';
import LabelPicker from './LabelPicker';
import ReminderPicker from './ReminderPicker';

/*
NoteCard only shows the note and calls the functions it is given;
the page that uses it does the API calls and refreshes the list.
*/
function NoteCard({ note, mode, labels, actions }) {
  const [panel, setPanel] = useState('');
  const togglePanel = (name) => setPanel((open) => (open === name ? '' : name));
  const inTrash = mode === 'trash';

  return (
    <article className="note-card" style={{ background: note.color || '#ffffff' }}>
      <div className="note-body" onClick={() => !inTrash && actions.onEdit(note)} title={inTrash ? '' : 'Click to edit'}>
        <h3>{note.title}</h3>
        {note.description && <p>{note.description}</p>}
      </div>
      <div className="chips">
        {note.reminder && (
          <span className="chip" title="Reminder">
            &#128276; {new Date(note.reminder).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })}
            {!inTrash && <button type="button" onClick={() => actions.onRemoveReminder(note.id)} aria-label="Remove reminder">&times;</button>}
          </span>
        )}
        {note.labels?.map((label) => (
          <span key={label.id} className="chip">
            {label.name}
            {!inTrash && <button type="button" onClick={() => actions.onToggleLabel(note, label.id)} aria-label={`Remove label ${label.name}`}>&times;</button>}
          </span>
        ))}
      </div>
      <div className="note-actions">
        {inTrash ? (
          <>
            <button type="button" onClick={() => actions.onRestore(note.id)}>Restore</button>
            <button type="button" className="danger" onClick={() => actions.onDeleteForever(note.id)}>Delete forever</button>
          </>
        ) : (
          <>
            <button type="button" onClick={() => actions.onPin(note.id)}>{note.pinned ? 'Unpin' : 'Pin'}</button>
            <button type="button" onClick={() => togglePanel('reminder')}>Remind</button>
            <button type="button" onClick={() => togglePanel('labels')}>Labels</button>
            <button type="button" onClick={() => actions.onArchive(note.id)}>{note.archived ? 'Unarchive' : 'Archive'}</button>
            <button type="button" onClick={() => actions.onTrash(note.id)}>Trash</button>
          </>
        )}
      </div>
      {panel === 'reminder' && (
        <ReminderPicker
          value={note.reminder}
          onSave={async (value) => { if (await actions.onSetReminder(note.id, value)) setPanel(''); }}
          onCancel={() => setPanel('')}
        />
      )}
      {panel === 'labels' && (
        <LabelPicker labels={labels} selected={note.labels || []} onToggle={(labelId) => actions.onToggleLabel(note, labelId)} />
      )}
    </article>
  );
}

export default NoteCard;
