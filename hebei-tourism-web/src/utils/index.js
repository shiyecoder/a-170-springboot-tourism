import dayjs from 'dayjs'

export function formatDate(date, fmt = 'YYYY-MM-DD') {
  if (!date) return ''
  return dayjs(date).format(fmt)
}

export function formatDateTime(date) {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

export function formatMoney(val) {
  if (val === undefined || val === null) return '0.00'
  return Number(val).toFixed(2)
}

export const orderStatusMap = {
  'PENDING': { label: '待支付', type: 'warning' },
  'PAID': { label: '已支付', type: 'success' },
  'VERIFIED': { label: '已核销', type: 'primary' },
  'REFUNDED': { label: '已退款', type: 'info' },
  'CANCELLED': { label: '已取消', type: 'info' }
}

export const auditStatusMap = {
  'PENDING': { label: '待审核', type: 'warning' },
  'APPROVED': { label: '已通过', type: 'success' },
  'REJECTED': { label: '已拒绝', type: 'danger' }
}

export const complaintStatusMap = {
  'PENDING': { label: '待处理', type: 'warning' },
  'PROCESSING': { label: '处理中', type: 'primary' },
  'COMPLETED': { label: '已完成', type: 'success' },
  'WITHDRAWN': { label: '已撤诉', type: 'info' }
}

export const businessTypeMap = {
  'SCENIC': '景点',
  'HOTEL': '住宿',
  'RESTAURANT': '餐饮'
}

export const productTypeMap = {
  'TICKET': '门票',
  'ROOM': '房型'
}

export function getImageUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  if (path.startsWith('/api/upload/')) return path
  if (path.startsWith('/upload/')) return '/api' + path
  const normalizedPath = path.startsWith('/') ? path.slice(1) : path
  return '/api/upload/' + normalizedPath
}
