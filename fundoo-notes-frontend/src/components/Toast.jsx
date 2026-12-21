// Short message at the bottom of the screen, for example "Note archived"
function Toast({ message, error, onClose }) {
  if (!message) return null;
  return (
    <div className={error ? 'toast toast-error' : 'toast'} role="status">
      {message}
      <button type="button" onClick={onClose} aria-label="Close">&times;</button>
    </div>
  );
}

export default Toast;
