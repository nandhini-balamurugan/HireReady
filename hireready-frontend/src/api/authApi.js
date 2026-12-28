import axiosClient from './axiosClient';

export const authApi = {
  login: (payload) => axiosClient.post('/auth/login', payload).then((r) => r.data),
  registerStudent: (payload) => axiosClient.post('/auth/register/student', payload).then((r) => r.data),
  registerRecruiter: (payload) => axiosClient.post('/auth/register/recruiter', payload).then((r) => r.data),
  me: () => axiosClient.get('/auth/me').then((r) => r.data),
};
