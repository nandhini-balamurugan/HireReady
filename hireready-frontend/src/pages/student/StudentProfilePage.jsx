import React, { useEffect, useState } from 'react';
import { Save, Loader2 } from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function StudentProfilePage() {
  const [form, setForm] = useState(null);
  const [saving, setSaving] = useState(false);
  const [msg, setMsg] = useState({ type: '', text: '' });

  useEffect(() => {
    studentApi.getProfile().then((p) => setForm({ ...p, cgpa: p.cgpa ?? '' }));
  }, []);

  if (!form) {
    return (
      <AppLayout title="My Profile"><LoadingSpinner /></AppLayout>
    );
  }

  const update = (k, v) => setForm((f) => ({ ...f, [k]: v }));

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setMsg({ type: '', text: '' });
    try {
      await studentApi.updateProfile({
        fullName: form.fullName,
        rollNumber: form.rollNumber,
        collegeName: form.collegeName,
        degree: form.degree,
        branch: form.branch,
        graduationYear: Number(form.graduationYear),
        cgpa: form.cgpa === '' ? null : Number(form.cgpa),
        phone: form.phone,
        linkedinUrl: form.linkedinUrl,
        githubUrl: form.githubUrl,
        portfolioUrl: form.portfolioUrl,
        bio: form.bio,
      });
      setMsg({ type: 'success', text: 'Profile updated successfully.' });
    } catch (err) {
      setMsg({ type: 'error', text: extractErrorMessage(err) });
    } finally {
      setSaving(false);
    }
  };

  const cls = 'w-full px-3.5 py-2 rounded-xl border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500';

  return (
    <AppLayout title="Student Profile" subtitle="Keep your academic credentials and portfolio links up to date">
      <form onSubmit={handleSave} className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm max-w-3xl space-y-4">
        {msg.text && (
          <div className={`rounded-xl p-3 text-sm border ${msg.type === 'success' ? 'bg-emerald-50 border-emerald-200 text-emerald-700' : 'bg-rose-50 border-rose-200 text-rose-700'}`}>
            {msg.text}
          </div>
        )}
        <div className="grid sm:grid-cols-2 gap-4">
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Full Name</label><input className={cls} value={form.fullName || ''} onChange={(e) => update('fullName', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Roll Number</label><input className={cls} value={form.rollNumber || ''} onChange={(e) => update('rollNumber', e.target.value)} /></div>
          <div className="sm:col-span-2"><label className="block text-xs font-semibold text-slate-700 mb-1">College Name</label><input required className={cls} value={form.collegeName || ''} onChange={(e) => update('collegeName', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Degree</label><input required className={cls} value={form.degree || ''} onChange={(e) => update('degree', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Branch</label><input required className={cls} value={form.branch || ''} onChange={(e) => update('branch', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Graduation Year</label><input type="number" required className={cls} value={form.graduationYear || ''} onChange={(e) => update('graduationYear', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">CGPA</label><input type="number" step="0.01" min={0} max={10} className={cls} value={form.cgpa} onChange={(e) => update('cgpa', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Phone</label><input className={cls} value={form.phone || ''} onChange={(e) => update('phone', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">GitHub URL</label><input className={cls} value={form.githubUrl || ''} onChange={(e) => update('githubUrl', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">LinkedIn URL</label><input className={cls} value={form.linkedinUrl || ''} onChange={(e) => update('linkedinUrl', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Portfolio URL</label><input className={cls} value={form.portfolioUrl || ''} onChange={(e) => update('portfolioUrl', e.target.value)} /></div>
          <div className="sm:col-span-2"><label className="block text-xs font-semibold text-slate-700 mb-1">Bio</label><textarea rows={3} className={cls} value={form.bio || ''} onChange={(e) => update('bio', e.target.value)} /></div>
        </div>
        <button type="submit" disabled={saving} className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-indigo-600 text-white text-sm font-semibold hover:bg-indigo-700">
          {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />} Save Profile
        </button>
      </form>
    </AppLayout>
  );
}
