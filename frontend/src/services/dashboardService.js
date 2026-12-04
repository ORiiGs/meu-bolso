import api from './api';

// month no formato "AAAA-MM"
export async function getDashboard(month) {
  const response = await api.get('/dashboard', { params: { month } });
  return response.data;
}
