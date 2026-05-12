import request from '@/utils/request'

export const memberApi = {
  list: (params) => request.get('/member/list', { params }),
  add: (data) => request.post('/member', data),
  update: (id, data) => request.put(`/member/${id}`, data),
  recharge: (data) => request.post('/member/recharge', data),
  pointsRecords: (id) => request.get(`/member/${id}/points`),
  couponList: () => request.get('/member/coupon/list'),
  addCoupon: (data) => request.post('/member/coupon', data),
  updateCoupon: (id, data) => request.put(`/member/coupon/${id}`, data)
}
