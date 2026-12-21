import NoteCard from './NoteCard';

// Pinned notes in their own group on top, like Google Keep
function NoteList({ notes, mode, labels, actions, emptyText }) {
  if (!notes.length) {
    return <p className="empty">{emptyText}</p>;
  }
  const pinned = mode === 'active' ? notes.filter((note) => note.pinned) : [];
  const others = mode === 'active' ? notes.filter((note) => !note.pinned) : notes;
  const card = (note) => <NoteCard key={note.id} note={note} mode={mode} labels={labels} actions={actions} />;

  return (
    <>
      {pinned.length > 0 && (
        <section>
          <h4 className="group-title">Pinned</h4>
          <div className="note-grid">{pinned.map(card)}</div>
        </section>
      )}
      <section>
        {pinned.length > 0 && others.length > 0 && <h4 className="group-title">Others</h4>}
        <div className="note-grid">{others.map(card)}</div>
      </section>
    </>
  );
}

export default NoteList;
