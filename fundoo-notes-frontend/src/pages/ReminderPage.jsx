import NotesView from '../components/NotesView';
import { getReminderNotes } from '../services/noteService';

// Notes with a reminder, the soonest first
function ReminderPage() {
  return <NotesView title="Reminders" load={getReminderNotes} emptyText="Notes with upcoming reminders appear here" />;
}

export default ReminderPage;
