import axiosClient from './axiosClient';

export const recruiterApi = {
  getDashboard: () => axiosClient.get('/recruiter/dashboard').then((r) => r.data.data),
  getProfile: () => axiosClient.get('/recruiter/profile').then((r) => r.data.data),
  updateProfile: (payload) => axiosClient.put('/recruiter/profile', payload).then((r) => r.data.data),
  getSkills: () => axiosClient.get('/skills').then((r) => r.data.data),
  getJobs: () => axiosClient.get('/recruiter/jobs').then((r) => r.data.data),
  createJob: (payload) => axiosClient.post('/recruiter/jobs', payload).then((r) => r.data.data),
  updateJob: (id, payload) => axiosClient.put(`/recruiter/jobs/${id}`, payload).then((r) => r.data.data),
  updateJobStatus: (id, status) =>
    axiosClient.patch(`/recruiter/jobs/${id}/status`, { status }).then((r) => r.data.data),
  getCandidates: (jobId, params) =>
    axiosClient.get(`/recruiter/jobs/${jobId}/candidates`, { params }).then((r) => r.data.data),
  updateApplicationStatus: (appId, payload) =>
    axiosClient.patch(`/recruiter/applications/${appId}/status`, payload).then((r) => r.data.data),
  getStudentProfile: (studentId) =>
    axiosClient.get(`/recruiter/students/${studentId}/profile`).then((r) => r.data.data),
  downloadResume: (resumeId, filename = 'candidate-resume.pdf') =>
    axiosClient.get(`/recruiter/resumes/${resumeId}/download`, { responseType: 'blob' }).then((res) => {
      const url = window.URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      a.click();
      window.URL.revokeObjectURL(url);
    }),
};
