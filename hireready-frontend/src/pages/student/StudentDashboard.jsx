import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Briefcase,
  FileText,
  Sparkles,
  Award,
  ClipboardList,
  BookOpen,
  ArrowRight,
} from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import StatCard from '../../components/common/StatCard';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { SimpleBarChart, ScoreProgressBar } from '../../components/charts/Charts';
import { studentApi } from '../../api/studentApi';

export default function StudentDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    studentApi
      .getDashboard()
      .then(setData)
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <AppLayout title="Student Dashboard">
        <LoadingSpinner label="Loading placement readiness..." />
      </AppLayout>
    );
  }

  const chartData = Object.entries(data?.applicationsByStatus || {}).map(([name, value]) => ({
    name: name.replace(/_/g, ' '),
    value,
  }));

  return (
    <AppLayout
      title={`Welcome, ${data?.profile?.fullName || 'Student'}`}
      subtitle={`${data?.profile?.degree || ''} ${data?.profile?.branch || ''} • ${data?.profile?.collegeName || ''}`}
    >
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4 mb-6">
        <StatCard
          title="Readiness Score"
          value={`${Math.round(Number(data?.readinessScore || 0))}%`}
          subtitle={data?.hasActiveResume ? 'Based on active resume analysis' : 'Upload resume to compute'}
          icon={Award}
          accent="indigo"
        />
        <StatCard
          title="Extracted Skills"
          value={data?.extractedSkillCount ?? 0}
          subtitle={data?.latestResumeQualityScore != null ? `Resume Quality: ${data.latestResumeQualityScore}/100` : 'No resume analyzed yet'}
          icon={FileText}
          accent="sky"
        />
        <StatCard
          title="Open Jobs"
          value={data?.openJobsCount ?? 0}
          subtitle="Ranked by compatibility"
          icon={Briefcase}
          accent="emerald"
        />
        <StatCard
          title="Applications"
          value={data?.totalApplications ?? 0}
          subtitle={`${data?.interviewAttempts ?? 0} prep attempts`}
          icon={ClipboardList}
          accent="amber"
        />
      </div>

      <div className="grid lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
          <h2 className="text-base font-bold text-slate-900 mb-4">Application Pipeline</h2>
          <SimpleBarChart data={chartData} />
        </div>

        <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm flex flex-col justify-between gap-6">
          <div>
            <h2 className="text-base font-bold text-slate-900 mb-4">Placement Progress</h2>
            <div className="space-y-4">
              <ScoreProgressBar
                label="Resume Quality Score"
                score={data?.latestResumeQualityScore ?? 0}
              />
              <ScoreProgressBar
                label="Overall Readiness"
                score={data?.readinessScore ?? 0}
              />
            </div>
            <p className="mt-4 text-xs text-slate-500">
              Pending skill recommendations: <strong className="text-slate-800">{data?.pendingRecommendations ?? 0}</strong>
            </p>
          </div>

          <div className="space-y-2.5">
            <Link
              to="/student/resume"
              className="flex items-center justify-between px-4 py-2.5 rounded-xl bg-indigo-600 text-white text-sm font-semibold hover:bg-indigo-700 transition"
            >
              <span className="flex items-center gap-2"><FileText className="w-4 h-4" /> Analyze Resume PDF</span>
              <ArrowRight className="w-4 h-4" />
            </Link>
            <Link
              to="/student/jobs"
              className="flex items-center justify-between px-4 py-2.5 rounded-xl bg-slate-100 text-slate-800 text-sm font-semibold hover:bg-slate-200 transition"
            >
              <span className="flex items-center gap-2"><Briefcase className="w-4 h-4" /> View Matched Jobs</span>
              <ArrowRight className="w-4 h-4" />
            </Link>
            <Link
              to="/student/interview"
              className="flex items-center justify-between px-4 py-2.5 rounded-xl bg-slate-100 text-slate-800 text-sm font-semibold hover:bg-slate-200 transition"
            >
              <span className="flex items-center gap-2"><Sparkles className="w-4 h-4" /> Practice Interview AI</span>
              <ArrowRight className="w-4 h-4" />
            </Link>
            <Link
              to="/student/recommendations"
              className="flex items-center justify-between px-4 py-2.5 rounded-xl bg-slate-100 text-slate-800 text-sm font-semibold hover:bg-slate-200 transition"
            >
              <span className="flex items-center gap-2"><BookOpen className="w-4 h-4" /> Open Skill Roadmap</span>
              <ArrowRight className="w-4 h-4" />
            </Link>
          </div>
        </div>
      </div>
    </AppLayout>
  );
}
