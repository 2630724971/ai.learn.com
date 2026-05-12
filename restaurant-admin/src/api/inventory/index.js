import request from '@/utils/request'

export const inventoryApi = {
  list: (params) => request.get('/inventory/list', { params }),
  add: (data) => request.post('/inventory', data),
  update: (id, data) => request.put(`/inventory/${id}`, data),
  purchase: (data) => request.post('/inventory/purchase', data),
  consume: (data) => request.post('/inventory/consume', data),
  warning: () => request.get('/inventory/warning')
}
