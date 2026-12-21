/*
NoteCard only shows the note and calls the functions it is given;
the page that uses it does the API calls and refreshes the list.
*/
function NoteCard({ note, mode, actions }) {
  const inTrash = mode === 'trash';

  return (
    <article className="note-card" style={{ background: note.color || '#ffffff' }}>
      <div className="note-body" onClick={() => !inTrash && actions.onEdit(note)} title={inTrash ? '' : 'Click to edit'}>
        <h3>{note.title}</h3>
        {note.description && <p>{note.description}</p>}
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
            <button type="button" onClick={() => actions.onArchive(note.id)}>{note.archived ? 'Unarchive' : 'Archive'}</button>
            <button type="button" onClick={() => actions.onTrash(note.id)}>Trash</button>
          </>
        )}
      </div>
    </article>
  );
}

export default NoteCard;
