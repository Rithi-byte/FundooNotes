// Tick a label to put it on the note, untick to take it off
function LabelPicker({ labels, selected, onToggle }) {
  if (!labels.length) {
    return <div className="card-panel"><span className="hint">No labels yet. Use "Edit labels" in the menu.</span></div>;
  }
  return (
    <div className="card-panel">
      {labels.map((label) => (
        <label key={label.id} className="check">
          <input
            type="checkbox"
            checked={selected.some((item) => item.id === label.id)}
            onChange={() => onToggle(label.id)}
          />
          {label.name}
        </label>
      ))}
    </div>
  );
}

export default LabelPicker;
