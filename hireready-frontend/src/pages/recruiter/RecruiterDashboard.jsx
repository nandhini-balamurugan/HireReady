import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, Users, CheckCircle2, AlertTriangle, PlusCircle } from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import StatCard from '../../components/common/StatCard';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { SimpleBarChart } from '../../components/charts/Charts';
import { recruiterApi } from '../../api/recruiterApi';

export default function RecruiterDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    recruiterApi.getDashboard().then(setData).finally(() => setLoading(false));
  }, []);

  if (loading) return <AppLayout title="Recruiter Dashboard"><LoadingSpinner /></AppLayout>;

  const chartData = Object.entries(data?.applicantsByStatus || {}).map(([name, value]) => ({
    name: name.replace(/_/g, ' '),
    value,
  }));

  return (
    <AppLayout
      title={data?.profile?.companyName || 'Recruiter Dashboard'}
      subtitle={`${data?.profile?.fullName || ''} • ${data?.profile?.location || ''}`}
    >
      {data?.approvalStatus !== 'APPROVED' && (
        <div className="mb-6 rounded-2xl bg-amber-50 border border-amber-200 p-4 flex items-start gap-3 text-amber-800 text-sm">
          <AlertTriangle className="w-5 h-5 shrink-0 mt-0.5" />
          <div>
            <p className="font-bold">Account Approval Status: {data?.approvalStatus}</p>
            <p className="text-xs mt-0.5">
              An administrator must approve your company account before you can post jobs or download candidate resumes.
            </p>
          </div>
        </div>
      )}

      <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <StatCard title="Account Status" value={data?.approvalStatus} icon={CheckCircle2} accent={data?.approvalStatus === 'APPROVED' ? 'emerald' : 'amber'} />
        <StatCard title="Total Jobs" value={data?.totalJobs ?? 0} icon={Briefcase} accent="indigo" />
        <StatCard title="Open Roles" value={data?.openJobs ?? 0} icon={Briefcase} accent="sky" />
        <StatCard title="Total Applicants" value={data?.totalApplicants ?? 0} icon={Users} accent="emerald" />
      </div>

      <div className="grid lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
          <h2 className="text-base font-bold text-slate-900 mb-4">Applicants by Stage</h2>
          <SimpleBarChart data={chartData} />
        </div>
        <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm flex flex-col justify-between gap-4">
          <div>
            <h2 className="text-base font-bold text-slate-900 mb-2">Quick Actions</h2>
            <p className="text-xs text-slate-500">Manage hiring pipelines and screen top-matching campus candidates.</p>
          </div>
          <div className="space-y-2.5">
            <Link to="/recruiter/jobs/new" className="w-full flex items-center justify-center gap-2 py-2.5 rounded-xl bg-indigo-600 text-white text-sm font-semibold hover:bg-indigo-700">
              <PlusCircle className="w-4 h-4" /> Post New Job
            </Link>
            <Link to="/recruiter/candidates" className="w-full flex items-center justify-center gap-2 py-2.5 rounded-xl bg-slate-100 text-slate-800 text-sm font-semibold hover:bg-slate-200">
              <Users className="w-4 h-4" /> Review Candidates
            </Link>
          </div>
          <div className="pt-3 border-t border-slate-100 flex items-center justify-between text-xs text-slate-500">
            <span>Status</span>
            <StatusBadge value={data?.approvalStatus} />
          </div>
        </div>
      </div>
    </AppLayout>
  );
}
