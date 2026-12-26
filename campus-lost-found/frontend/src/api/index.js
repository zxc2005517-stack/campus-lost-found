import http from './http'

export const authApi = {
  login: (data) => http.post('/auth/login', data),
  register: (data) => http.post('/auth/register', data),
  me: () => http.get('/auth/me', { silent: true }),
  updateProfile: (data) => http.put('/auth/profile', data),
  changePassword: (data) => http.put('/auth/password', data)
}

export const itemApi = {
  list: (params) => http.get('/items', { params }),
  my: (params) => http.get('/items/my', { params }),
  detail: (id) => http.get(`/items/${id}`),
  create: (data) => http.post('/items', data),
  update: (id, data) => http.put(`/items/${id}`, data),
  remove: (id) => http.delete(`/items/${id}`),
  updateStatus: (id, status, reason) => http.patch(`/items/${id}/status`, { status, reason })
}

export const categoryApi = {
  list: () => http.get('/categories'),
  create: (data) => http.post('/categories', data),
  update: (id, data) => http.put(`/categories/${id}`, data),
  remove: (id) => http.delete(`/categories/${id}`)
}

export const claimApi = {
  create: (data) => http.post('/claims', data),
  my: () => http.get('/claims/my'),
  forItem: (itemId) => http.get(`/claims/item/${itemId}`),
  adminList: (params) => http.get('/claims/admin', { params }),
  review: (id, data) => http.patch(`/claims/${id}/review`, data),
  act: (id, action, reason) => http.patch('/claims/' + id + '/action', { action, reason }),
  cancel: (id) => http.patch(`/claims/${id}/cancel`)
}

export const announcementApi = {
  active: () => http.get('/announcements'),
  all: () => http.get('/announcements/all'),
  create: (data) => http.post('/announcements', data),
  update: (id, data) => http.put(`/announcements/${id}`, data),
  remove: (id) => http.delete(`/announcements/${id}`)
}

export const statsApi = {
  overview: () => http.get('/statistics/overview')
}

export const userApi = {
  list: (params) => http.get('/users', { params }),
  updateStatus: (id, enabled) => http.patch(`/users/${id}/status`, { enabled }),
  resetPassword: (id) => http.patch(`/users/${id}/reset-password`)
}

export const uploadApi = {
  upload: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return http.post('/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      timeout: 30000
    })
  }
}
