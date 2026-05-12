import request from '@/utils/request'

export const orderApi = {
  create: (data) => request.post('/order/create', data),
  list: (params) => request.get('/order/list', { params }),
  detail: (id) => request.get(`/order/${id}`),
  pay: (id, payType) => request.put(`/order/${id}/pay`, null, { params: { payType } }),
  cancel: (id) => request.put(`/order/${id}/cancel`),
  refund: (id) => request.put(`/order/${id}/refund`),
  accept: (id) => request.put(`/order/${id}/accept`)
}
