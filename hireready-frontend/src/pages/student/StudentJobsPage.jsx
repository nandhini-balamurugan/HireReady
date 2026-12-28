import React, { useEffect, useState } from 'react';
import { Briefcase, MapPin, CheckCircle2, XCircle, Sparkles, Search } from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import Modal from '../../components/common/Modal';
import { ScoreProgressBar } from '../../components/charts/Charts';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function StudentJobsPage() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [selectedJob, setSelectedJob] = useState(null);
  const [message, setMessage] = useState({ type: '', text: '' });
  const [busyId, setBusyId] = useState(null);

  const load = async () => {
    try {
      const data = await studentApi.getRankedJobs();
      setJobs(data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleApply = async (jobId) => {
    setMessage({ type: '', text: '' });
    setBusyId(jobId);
    try {
      await studentApi.applyToJob(jobId);
      setMessage({ type: 'success', text: 'Application submitted successfully!' });
      await load();
      if (selectedJob?.jobId === jobId) {
        setSelectedJob((prev) => ({ ...prev, alreadyApplied: true }));
      }
    } catch (err) {
      setMessage({ type: 'error', text: extractErrorMessage(err) });
    } finally {
      setBusyId(null);
    }
  };

  const handleAddToRoadmap = async (jobId) => {
    setMessage({ type: '', text: '' });
    try {
      const res = await studentApi.generateJobRecommendations(jobId);
      setMessage({
        type: 'success',
        text: `Added ${res.data.created} missing skill(s) to your Skill Roadmap!`,
      });
    } catch (err) {
      setMessage({ type: 'error', text: extractErrorMessage(err) });
    }
  };

  const filtered = jobs.filter(
    (j) =>
      j.title.toLowerCase().includes(search.toLowerCase()) ||
      j.companyName.toLowerCase().includes(search.toLowerCase()) ||
      j.location.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <AppLayout
      title="Matched Jobs"
      subtitle="Open campus opportunities automatically ranked by compatibility with your active resume"
    >
      <div className="mb-5 relative max-w-md">
        <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-3" />
        <input
          type="text"
          placeholder="Search role, company, or location..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-slate-300 bg-white text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
        />
      </div>

      {message.text && (
        <div
          className={`mb-5 rounded-xl p-3.5 text-sm border ${
            message.type === 'success'
              ? 'bg-emerald-50 border-emerald-200 text-emerald-800'
              : 'bg-rose-50 border-rose-200 text-rose-700'
          }`}
        >
          {message.text}
        </div>
      )}

      {loading ? (
        <LoadingSpinner label="Calculating job compatibility scores..." />
      ) : filtered.length === 0 ? (
        <EmptyState
          icon={Briefcase}
          title="No open jobs found"
          description="Try clearing your search filter or check back once recruiters publish new roles."
        />
      ) : (
        <div className="grid md:grid-cols-2 gap-5">
          {filtered.map((job) => (
            <div key={job.jobId} className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm flex flex-col justify-between gap-4">
              <div>
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <h3 className="text-base font-bold text-slate-900">{job.title}</h3>
                    <p className="text-sm font-medium text-indigo-600">{job.companyName}</p>
                    <p className="text-xs text-slate-500 mt-1 flex items-center gap-1">
                      <MapPin className="w-3.5 h-3.5" /> {job.location} • {job.workMode} • {job.jobType?.replace('_', ' ')}
                    </p>
                  </div>
                  <div className="text-right shrink-0">
                    <span className="text-2xl font-extrabold text-indigo-600">
                      {Math.round(Number(job.weightedScore))}%
                    </span>
                    <p className="text-[10px] font-semibold uppercase tracking-wide text-slate-400">
                      Weighted Match
                    </p>
                  </div>
                </div>

                <div className="mt-4 space-y-2">
                  <ScoreProgressBar label="Weighted Semantic Match" score={job.weightedScore} />
                  <p className="text-xs text-slate-500">
                    Exact Match: <strong className="text-slate-800">{Math.round(Number(job.exactMatchScore))}%</strong>
                    {' • '}
                    {job.eligible ? (
                      <span className="text-emerald-600 font-semibold">Eligible</span>
                    ) : (
                      <span className="text-rose-600 font-semibold">Check eligibility</span>
                    )}
                  </p>
                </div>

                <div className="mt-4 flex flex-wrap gap-1.5">
                  {job.matchedSkills.map((s) => (
                    <span key={s} className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-medium bg-emerald-50 text-emerald-700 border border-emerald-200">
                      <CheckCircle2 className="w-3 h-3" /> {s}
                    </span>
                  ))}
                  {job.missingSkills.map((s) => (
                    <span key={s} className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-medium bg-rose-50 text-rose-700 border border-rose-200">
                      <XCircle className="w-3 h-3" /> {s}
                    </span>
                  ))}
                </div>
              </div>

              <div className="flex flex-wrap gap-2 pt-3 border-t border-slate-100">
                <button
                  onClick={() => setSelectedJob(job)}
                  className="px-3.5 py-2 rounded-xl border border-slate-200 text-xs font-semibold text-slate-700 hover:bg-slate-50"
                >
                  Why This Score?
                </button>
                {job.missingSkills.length > 0 && (
                  <button
                    onClick={() => handleAddToRoadmap(job.jobId)}
                    className="inline-flex items-center gap-1 px-3.5 py-2 rounded-xl bg-amber-50 border border-amber-200 text-xs font-semibold text-amber-800 hover:bg-amber-100"
                  >
                    <Sparkles className="w-3.5 h-3.5" /> Add Gaps to Roadmap
                  </button>
                )}
                <button
                  disabled={job.alreadyApplied || busyId === job.jobId}
                  onClick={() => handleApply(job.jobId)}
                  className="ml-auto px-4 py-2 rounded-xl bg-indigo-600 text-white text-xs font-semibold hover:bg-indigo-700 disabled:bg-emerald-600 disabled:opacity-90 transition"
                >
                  {job.alreadyApplied ? 'Applied' : busyId === job.jobId ? 'Applying...' : 'Apply Now'}
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      <Modal open={!!selectedJob} onClose={() => setSelectedJob(null)} title={selectedJob?.title || 'Match Breakdown'}>
        {selectedJob && (
          <div className="space-y-4 text-sm">
            <div className="rounded-xl bg-slate-50 border border-slate-200 p-4">
              <p className="font-semibold text-slate-900">How Compatibility Score Was Calculated</p>
              <p className="mt-1 text-slate-600 text-xs">{selectedJob.formulaExplanation}</p>
            </div>
            {selectedJob.partialMatches?.length > 0 && (
              <div>
                <p className="font-semibold text-slate-900 mb-2">Related Skill-Family Credits (0.60×)</p>
                <ul className="space-y-1 text-xs text-slate-600">
                  {selectedJob.partialMatches.map((p, i) => (
                    <li key={i}>
                      • Job requires <strong>{p.requiredSkill}</strong>; you have <strong>{p.studentRelatedSkill}</strong> (+60% partial credit).
                    </li>
                  ))}
                </ul>
              </div>
            )}
            {selectedJob.eligibilityNotes?.length > 0 && (
              <div className="rounded-xl bg-rose-50 border border-rose-200 p-3 text-xs text-rose-700">
                <p className="font-semibold mb-1">Eligibility Notices</p>
                {selectedJob.eligibilityNotes.map((n, i) => (
                  <p key={i}>• {n}</p>
                ))}
              </div>
            )}
            <div className="flex justify-end gap-2 pt-3 border-t border-slate-100">
              <button
                onClick={() => setSelectedJob(null)}
                className="px-4 py-2 rounded-xl border border-slate-200 text-xs font-semibold text-slate-700"
              >
                Close
              </button>
            </div>
          </div>
        )}
      </Modal>
    </AppLayout>
  );
}
