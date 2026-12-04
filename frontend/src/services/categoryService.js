import api from './api';

export async function getCategories() {
  const response = await api.get('/categories');
  return response.data;
}

export async function getCategoryById(categoryId) {
  const response = await api.get(`/categories/${categoryId}`);
  return response.data;
}

export async function createCategory(categoryData) {
  const response = await api.post('/categories', categoryData);
  return response.data;
}

export async function updateCategory(categoryId, categoryData) {
  const response = await api.put(`/categories/${categoryId}`, categoryData);
  return response.data;
}

export async function deleteCategory(categoryId) {
  await api.delete(`/categories/${categoryId}`);
}
