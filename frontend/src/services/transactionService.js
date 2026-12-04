import api from './api';

// month no formato "AAAA-MM", ex.: "2026-12"
export async function getTransactions(month) {
  const response = await api.get('/transactions', { params: { month } });
  return response.data;
}

export async function getTransactionById(transactionId) {
  const response = await api.get(`/transactions/${transactionId}`);
  return response.data;
}

export async function createTransaction(transactionData) {
  const response = await api.post('/transactions', transactionData);
  return response.data;
}

export async function updateTransaction(transactionId, transactionData) {
  const response = await api.put(`/transactions/${transactionId}`, transactionData);
  return response.data;
}

export async function deleteTransaction(transactionId) {
  await api.delete(`/transactions/${transactionId}`);
}
