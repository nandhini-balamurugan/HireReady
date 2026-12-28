import React, { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Download, Users } from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import { recruiterApi } from '../../api/recruiterApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function CandidatesPage() {
  const [searchParams] = useSearchParams();
  const [jobs, setJobs] = useState([]);
  const [jobId, setJobId] = useState(searchParams.get('jobId') || '');
  const [skillFilter, setSkillFilter] = useState('');
  const [minScore, setMinScore] = useState('');
  const [candidates, setCandidates] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    recruiterApi.getJobs().then((list) => {
      setJobs(list);
      if (!jobId && list.length > 0) setJobId(String(list[0].id));
      setLoading(false);
    });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const fetchCandidates = async () => {
    if (!jobId) return;
    setError('');
    try {
      const list = await recruiterApi.getCandidates(jobId, {
        skill: skillFilter || undefined,
        minScore: minScore || undefined,
      });
      setCandidates(list);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  useEffect(() => {
    fetchCandidates();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [jobId]);

  const handleStatusChange = async (applicationId, status) => {
    try {
      await recruiterApi.updateApplicationStatus(applicationId, { status });
      fetchCandidates();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <AppLayout title="Candidate Screening" subtitle="Filter applicants by technical skills and compatibility score">
      <div className="bg-white rounded-2xl border border-slate-200 p-4 mb-5 flex flex-wrap gap-3 items-end">
        <div className="min-w-[220px] flex-1">
          <label className="block text-xs font-semibold text-slate-600 mb-1">Job Posting</label>
          <select value={jobId} onChange={(e) => setJobId(e.target.value)} className="w-full px-3 py-2 rounded-xl border border-slate-300 text-sm bg-white">
            {jobs.map((j) => <option key={j.id} value={j.id}>{j.title}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-600 mb-1">Filter by Skill</label>
          <input value={skillFilter} onChange={(e) => setSkillFilter(e.target.value)} placeholder="e.g. Java" className="px-3 py-2 rounded-xl border border-slate-300 text-sm" />
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-600 mb-1">Min Match %</label>
          <input type="number" min={0} max={100} value={minScore} onChange={(e) => setMinScore(e.target.value)} placeholder="50" className="w-24 px-3 py-2 rounded-xl border border-slate-300 text-sm" />
        </div>
        <button onClick={fetchCandidates} className="px-4 py-2 rounded-xl bg-indigo-600 text-white text-sm font-semibold hover:bg-indigo-700">
          Apply Filters
        </button>
      </div>

      {error && <div className="mb-4 rounded-xl bg-rose-50 border border-rose-200 p-3 text-sm text-rose-700">{error}</div>}

      {loading ? <LoadingSpinner /> : candidates.length === 0 ? (
        <EmptyState icon={Users} title="No candidates found" description="Try broadening your filters or wait for student applications." />
      ) : (
        <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b border-slate-200">
              <tr>
                <th className="text-left px-5 py-3">Candidate</th>
                <th className="text-left px-5 py-3">Match Score</th>
                <th className="text-left px-5 py-3">Skills</th>
                <th className="text-left px-5 py-3">Status</th>
                <th className="text-left px-5 py-3">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {candidates.map((c) => (
                <tr key={c.applicationId} className="hover:bg-slate-50/70">
                  <td className="px-5 py-4">
                    <p className="font-semibold text-slate-900">{c.studentName}</p>
                    <p className="text-xs text-slate-500">{c.degree} {c.branch} • CGPA {c.cgpa ?? '—'} • {c.collegeName}</p>
                  </td>
                  <td className="px-5 py-4">
                    <span className="font-extrabold text-indigo-600">{Math.round(Number(c.matchScore))}%</span>
                    <p className="text-[11px] text-slate-400">Exact {Math.round(Number(c.exactMatchScore))}%</p>
                  </td>
                  <td className="px-5 py-4 text-xs text-slate-600 max-w-xs">
                    {c.studentSkills?.length ? c.studentSkills.join(', ') : '—'}
                  </td>
                  <td className="px-5 py-4"><StatusBadge value={c.status} /></td>
                  <td className="px-5 py-4">
                    <div className="flex flex-wrap gap-1.5">
                      <button
                        onClick={() => recruiterApi.downloadResume(c.resumeId, c.resumeFilename)}
                        className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg border border-slate-200 text-xs font-semibold hover:bg-slate-50"
                      >
                        <Download className="w-3 h-3" /> PDF
                      </button>
                      <button onClick={() => handleStatusChange(c.applicationId, 'SHORTLISTED')} className="px-2.5 py-1 rounded-lg bg-indigo-50 text-indigo-700 text-xs font-semibold hover:bg-indigo-100">
                        Shortlist
                      </button>
                      <button onClick={() => handleStatusChange(c.applicationId, 'SELECTED')} className="px-2.5 py-1 rounded-lg bg-emerald-50 text-emerald-700 text-xs font-semibold hover:bg-emerald-100">
                        Select
                      </button>
                      <button onClick={() => handleStatusChange(c.applicationId, 'REJECTED')} className="px-2.5 py-1 rounded-lg bg-rose-50 text-rose-700 text-xs font-semibold hover:bg-rose-100">
                        Reject
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </AppLayout>
  );
}
