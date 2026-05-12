import request from '@/utils/request'

export const reportApi = {
  overview: (period = 'today') => request.get('/report/overview', { params: { period } }),
  revenueTrend: () => request.get('/report/revenue-trend'),
  dishRank: (limit = 10) => request.get('/report/dish-rank', { params: { limit } }),
  memberReport: () => request.get('/report/member')
}
