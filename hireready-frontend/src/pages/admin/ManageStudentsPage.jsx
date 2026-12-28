import React, { useEffect, useState } from 'react';
import AppLayout from '../../components/common/AppLayout';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { adminApi } from '../../api/adminApi';

export default function ManageStudentsPage() {
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = () => adminApi.getStudents().then(setStudents).finally(() => setLoading(false));
  useEffect(() => { load(); }, []);

  const toggleActive = async (s) => {
    await adminApi.updateUserStatus(s.userId, !s.isActive);
    load();
  };

  return (
    <AppLayout title="Manage Students" subtitle="Monitor registered students, readiness scores, and account access">
      {loading ? <LoadingSpinner /> : (
        <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b border-slate-200">
              <tr>
                <th className="text-left px-5 py-3">Student</th>
                <th className="text-left px-5 py-3">Academic</th>
                <th className="text-left px-5 py-3">Readiness</th>
                <th className="text-left px-5 py-3">Applications</th>
                <th className="text-left px-5 py-3">Status</th>
                <th className="text-left px-5 py-3">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {students.map((s) => (
                <tr key={s.studentId}>
                  <td className="px-5 py-4">
                    <p className="font-semibold text-slate-900">{s.fullName}</p>
                    <p className="text-xs text-slate-500">{s.email}</p>
                  </td>
                  <td className="px-5 py-4 text-xs text-slate-600">{s.degree} {s.branch} ({s.graduationYear}) • CGPA {s.cgpa ?? '—'}</td>
                  <td className="px-5 py-4 font-bold text-indigo-600">{Math.round(Number(s.readinessScore || 0))}%</td>
                  <td className="px-5 py-4">{s.applicationsCount}</td>
                  <td className="px-5 py-4">
                    <span className={`px-2.5 py-0.5 rounded-full text-xs font-semibold ${s.isActive ? 'bg-emerald-50 text-emerald-700' : 'bg-rose-50 text-rose-700'}`}>
                      {s.isActive ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="px-5 py-4">
                    <button onClick={() => toggleActive(s)} className="px-3 py-1.5 rounded-lg border border-slate-200 text-xs font-semibold hover:bg-slate-50">
                      {s.isActive ? 'Deactivate' : 'Activate'}
                    </button>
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
