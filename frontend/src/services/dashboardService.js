import api from './api';

export async function getDashboard(month) {
  const response = await api.get('/dashboard', { params: { month } });
  return response.data;
}
