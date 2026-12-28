import React, { useEffect, useState } from 'react';
import { ClipboardList } from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import { studentApi } from '../../api/studentApi';

export default function StudentApplicationsPage() {
  const [apps, setApps] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    studentApi.getApplications().then(setApps).finally(() => setLoading(false));
  }, []);

  return (
    <AppLayout title="My Applications" subtitle="Track your campus placement application statuses in real time">
      {loading ? (
        <LoadingSpinner />
      ) : apps.length === 0 ? (
        <EmptyState
          icon={ClipboardList}
          title="No applications submitted yet"
          description="Browse your Matched Jobs to apply with your active resume."
        />
      ) : (
        <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b border-slate-200">
              <tr>
                <th className="text-left px-5 py-3">Role &amp; Company</th>
                <th className="text-left px-5 py-3">Match</th>
                <th className="text-left px-5 py-3">Status</th>
                <th className="text-left px-5 py-3">Missing Skills</th>
                <th className="text-left px-5 py-3">Recruiter Notes</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {apps.map((a) => (
                <tr key={a.id} className="hover:bg-slate-50/70">
                  <td className="px-5 py-4">
                    <p className="font-semibold text-slate-900">{a.jobTitle}</p>
                    <p className="text-xs text-slate-500">{a.companyName} • {a.jobLocation}</p>
                  </td>
                  <td className="px-5 py-4">
                    <span className="font-bold text-indigo-600">{Math.round(Number(a.matchScore))}%</span>
                    <p className="text-[11px] text-slate-400">Exact: {Math.round(Number(a.exactMatchScore))}%</p>
                  </td>
                  <td className="px-5 py-4"><StatusBadge value={a.status} /></td>
                  <td className="px-5 py-4 text-xs text-slate-600">
                    {a.missingSkills?.length ? a.missingSkills.join(', ') : 'None!'}
                  </td>
                  <td className="px-5 py-4 text-xs text-slate-600">{a.recruiterNotes || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </AppLayout>
  );
}
