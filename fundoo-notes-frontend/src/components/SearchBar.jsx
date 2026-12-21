import { useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';

// Typing and pressing Enter opens /search?q=...; the backend does the search
function SearchBar() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [query, setQuery] = useState(params.get('q') || '');

  const handleSubmit = (e) => {
    e.preventDefault();
    const text = query.trim();
    if (text) navigate(`/search?q=${encodeURIComponent(text)}`);
  };

  return (
    <form className="search-bar" onSubmit={handleSubmit} role="search">
      <input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Search notes" aria-label="Search notes" />
      {query && (
        <button type="button" onClick={() => { setQuery(''); navigate('/dashboard'); }} aria-label="Clear search">&times;</button>
      )}
    </form>
  );
}

export default SearchBar;
