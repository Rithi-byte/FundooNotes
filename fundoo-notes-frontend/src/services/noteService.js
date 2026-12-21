import apiClient from '../utils/apiClient';

/*
Build the dashboard shell with navbar, sidebar, and note list area.
Add note creation form and fetch active notes from the backend.
Implement note actions such as pin, archive, and trash.
*/
export const getAllNotes = () => apiClient.get('/api/notes');

export const createNote = (note) => apiClient.post('/api/notes', note);

export const updateNote = (noteId, note) => apiClient.put(`/api/notes/${noteId}`, note);

export const pinNote = (noteId) => apiClient.patch(`/api/notes/${noteId}/pin`);

export const archiveNote = (noteId) => apiClient.patch(`/api/notes/${noteId}/archive`);

export const moveToTrash = (noteId) => apiClient.patch(`/api/notes/${noteId}/trash`);

export const getArchivedNotes = () => apiClient.get('/api/notes/archived');

export const getTrashedNotes = () => apiClient.get('/api/notes/trash');

export const restoreNote = (noteId) => apiClient.patch(`/api/notes/${noteId}/restore`);

export const deleteForever = (noteId) => apiClient.delete(`/api/notes/${noteId}`);
