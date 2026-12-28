import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Users, PlusCircle } from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { recruiterApi } from '../../api/recruiterApi';

export default function ManageJobsPage() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = () => recruiterApi.getJobs().then(setJobs).finally(() => setLoading(false));
  useEffect(() => { load(); }, []);

  const toggleStatus = async (job) => {
    const next = job.status === 'OPEN' ? 'CLOSED' : 'OPEN';
    await recruiterApi.updateJobStatus(job.id, next);
    load();
  };

  return (
    <AppLayout title="Manage Jobs" subtitle="Control active campus postings and jump straight to ranked candidates">
      <div className="mb-4 flex justify-end">
        <Link to="/recruiter/jobs/new" className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-indigo-600 text-white text-sm font-semibold hover:bg-indigo-700">
          <PlusCircle className="w-4 h-4" /> New Job
        </Link>
      </div>
      {loading ? <LoadingSpinner /> : (
        <div className="grid md:grid-cols-2 gap-4">
          {jobs.map((j) => (
            <div key={j.id} className="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
              <div className="flex items-start justify-between gap-2">
                <div>
                  <h3 className="text-base font-bold text-slate-900">{j.title}</h3>
                  <p className="text-xs text-slate-500">{j.location} • {j.workMode} • Min CGPA {j.minCgpa}</p>
                </div>
                <StatusBadge value={j.status} />
              </div>
              <div className="mt-3 flex flex-wrap gap-1.5">
                {j.requirements?.map((r) => (
                  <span key={r.skillId} className="px-2.5 py-0.5 rounded-full text-[11px] font-medium bg-indigo-50 text-indigo-700">
                    {r.skillName}
                  </span>
                ))}
              </div>
              <div className="mt-4 pt-3 border-t border-slate-100 flex items-center justify-between gap-2">
                <span className="text-xs font-semibold text-slate-600 flex items-center gap-1">
                  <Users className="w-3.5 h-3.5" /> {j.applicantCount} applicant(s)
                </span>
                <div className="flex gap-2">
                  <button onClick={() => toggleStatus(j)} className="px-3 py-1.5 rounded-lg border border-slate-200 text-xs font-semibold text-slate-700 hover:bg-slate-50">
                    {j.status === 'OPEN' ? 'Close' : 'Reopen'}
                  </button>
                  <Link to={`/recruiter/candidates?jobId=${j.id}`} className="px-3 py-1.5 rounded-lg bg-indigo-600 text-white text-xs font-semibold hover:bg-indigo-700">
                    View Candidates
                  </Link>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </AppLayout>
  );
}
