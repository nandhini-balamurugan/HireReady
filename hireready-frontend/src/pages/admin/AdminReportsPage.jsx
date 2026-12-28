import React, { useEffect, useState } from 'react';
import { Printer, Download } from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { adminApi } from '../../api/adminApi';

export default function AdminReportsPage() {
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    adminApi.getReportSummary().then(setReport).finally(() => setLoading(false));
  }, []);

  if (loading) return <AppLayout title="Placement Reports"><LoadingSpinner /></AppLayout>;

  const m = report?.metrics || {};
  const downloadCsv = () => {
    const rows = [
      ['Metric', 'Value'],
      ['Total Students', m.totalStudents],
      ['Total Recruiters', m.totalRecruiters],
      ['Approved Recruiters', m.approvedRecruiters],
      ['Pending Recruiters', m.pendingRecruiters],
      ['Total Jobs', m.totalJobs],
      ['Open Jobs', m.openJobs],
      ['Total Applications', m.totalApplications],
      ['Shortlisted', m.shortlistedCount],
      ['Selected', m.selectedCount],
      ['Unique Students Placed', report.uniqueStudentsPlaced],
      ['Placement Rate (%)', report.placementRatePercent],
    ];
    const csv = rows.map((r) => r.join(',')).join('\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'hireready-placement-report.csv';
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <AppLayout title="Placement Reports" subtitle="Generate and export live campus placement summaries">
      <div className="mb-4 flex gap-2 justify-end print:hidden">
        <button onClick={downloadCsv} className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl bg-indigo-600 text-white text-xs font-semibold hover:bg-indigo-700">
          <Download className="w-4 h-4" /> Export CSV
        </button>
        <button onClick={() => window.print()} className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl border border-slate-300 bg-white text-slate-700 text-xs font-semibold hover:bg-slate-50">
          <Printer className="w-4 h-4" /> Print Report
        </button>
      </div>

      <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm space-y-6">
        <div className="flex flex-wrap justify-between items-end border-b border-slate-100 pb-4">
          <div>
            <h2 className="text-xl font-bold text-slate-900">HireReady Campus Placement Summary</h2>
            <p className="text-xs text-slate-500">Generated: {new Date(report.generatedAt).toLocaleString()}</p>
          </div>
          <div className="text-right">
            <p className="text-xs font-semibold uppercase text-slate-500">Placement Rate</p>
            <p className="text-3xl font-extrabold text-emerald-600">{report.placementRatePercent}%</p>
          </div>
        </div>

        <div className="grid sm:grid-cols-3 gap-4 text-sm">
          <div className="p-4 rounded-xl bg-slate-50"><strong>Students:</strong> {m.totalStudents}</div>
          <div className="p-4 rounded-xl bg-slate-50"><strong>Approved Recruiters:</strong> {m.approvedRecruiters}</div>
          <div className="p-4 rounded-xl bg-slate-50"><strong>Open Jobs:</strong> {m.openJobs}</div>
          <div className="p-4 rounded-xl bg-slate-50"><strong>Applications:</strong> {m.totalApplications}</div>
          <div className="p-4 rounded-xl bg-slate-50"><strong>Shortlisted:</strong> {m.shortlistedCount}</div>
          <div className="p-4 rounded-xl bg-slate-50"><strong>Unique Placed:</strong> {report.uniqueStudentsPlaced}</div>
        </div>
      </div>
    </AppLayout>
  );
}
