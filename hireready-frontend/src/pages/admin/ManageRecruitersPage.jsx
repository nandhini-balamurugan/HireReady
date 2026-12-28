import React, { useEffect, useState } from 'react';
import AppLayout from '../../components/common/AppLayout';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { adminApi } from '../../api/adminApi';

export default function ManageRecruitersPage() {
  const [recruiters, setRecruiters] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = () => adminApi.getRecruiters().then(setRecruiters).finally(() => setLoading(false));
  useEffect(() => { load(); }, []);

  const updateApproval = async (id, status) => {
    await adminApi.updateRecruiterApproval(id, status);
    load();
  };

  return (
    <AppLayout title="Manage Recruiters" subtitle="Review, approve, or reject company registrations">
      {loading ? <LoadingSpinner /> : (
        <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b border-slate-200">
              <tr>
                <th className="text-left px-5 py-3">Company</th>
                <th className="text-left px-5 py-3">Recruiter</th>
                <th className="text-left px-5 py-3">Jobs</th>
                <th className="text-left px-5 py-3">Status</th>
                <th className="text-left px-5 py-3">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {recruiters.map((r) => (
                <tr key={r.recruiterId}>
                  <td className="px-5 py-4">
                    <p className="font-semibold text-slate-900">{r.companyName}</p>
                    <p className="text-xs text-slate-500">{r.industry || '—'} • {r.location || '—'}</p>
                  </td>
                  <td className="px-5 py-4">
                    <p className="font-medium text-slate-800">{r.fullName}</p>
                    <p className="text-xs text-slate-500">{r.email}</p>
                  </td>
                  <td className="px-5 py-4 font-semibold">{r.jobsPosted}</td>
                  <td className="px-5 py-4"><StatusBadge value={r.approvalStatus} /></td>
                  <td className="px-5 py-4 flex gap-2">
                    <button onClick={() => updateApproval(r.recruiterId, 'APPROVED')} className="px-3 py-1.5 rounded-lg bg-emerald-50 text-emerald-700 text-xs font-semibold hover:bg-emerald-100">Approve</button>
                    <button onClick={() => updateApproval(r.recruiterId, 'REJECTED')} className="px-3 py-1.5 rounded-lg bg-rose-50 text-rose-700 text-xs font-semibold hover:bg-rose-100">Reject</button>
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
