import apiClient from '../utils/apiClient';

/*
Add search and filter behavior, labels and reminders.
*/
export const getLabels = () => apiClient.get('/api/labels');

export const createLabel = (name) => apiClient.post('/api/labels', { name });

export const renameLabel = (labelId, name) => apiClient.put(`/api/labels/${labelId}`, { name });

export const deleteLabel = (labelId) => apiClient.delete(`/api/labels/${labelId}`);

export const getNotesByLabel = (labelId) => apiClient.get(`/api/labels/${labelId}/notes`);
