import { useCallback, useEffect, useState } from 'react';
import { getLabels } from '../services/labelService';

// The user's labels, shared by the sidebar and the note cards
export function useLabels() {
  const [labels, setLabels] = useState([]);

  const reloadLabels = useCallback(async () => {
    try {
      const response = await getLabels();
      setLabels(response.data);
    } catch {
      setLabels([]);
    }
  }, []);

  useEffect(() => {
    reloadLabels();
  }, [reloadLabels]);

  return { labels, reloadLabels };
}
