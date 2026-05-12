import request from '@/utils/request'

export const dishApi = {
  categoryTree: () => request.get('/dish/category/tree'),
  categoryList: () => request.get('/dish/category/list'),
  addCategory: (data) => request.post('/dish/category', data),
  updateCategory: (id, data) => request.put(`/dish/category/${id}`, data),
  deleteCategory: (id) => request.delete(`/dish/category/${id}`),
  list: (params) => request.get('/dish/list', { params }),
  detail: (id) => request.get(`/dish/${id}`),
  add: (data) => request.post('/dish', data),
  update: (id, data) => request.put(`/dish/${id}`, data),
  delete: (id) => request.delete(`/dish/${id}`),
  updateStatus: (id, status) => request.put(`/dish/status/${id}`, null, { params: { status } })
}
