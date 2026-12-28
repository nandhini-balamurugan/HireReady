import React, { useEffect, useState } from 'react';
import { Users, ShieldCheck, Briefcase, Award } from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import StatCard from '../../components/common/StatCard';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { SimpleBarChart } from '../../components/charts/Charts';
import { adminApi } from '../../api/adminApi';

export default function AdminDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    adminApi.getDashboard().then(setData).finally(() => setLoading(false));
  }, []);

  if (loading) return <AppLayout title="Admin Dashboard"><LoadingSpinner /></AppLayout>;

  const statusData = Object.entries(data?.applicationsByStatus || {})
    .filter(([, v]) => v > 0)
    .map(([name, value]) => ({ name: name.replace(/_/g, ' '), value }));

  const branchData = Object.entries(data?.studentsByBranch || {}).map(([name, value]) => ({ name, value }));

  return (
    <AppLayout title="Admin Command Center" subtitle="Placement cell analytics, recruiter approvals, and platform oversight">
      <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <StatCard title="Total Students" value={data?.totalStudents ?? 0} icon={Users} accent="indigo" />
        <StatCard title="Pending Recruiters" value={data?.pendingRecruiters ?? 0} subtitle={`${data?.approvedRecruiters ?? 0} approved`} icon={ShieldCheck} accent="amber" />
        <StatCard title="Open Jobs" value={data?.openJobs ?? 0} subtitle={`${data?.totalJobs ?? 0} total`} icon={Briefcase} accent="sky" />
        <StatCard title="Offers / Selected" value={data?.selectedCount ?? 0} subtitle={`${data?.shortlistedCount ?? 0} shortlisted`} icon={Award} accent="emerald" />
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
          <h2 className="text-base font-bold text-slate-900 mb-4">Applications by Stage</h2>
          <SimpleBarChart data={statusData} />
        </div>
        <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
          <h2 className="text-base font-bold text-slate-900 mb-4">Students by Branch</h2>
          <SimpleBarChart data={branchData} />
        </div>
      </div>
    </AppLayout>
  );
}
