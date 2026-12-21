import { useCallback, useEffect, useState } from 'react';
import { errorMessage } from '../utils/apiClient';

// Loads a list of notes with the given service function and keeps loading and error state
export function useNotes(loadFunction) {
  const [notes, setNotes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const reload = useCallback(async () => {
    try {
      const response = await loadFunction();
      setNotes(response.data);
      setError('');
    } catch (err) {
      setError(errorMessage(err, 'Could not load notes'));
    } finally {
      setLoading(false);
    }
  }, [loadFunction]);

  // Runs when the page opens, and again if the load function changes
  useEffect(() => {
    setLoading(true);
    reload();
  }, [reload]);

  return { notes, loading, error, reload };
}
