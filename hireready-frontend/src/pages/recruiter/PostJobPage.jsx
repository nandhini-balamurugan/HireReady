import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Loader2, PlusCircle } from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import { recruiterApi } from '../../api/recruiterApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function PostJobPage() {
  const navigate = useNavigate();
  const [skills, setSkills] = useState([]);
  const [selectedSkillIds, setSelectedSkillIds] = useState([]);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const [form, setForm] = useState({
    title: '',
    description: '',
    location: 'Bengaluru, India',
    workMode: 'HYBRID',
    jobType: 'FULL_TIME',
    salaryMin: '',
    salaryMax: '',
    minCgpa: '7.0',
    eligibleBranches: 'CSE, IT, ECE',
    eligibleGradYears: '2026, 2027',
    applicationDeadline: '',
  });

  useEffect(() => {
    recruiterApi.getSkills().then(setSkills);
  }, []);

  const toggleSkill = (id) => {
    setSelectedSkillIds((prev) =>
      prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]
    );
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (selectedSkillIds.length === 0) {
      setError('Select at least one required technical skill.');
      return;
    }
    setSubmitting(true);
    try {
      await recruiterApi.createJob({
        title: form.title,
        description: form.description,
        location: form.location,
        workMode: form.workMode,
        jobType: form.jobType,
        salaryMin: form.salaryMin ? Number(form.salaryMin) : null,
        salaryMax: form.salaryMax ? Number(form.salaryMax) : null,
        minCgpa: Number(form.minCgpa || 0),
        eligibleBranches: form.eligibleBranches.split(',').map((s) => s.trim()).filter(Boolean),
        eligibleGradYears: form.eligibleGradYears.split(',').map((s) => Number(s.trim())).filter(Boolean),
        applicationDeadline: form.applicationDeadline || null,
        requirements: selectedSkillIds.map((skillId) => ({
          skillId,
          requirementType: 'REQUIRED',
          weight: 1.0,
        })),
      });
      navigate('/recruiter/jobs');
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  const cls = 'w-full px-3.5 py-2 rounded-xl border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500';

  return (
    <AppLayout title="Post New Job" subtitle="Define eligibility criteria and required technical skills for AI candidate matching">
      <form onSubmit={handleSubmit} className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm max-w-4xl space-y-5">
        {error && <div className="rounded-xl bg-rose-50 border border-rose-200 p-3 text-sm text-rose-700">{error}</div>}
        <div className="grid sm:grid-cols-2 gap-4">
          <div className="sm:col-span-2">
            <label className="block text-xs font-semibold text-slate-700 mb-1">Job Title</label>
            <input required className={cls} value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} placeholder="e.g. Full Stack Java Developer" />
          </div>
          <div className="sm:col-span-2">
            <label className="block text-xs font-semibold text-slate-700 mb-1">Description</label>
            <textarea required rows={3} className={cls} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Location</label>
            <input required className={cls} value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} />
          </div>
          <div className="grid grid-cols-2 gap-2">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Work Mode</label>
              <select className={cls} value={form.workMode} onChange={(e) => setForm({ ...form, workMode: e.target.value })}>
                <option value="ONSITE">Onsite</option>
                <option value="HYBRID">Hybrid</option>
                <option value="REMOTE">Remote</option>
              </select>
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Job Type</label>
              <select className={cls} value={form.jobType} onChange={(e) => setForm({ ...form, jobType: e.target.value })}>
                <option value="FULL_TIME">Full Time</option>
                <option value="INTERNSHIP">Internship</option>
                <option value="PPO">PPO</option>
              </select>
            </div>
          </div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Min Salary</label><input type="number" className={cls} value={form.salaryMin} onChange={(e) => setForm({ ...form, salaryMin: e.target.value })} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Max Salary</label><input type="number" className={cls} value={form.salaryMax} onChange={(e) => setForm({ ...form, salaryMax: e.target.value })} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Min CGPA</label><input type="number" step="0.1" min={0} max={10} className={cls} value={form.minCgpa} onChange={(e) => setForm({ ...form, minCgpa: e.target.value })} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Application Deadline</label><input type="date" className={cls} value={form.applicationDeadline} onChange={(e) => setForm({ ...form, applicationDeadline: e.target.value })} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Eligible Branches (comma separated)</label><input className={cls} value={form.eligibleBranches} onChange={(e) => setForm({ ...form, eligibleBranches: e.target.value })} /></div>
          <div><label className="block text-xs font-semibold text-slate-700 mb-1">Graduation Years (comma separated)</label><input className={cls} value={form.eligibleGradYears} onChange={(e) => setForm({ ...form, eligibleGradYears: e.target.value })} /></div>
        </div>

        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-2">
            Required Technical Skills ({selectedSkillIds.length} selected)
          </label>
          <div className="flex flex-wrap gap-2">
            {skills.map((s) => {
              const active = selectedSkillIds.includes(s.id);
              return (
                <button
                  key={s.id}
                  type="button"
                  onClick={() => toggleSkill(s.id)}
                  className={`px-3 py-1.5 rounded-full text-xs font-semibold border transition ${
                    active
                      ? 'bg-indigo-600 text-white border-indigo-600'
                      : 'bg-slate-50 text-slate-700 border-slate-200 hover:border-indigo-300'
                  }`}
                >
                  {s.name}
                </button>
              );
            })}
          </div>
        </div>

        <button type="submit" disabled={submitting} className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-indigo-600 text-white text-sm font-semibold hover:bg-indigo-700">
          {submitting ? <Loader2 className="w-4 h-4 animate-spin" /> : <PlusCircle className="w-4 h-4" />} Publish Job Posting
        </button>
      </form>
    </AppLayout>
  );
}
