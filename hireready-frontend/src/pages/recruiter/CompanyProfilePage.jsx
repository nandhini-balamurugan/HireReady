import React, { useEffect, useState } from 'react';
import { Save, Loader2 } from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { recruiterApi } from '../../api/recruiterApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function CompanyProfilePage() {
  const [form, setForm] = useState(null);
  const [saving, setSaving] = useState(false);
  const [msg, setMsg] = useState({ type: '', text: '' });

  useEffect(() => {
    recruiterApi.getProfile().then(setForm);
  }, []);

  if (!form) return <AppLayout title="Company Profile"><LoadingSpinner /></AppLayout>;

  const update = (k, v) => setForm((f) => ({ ...f, [k]: v }));

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setMsg({ type: '', text: '' });
    try {
      await recruiterApi.updateProfile({
        fullName: form.fullName,
        companyName: form.companyName,
        companyWebsite: form.companyWebsite,
        industry: form.industry,
        companySize: form.companySize,
        location: form.location,
        designation: form.designation,
        companyDescription: form.companyDescription,
      });
      setMsg({ type: 'success', text: 'Company profile saved.' });
    } catch (err) {
      setMsg({ type: 'error', text: extractErrorMessage(err) });
    } finally {
      setSaving(false);
    }
  };

  const cls = 'w-full px-3.5 py-2 rounded-xl border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500';

  return (
    <AppLayout title="Company Profile" subtitle="Manage your organization details visible to students">
      <form onSubmit={handleSave} className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm max-w-3xl space-y-4">
        {msg.text && (
          <div className={`rounded-xl p-3 text-sm border ${msg.type === 'success' ? 'bg-emerald-50 border-emerald-200 text-emerald-700' : 'bg-rose-50 border-rose-200 text-rose-700'}`}>
            {msg.text}
          </div>
        )}
        <div className="grid sm:grid-cols-2 gap-4">
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Contact Name</label><input className={cls} value={form.fullName || ''} onChange={(e) => update('fullName', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Designation</label><input className={cls} value={form.designation || ''} onChange={(e) => update('designation', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Company Name</label><input required className={cls} value={form.companyName || ''} onChange={(e) => update('companyName', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Website</label><input className={cls} value={form.companyWebsite || ''} onChange={(e) => update('companyWebsite', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Industry</label><input className={cls} value={form.industry || ''} onChange={(e) => update('industry', e.target.value)} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Company Size</label><input className={cls} value={form.companySize || ''} onChange={(e) => update('companySize', e.target.value)} /></div>
          <div className="sm:col-span-2"><label className="block text-xs font-semibold text-slate-700 mb-1">Location</label><input className={cls} value={form.location || ''} onChange={(e) => update('location', e.target.value)} /></div>
          <div className="sm:col-span-2"><label className="block text-xs font-semibold text-slate-700 mb-1">Description</label><textarea rows={3} className={cls} value={form.companyDescription || ''} onChange={(e) => update('companyDescription', e.target.value)} /></div>
        </div>
        <button type="submit" disabled={saving} className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-indigo-600 text-white text-sm font-semibold hover:bg-indigo-700">
          {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />} Save Profile
        </button>
      </form>
    </AppLayout>
  );
}
