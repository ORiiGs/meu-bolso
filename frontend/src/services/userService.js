import api from './api';

export async function getProfile() {
  const response = await api.get('/users/me');
  return response.data;
}

export async function updateName(name) {
  const response = await api.put('/users/me', { name });
  return response.data;
}

export async function updatePassword(passwordData) {
  await api.put('/users/me/password', passwordData);
}
