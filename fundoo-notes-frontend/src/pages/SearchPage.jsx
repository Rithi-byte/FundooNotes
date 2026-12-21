import { useCallback } from 'react';
import { useSearchParams } from 'react-router-dom';
import NotesView from '../components/NotesView';
import { searchNotes } from '../services/noteService';

// Results for /search?q=keyword
function SearchPage() {
  const [params] = useSearchParams();
  const keyword = params.get('q') || '';
  const load = useCallback(() => searchNotes(keyword), [keyword]);

  return (
    <NotesView key={keyword} title={`Results for "${keyword}"`} load={load} emptyText="No matching notes" />
  );
}

export default SearchPage;
