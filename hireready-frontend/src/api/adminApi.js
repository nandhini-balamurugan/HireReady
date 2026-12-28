import axiosClient from './axiosClient';

export const adminApi = {
  getDashboard: () => axiosClient.get('/admin/dashboard').then((r) => r.data.data),
  getStudents: () => axiosClient.get('/admin/students').then((r) => r.data.data),
  getRecruiters: (status) =>
    axiosClient.get('/admin/recruiters', { params: status ? { status } : {} }).then((r) => r.data.data),
  updateRecruiterApproval: (recruiterId, approvalStatus) =>
    axiosClient.patch(`/admin/recruiters/${recruiterId}/approval`, { approvalStatus }).then((r) => r.data.data),
  updateUserStatus: (userId, isActive) =>
    axiosClient.patch(`/admin/users/${userId}/status`, { isActive }).then((r) => r.data),
  getJobs: () => axiosClient.get('/admin/jobs').then((r) => r.data.data),
  updateJobStatus: (jobId, status) =>
    axiosClient.patch(`/admin/jobs/${jobId}/status`, { status }).then((r) => r.data.data),
  getApplications: () => axiosClient.get('/admin/applications').then((r) => r.data.data),
  getReportSummary: () => axiosClient.get('/admin/reports/summary').then((r) => r.data.data),
};

export const notificationApi = {
  list: () => axiosClient.get('/notifications').then((r) => r.data.data),
  unreadCount: () => axiosClient.get('/notifications/unread-count').then((r) => r.data.data.unreadCount),
  markRead: (id) => axiosClient.patch(`/notifications/${id}/read`).then((r) => r.data.data),
  markAllRead: () => axiosClient.patch('/notifications/read-all').then((r) => r.data),
};
