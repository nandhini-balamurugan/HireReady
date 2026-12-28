import axiosClient from './axiosClient';

export const studentApi = {
  getDashboard: () => axiosClient.get('/student/dashboard').then((r) => r.data.data),
  getProfile: () => axiosClient.get('/student/profile').then((r) => r.data.data),
  updateProfile: (payload) => axiosClient.put('/student/profile', payload).then((r) => r.data.data),
  uploadResume: (file) => {
    const form = new FormData();
    form.append('file', file);
    return axiosClient
      .post('/student/resumes', form, { headers: { 'Content-Type': 'multipart/form-data' } })
      .then((r) => r.data.data);
  },
  getResumes: () => axiosClient.get('/student/resumes').then((r) => r.data.data),
  downloadResume: (id, filename = 'resume.pdf') =>
    axiosClient.get(`/student/resumes/${id}/download`, { responseType: 'blob' }).then((res) => {
      const url = window.URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      a.click();
      window.URL.revokeObjectURL(url);
    }),
  getRankedJobs: () => axiosClient.get('/student/matching/jobs').then((r) => r.data.data),
  getJobMatch: (jobId) => axiosClient.get(`/student/matching/jobs/${jobId}`).then((r) => r.data.data),
  generateJobRecommendations: (jobId) =>
    axiosClient.post(`/student/matching/jobs/${jobId}/generate-recommendations`).then((r) => r.data),
  applyToJob: (jobId) => axiosClient.post(`/student/jobs/${jobId}/apply`).then((r) => r.data.data),
  getApplications: () => axiosClient.get('/student/applications').then((r) => r.data.data),
  getRecommendations: () => axiosClient.get('/student/recommendations').then((r) => r.data.data),
  updateRecommendationStatus: (id, status) =>
    axiosClient.patch(`/student/recommendations/${id}/status`, { status }).then((r) => r.data.data),
  getInterviewQuestions: (params) =>
    axiosClient.get('/student/interview/questions', { params }).then((r) => r.data.data),
  generateInterviewQuestions: (payload) =>
    axiosClient.post('/student/interview/generate', payload).then((r) => r.data.data),
  submitInterviewAttempt: (payload) =>
    axiosClient.post('/student/interview/attempt', payload).then((r) => r.data.data),
  getInterviewHistory: () => axiosClient.get('/student/interview/history').then((r) => r.data.data),
  getInterviewStats: () => axiosClient.get('/student/interview/stats').then((r) => r.data.data),
};
