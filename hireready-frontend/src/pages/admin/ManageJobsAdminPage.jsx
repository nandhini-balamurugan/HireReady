import React, { useEffect, useState } from 'react';
import AppLayout from '../../components/common/AppLayout';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { adminApi } from '../../api/adminApi';

export default function ManageJobsAdminPage() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = () => adminApi.getJobs().then(setJobs).finally(() => setLoading(false));
  useEffect(() => { load(); }, []);

  const setStatus = async (id, status) => {
    await adminApi.updateJobStatus(id, status);
    load();
  };

  return (
    <AppLayout title="Job Postings Moderation" subtitle="Oversee all campus job drives across approved companies">
      {loading ? <LoadingSpinner /> : (
        <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b border-slate-200">
              <tr>
                <th className="text-left px-5 py-3">Role &amp; Company</th>
                <th className="text-left px-5 py-3">Applicants</th>
                <th className="text-left px-5 py-3">Status</th>
                <th className="text-left px-5 py-3">Moderation</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {jobs.map((j) => (
                <tr key={j.id}>
                  <td className="px-5 py-4">
                    <p className="font-semibold text-slate-900">{j.title}</p>
                    <p className="text-xs text-slate-500">{j.companyName} • {j.location}</p>
                  </td>
                  <td className="px-5 py-4 font-semibold">{j.applicantCount}</td>
                  <td className="px-5 py-4"><StatusBadge value={j.status} /></td>
                  <td className="px-5 py-4 flex gap-2">
                    <button onClick={() => setStatus(j.id, 'OPEN')} className="px-2.5 py-1 rounded-lg bg-emerald-50 text-emerald-700 text-xs font-semibold">Open</button>
                    <button onClick={() => setStatus(j.id, 'CLOSED')} className="px-2.5 py-1 rounded-lg bg-slate-100 text-slate-700 text-xs font-semibold">Close</button>
                    <button onClick={() => setStatus(j.id, 'REMOVED')} className="px-2.5 py-1 rounded-lg bg-rose-50 text-rose-700 text-xs font-semibold">Remove</button>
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
