import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

api.interceptors.response.use(
  response => response.data,
  error => {
    console.error('API Error:', error)
    return Promise.reject(error)
  }
)

export const projectApi = {
  create: (data) => api.post('/projects', data),
  getById: (id) => api.get(`/projects/${id}`),
  getAll: () => api.get('/projects'),
  update: (id, data) => api.put(`/projects/${id}`, data),
  delete: (id) => api.delete(`/projects/${id}`),
  startRegistration: (id) => api.post(`/projects/${id}/start-registration`),
  startTender: (id) => api.post(`/projects/${id}/start-tender`),
  startEvaluation: (id) => api.post(`/projects/${id}/start-evaluation`)
}

export const supplierApi = {
  create: (data) => api.post('/suppliers', data),
  getById: (id) => api.get(`/suppliers/${id}`),
  getAll: () => api.get('/suppliers'),
  update: (id, data) => api.put(`/suppliers/${id}`, data),
  delete: (id) => api.delete(`/suppliers/${id}`),
  addToBlacklist: (id, reason) => api.post(`/suppliers/${id}/blacklist`, { reason }),
  removeFromBlacklist: (id) => api.delete(`/suppliers/${id}/blacklist`),
  topup: (id, amount) => api.post(`/suppliers/${id}/topup`, { amount })
}

export const tenderApi = {
  register: (projectId, supplierId) => api.post('/tenders/register', { projectId, supplierId }),
  getById: (id) => api.get(`/tenders/${id}`),
  getByProject: (projectId) => api.get(`/tenders/project/${projectId}`),
  getBySupplier: (supplierId) => api.get(`/tenders/supplier/${supplierId}`),
  submit: (id, tenderFile, quotedPrice) => api.post(`/tenders/${id}/submit`, { tenderFile, quotedPrice }),
  update: (id, tenderFile, quotedPrice) => api.put(`/tenders/${id}/update`, { tenderFile, quotedPrice })
}

export const depositApi = {
  getAll: () => api.get('/deposits'),
  getById: (id) => api.get(`/deposits/${id}`),
  getByProject: (projectId) => api.get(`/deposits/project/${projectId}`),
  getBySupplier: (supplierId) => api.get(`/deposits/supplier/${supplierId}`),
  pay: (id) => api.post(`/deposits/${id}/pay`),
  refund: (id, reason) => api.post(`/deposits/${id}/refund`, { reason }),
  forfeit: (id) => api.post(`/deposits/${id}/forfeit`),
  getOverdue: () => api.get('/deposits/overdue')
}

export const evaluationApi = {
  evaluate: (data) => api.post('/evaluations/evaluate', data),
  getById: (id) => api.get(`/evaluations/${id}`),
  getByProject: (projectId) => api.get(`/evaluations/project/${projectId}`),
  getByTender: (tenderId) => api.get(`/evaluations/tender/${tenderId}`),
  getSortedTenders: (projectId) => api.get(`/evaluations/sorted-tenders/${projectId}`),
  getAverageScore: (tenderId) => api.get(`/evaluations/average-score/${tenderId}`)
}

export const awardApi = {
  award: (projectId) => api.post(`/awards/award/${projectId}`),
  getWinner: (projectId) => api.get(`/awards/winner/${projectId}`)
}

export const contractApi = {
  getAll: () => api.get('/contracts'),
  create: (projectId) => api.post(`/contracts/create/${projectId}`),
  getById: (id) => api.get(`/contracts/${id}`),
  getByProject: (projectId) => api.get(`/contracts/project/${projectId}`),
  getBySupplier: (supplierId) => api.get(`/contracts/supplier/${supplierId}`),
  sign: (id, content) => api.post(`/contracts/${id}/sign`, { content }),
  reject: (id, reason) => api.post(`/contracts/${id}/reject`, { reason }),
  getOverdue: () => api.get('/contracts/overdue')
}

export default api