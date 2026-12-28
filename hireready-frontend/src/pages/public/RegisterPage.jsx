import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Sparkles, AlertCircle, Loader2, GraduationCap, Building2 } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { extractErrorMessage } from '../../api/axiosClient';

export default function RegisterPage() {
  const { registerStudent, registerRecruiter, dashboardPathFor } = useAuth();
  const navigate = useNavigate();
  const [roleTab, setRoleTab] = useState('STUDENT');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    collegeName: '',
    degree: 'B.Tech',
    branch: 'CSE',
    graduationYear: 2026,
    cgpa: '8.0',
    phone: '',
    companyName: '',
    companyWebsite: '',
    industry: '',
    location: '',
    designation: '',
  });

  const update = (k, v) => setForm((f) => ({ ...f, [k]: v }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      let user;
      if (roleTab === 'STUDENT') {
        user = await registerStudent({
          fullName: form.fullName,
          email: form.email,
          password: form.password,
          collegeName: form.collegeName,
          degree: form.degree,
          branch: form.branch,
          graduationYear: Number(form.graduationYear),
          cgpa: form.cgpa ? Number(form.cgpa) : null,
          phone: form.phone,
        });
      } else {
        user = await registerRecruiter({
          fullName: form.fullName,
          email: form.email,
          password: form.password,
          companyName: form.companyName,
          companyWebsite: form.companyWebsite,
          industry: form.industry,
          location: form.location,
          designation: form.designation,
        });
      }
      navigate(dashboardPathFor(user.role), { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err, 'Registration failed'));
    } finally {
      setSubmitting(false);
    }
  };

  const inputCls =
    'w-full px-3.5 py-2 rounded-xl border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500';

  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-4 py-10">
      <div className="w-full max-w-xl bg-white rounded-3xl shadow-sm border border-slate-200 p-8">
        <Link to="/" className="inline-flex items-center gap-2 mb-5">
          <div className="w-9 h-9 rounded-xl bg-indigo-600 flex items-center justify-center">
            <Sparkles className="w-5 h-5 text-white" />
          </div>
          <span className="text-lg font-extrabold text-slate-900">HireReady</span>
        </Link>

        <h1 className="text-2xl font-bold text-slate-900">Create your account</h1>
        <p className="mt-1 text-sm text-slate-500">Choose your portal role to get started.</p>

        <div className="grid grid-cols-2 gap-2 mt-5 p-1 bg-slate-100 rounded-xl">
          <button
            type="button"
            onClick={() => {
              setRoleTab('STUDENT');
              setError('');
            }}
            className={`flex items-center justify-center gap-2 py-2 rounded-lg text-sm font-semibold transition ${
              roleTab === 'STUDENT' ? 'bg-white text-indigo-600 shadow-sm' : 'text-slate-600'
            }`}
          >
            <GraduationCap className="w-4 h-4" />
            Student
          </button>
          <button
            type="button"
            onClick={() => {
              setRoleTab('RECRUITER');
              setError('');
            }}
            className={`flex items-center justify-center gap-2 py-2 rounded-lg text-sm font-semibold transition ${
              roleTab === 'RECRUITER' ? 'bg-white text-indigo-600 shadow-sm' : 'text-slate-600'
            }`}
          >
            <Building2 className="w-4 h-4" />
            Recruiter
          </button>
        </div>

        {error && (
          <div className="mt-4 flex items-start gap-2 rounded-xl bg-rose-50 border border-rose-200 p-3 text-sm text-rose-700">
            <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-5 grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div className="sm:col-span-2">
            <label className="block text-xs font-semibold text-slate-700 mb-1">Full Name</label>
            <input required className={inputCls} value={form.fullName} onChange={(e) => update('fullName', e.target.value)} />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Email</label>
            <input type="email" required className={inputCls} value={form.email} onChange={(e) => update('email', e.target.value)} />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Password (min 8 chars)</label>
            <input type="password" minLength={8} required className={inputCls} value={form.password} onChange={(e) => update('password', e.target.value)} />
          </div>

          {roleTab === 'STUDENT' ? (
            <>
              <div className="sm:col-span-2">
                <label className="block text-xs font-semibold text-slate-700 mb-1">College Name</label>
                <input required className={inputCls} value={form.collegeName} onChange={(e) => update('collegeName', e.target.value)} />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">Degree</label>
                <input required className={inputCls} value={form.degree} onChange={(e) => update('degree', e.target.value)} />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">Branch</label>
                <input required className={inputCls} value={form.branch} onChange={(e) => update('branch', e.target.value)} />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">Graduation Year</label>
                <input type="number" required min={2020} max={2035} className={inputCls} value={form.graduationYear} onChange={(e) => update('graduationYear', e.target.value)} />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">CGPA (0–10)</label>
                <input type="number" step="0.01" min={0} max={10} className={inputCls} value={form.cgpa} onChange={(e) => update('cgpa', e.target.value)} />
              </div>
            </>
          ) : (
            <>
              <div className="sm:col-span-2">
                <label className="block text-xs font-semibold text-slate-700 mb-1">Company Name</label>
                <input required className={inputCls} value={form.companyName} onChange={(e) => update('companyName', e.target.value)} />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">Industry</label>
                <input className={inputCls} value={form.industry} onChange={(e) => update('industry', e.target.value)} />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">Location</label>
                <input className={inputCls} value={form.location} onChange={(e) => update('location', e.target.value)} />
              </div>
              <div className="sm:col-span-2">
                <label className="block text-xs font-semibold text-slate-700 mb-1">Designation</label>
                <input className={inputCls} value={form.designation} onChange={(e) => update('designation', e.target.value)} />
              </div>
              <p className="sm:col-span-2 text-xs text-amber-700 bg-amber-50 border border-amber-200 rounded-xl p-2.5">
                Recruiter accounts require administrator approval before posting jobs or downloading resumes.
              </p>
            </>
          )}

          <button
            type="submit"
            disabled={submitting}
            className="sm:col-span-2 mt-2 py-2.5 rounded-xl bg-indigo-600 text-white text-sm font-semibold hover:bg-indigo-700 disabled:opacity-60 transition flex items-center justify-center gap-2"
          >
            {submitting && <Loader2 className="w-4 h-4 animate-spin" />}
            Create {roleTab === 'STUDENT' ? 'Student' : 'Recruiter'} Account
          </button>
        </form>

        <p className="mt-5 text-center text-sm text-slate-600">
          Already registered?{' '}
          <Link to="/login" className="font-semibold text-indigo-600 hover:text-indigo-700">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
