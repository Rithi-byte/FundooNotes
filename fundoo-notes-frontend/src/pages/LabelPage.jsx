import { useCallback } from 'react';
import { useOutletContext, useParams } from 'react-router-dom';
import NotesView from '../components/NotesView';
import { getNotesByLabel } from '../services/labelService';

// Notes that have the label in the URL, /labels/3
function LabelPage() {
  const { labelId } = useParams();
  const { labels = [] } = useOutletContext() || {};
  const label = labels.find((item) => String(item.id) === labelId);
  // A new function only when the label changes, so the list reloads then
  const load = useCallback(() => getNotesByLabel(labelId), [labelId]);

  return <NotesView key={labelId} title={label ? label.name : 'Label'} load={load} emptyText="No notes with this label yet" />;
}

export default LabelPage;
