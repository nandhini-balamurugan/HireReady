import React from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './routes/ProtectedRoute';

import LandingPage from './pages/public/LandingPage';
import LoginPage from './pages/public/LoginPage';
import RegisterPage from './pages/public/RegisterPage';

import StudentDashboard from './pages/student/StudentDashboard';
import StudentProfilePage from './pages/student/StudentProfilePage';
import ResumeAnalysisPage from './pages/student/ResumeAnalysisPage';
import StudentJobsPage from './pages/student/StudentJobsPage';
import StudentApplicationsPage from './pages/student/StudentApplicationsPage';
import RecommendationsPage from './pages/student/RecommendationsPage';
import InterviewPrepPage from './pages/student/InterviewPrepPage';

import RecruiterDashboard from './pages/recruiter/RecruiterDashboard';
import CompanyProfilePage from './pages/recruiter/CompanyProfilePage';
import PostJobPage from './pages/recruiter/PostJobPage';
import ManageJobsPage from './pages/recruiter/ManageJobsPage';
import CandidatesPage from './pages/recruiter/CandidatesPage';

import AdminDashboard from './pages/admin/AdminDashboard';
import ManageRecruitersPage from './pages/admin/ManageRecruitersPage';
import ManageStudentsPage from './pages/admin/ManageStudentsPage';
import ManageJobsAdminPage from './pages/admin/ManageJobsAdminPage';
import AdminReportsPage from './pages/admin/AdminReportsPage';

export default function App() {
  return (
    <AuthProvider>
      <Routes>
        {/* Public routes */}
        <Route path="/" element={<LandingPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />

        {/* Student portal */}
        <Route path="/student/dashboard" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentDashboard /></ProtectedRoute>} />
        <Route path="/student/profile" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentProfilePage /></ProtectedRoute>} />
        <Route path="/student/resume" element={<ProtectedRoute allowedRoles={['STUDENT']}><ResumeAnalysisPage /></ProtectedRoute>} />
        <Route path="/student/jobs" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentJobsPage /></ProtectedRoute>} />
        <Route path="/student/applications" element={<ProtectedRoute allowedRoles={['STUDENT']}><StudentApplicationsPage /></ProtectedRoute>} />
        <Route path="/student/recommendations" element={<ProtectedRoute allowedRoles={['STUDENT']}><RecommendationsPage /></ProtectedRoute>} />
        <Route path="/student/interview" element={<ProtectedRoute allowedRoles={['STUDENT']}><InterviewPrepPage /></ProtectedRoute>} />

        {/* Recruiter portal */}
        <Route path="/recruiter/dashboard" element={<ProtectedRoute allowedRoles={['RECRUITER']}><RecruiterDashboard /></ProtectedRoute>} />
        <Route path="/recruiter/profile" element={<ProtectedRoute allowedRoles={['RECRUITER']}><CompanyProfilePage /></ProtectedRoute>} />
        <Route path="/recruiter/jobs" element={<ProtectedRoute allowedRoles={['RECRUITER']}><ManageJobsPage /></ProtectedRoute>} />
        <Route path="/recruiter/jobs/new" element={<ProtectedRoute allowedRoles={['RECRUITER']}><PostJobPage /></ProtectedRoute>} />
        <Route path="/recruiter/candidates" element={<ProtectedRoute allowedRoles={['RECRUITER']}><CandidatesPage /></ProtectedRoute>} />

        {/* Admin portal */}
        <Route path="/admin/dashboard" element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminDashboard /></ProtectedRoute>} />
        <Route path="/admin/recruiters" element={<ProtectedRoute allowedRoles={['ADMIN']}><ManageRecruitersPage /></ProtectedRoute>} />
        <Route path="/admin/students" element={<ProtectedRoute allowedRoles={['ADMIN']}><ManageStudentsPage /></ProtectedRoute>} />
        <Route path="/admin/jobs" element={<ProtectedRoute allowedRoles={['ADMIN']}><ManageJobsAdminPage /></ProtectedRoute>} />
        <Route path="/admin/reports" element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminReportsPage /></ProtectedRoute>} />

        {/* Fallback */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AuthProvider>
  );
}
