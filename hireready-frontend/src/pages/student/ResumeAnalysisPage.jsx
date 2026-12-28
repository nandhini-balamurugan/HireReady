import React, { useEffect, useState } from 'react';
import {
  UploadCloud,
  FileText,
  Download,
  CheckCircle2,
  AlertTriangle,
  Lightbulb,
  Loader2,
} from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import { ScoreProgressBar } from '../../components/charts/Charts';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function ResumeAnalysisPage() {
  const [resumes, setResumes] = useState([]);
  const [selected, setSelected] = useState(null);
  const [loading, setLoading] = useState(true);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState('');

  const load = async () => {
    try {
      const list = await studentApi.getResumes();
      setResumes(list);
      setSelected(list[0] || null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleUpload = async (file) => {
    if (!file) return;
    setError('');
    setUploading(true);
    try {
      const uploaded = await studentApi.uploadResume(file);
      await load();
      setSelected(uploaded);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to analyze resume PDF'));
    } finally {
      setUploading(false);
    }
  };

  if (loading) {
    return (
      <AppLayout title="AI Resume Analysis">
        <LoadingSpinner label="Loading resume insights..." />
      </AppLayout>
    );
  }

  const report = selected?.qualityReport || {};

  return (
    <AppLayout
      title="AI Resume Analysis"
      subtitle="Upload a text-selectable PDF resume to extract skills, sections, and an actionable quality report"
    >
      {/* Upload zone */}
      <label className="block mb-6 rounded-2xl border-2 border-dashed border-indigo-300 bg-indigo-50/40 hover:bg-indigo-50 transition p-8 text-center cursor-pointer">
        <input
          type="file"
          accept=".pdf,application/pdf"
          className="hidden"
          onChange={(e) => handleUpload(e.target.files?.[0])}
        />
        <div className="mx-auto w-12 h-12 rounded-2xl bg-indigo-100 text-indigo-600 flex items-center justify-center mb-3">
          {uploading ? <Loader2 className="w-6 h-6 animate-spin" /> : <UploadCloud className="w-6 h-6" />}
        </div>
        <p className="text-sm font-bold text-slate-900">
          {uploading ? 'Extracting text & analyzing skills...' : 'Click to upload your resume (PDF, max 5 MB)'}
        </p>
        <p className="text-xs text-slate-500 mt-1">
          Validates PDF header automatically • Replaces active resume for job matching
        </p>
      </label>

      {error && (
        <div className="mb-6 rounded-xl bg-rose-50 border border-rose-200 p-3.5 text-sm text-rose-700">
          {error}
        </div>
      )}

      {!selected ? (
        <EmptyState
          icon={FileText}
          title="No resume analyzed yet"
          description="Upload your PDF resume above to unlock automated skill extraction, quality scoring, and intelligent job matching."
        />
      ) : (
        <div className="grid lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2 space-y-6">
            {/* Quality overview */}
            <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
              <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
                <div>
                  <h2 className="text-base font-bold text-slate-900">{selected.originalFilename}</h2>
                  <p className="text-xs text-slate-500">
                    Analysis Source: <span className="font-semibold">{selected.analysisSource}</span> •{' '}
                    {Math.round((selected.fileSizeBytes || 0) / 1024)} KB • {report.wordCount || 0} words
                  </p>
                </div>
                <button
                  onClick={() => studentApi.downloadResume(selected.id, selected.originalFilename)}
                  className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border border-slate-200 text-xs font-semibold text-slate-700 hover:bg-slate-50"
                >
                  <Download className="w-3.5 h-3.5" /> Download PDF
                </button>
              </div>
              <ScoreProgressBar label="Overall Resume Quality Score" score={selected.qualityScore ?? 0} />

              <div className="grid sm:grid-cols-3 gap-4 mt-6">
                <div className="rounded-xl bg-emerald-50/70 border border-emerald-100 p-4">
                  <h3 className="text-xs font-bold text-emerald-800 flex items-center gap-1.5 mb-2">
                    <CheckCircle2 className="w-4 h-4" /> Strengths
                  </h3>
                  <ul className="space-y-1.5 text-xs text-emerald-900">
                    {(report.strengths || []).length > 0 ? (
                      report.strengths.map((s, i) => <li key={i}>• {s}</li>)
                    ) : (
                      <li className="text-emerald-700/70">Add more details to highlight strengths.</li>
                    )}
                  </ul>
                </div>
                <div className="rounded-xl bg-amber-50/70 border border-amber-100 p-4">
                  <h3 className="text-xs font-bold text-amber-800 flex items-center gap-1.5 mb-2">
                    <AlertTriangle className="w-4 h-4" /> Weaknesses
                  </h3>
                  <ul className="space-y-1.5 text-xs text-amber-900">
                    {(report.weaknesses || []).length > 0 ? (
                      report.weaknesses.map((w, i) => <li key={i}>• {w}</li>)
                    ) : (
                      <li className="text-amber-700/70">No critical gaps detected!</li>
                    )}
                  </ul>
                </div>
                <div className="rounded-xl bg-indigo-50/70 border border-indigo-100 p-4">
                  <h3 className="text-xs font-bold text-indigo-800 flex items-center gap-1.5 mb-2">
                    <Lightbulb className="w-4 h-4" /> Suggestions
                  </h3>
                  <ul className="space-y-1.5 text-xs text-indigo-900">
                    {(report.suggestions || []).length > 0 ? (
                      report.suggestions.map((s, i) => <li key={i}>• {s}</li>)
                    ) : (
                      <li className="text-indigo-700/70">Your resume looks well optimized!</li>
                    )}
                  </ul>
                </div>
              </div>
            </div>

            {/* Extracted skills */}
            <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
              <h2 className="text-base font-bold text-slate-900 mb-3">
                Extracted Technical Skills ({selected.skills?.length || 0})
              </h2>
              {selected.skills?.length > 0 ? (
                <div className="flex flex-wrap gap-2">
                  {selected.skills.map((s) => (
                    <span
                      key={s.id}
                      className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-semibold bg-indigo-50 text-indigo-700 border border-indigo-200"
                    >
                      {s.skillName}
                      <span className="text-[10px] font-normal text-indigo-500">({s.category})</span>
                    </span>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-slate-500">No catalog skills matched. Ensure your PDF has selectable text.</p>
              )}
            </div>

            {/* Parsed sections */}
            <div className="grid sm:grid-cols-2 gap-4">
              {[
                { label: 'Education', items: selected.education },
                { label: 'Projects', items: selected.projects },
                { label: 'Experience', items: selected.experience },
                { label: 'Certifications', items: selected.certifications },
              ].map((sec) => (
                <div key={sec.label} className="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
                  <h3 className="text-sm font-bold text-slate-900 mb-2">{sec.label}</h3>
                  {Array.isArray(sec.items) && sec.items.length > 0 ? (
                    <ul className="space-y-1 text-xs text-slate-600">
                      {sec.items.map((line, idx) => (
                        <li key={idx}>• {line}</li>
                      ))}
                    </ul>
                  ) : (
                    <p className="text-xs text-slate-400">No items detected under this heading.</p>
                  )}
                </div>
              ))}
            </div>
          </div>

          {/* Resume history sidebar */}
          <div className="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm h-fit">
            <h2 className="text-sm font-bold text-slate-900 mb-3">Upload History</h2>
            <div className="space-y-2">
              {resumes.map((r) => (
                <button
                  key={r.id}
                  onClick={() => setSelected(r)}
                  className={`w-full text-left p-3 rounded-xl border transition ${
                    selected.id === r.id
                      ? 'border-indigo-300 bg-indigo-50/70'
                      : 'border-slate-200 hover:bg-slate-50'
                  }`}
                >
                  <div className="flex items-center justify-between gap-2">
                    <p className="text-xs font-semibold text-slate-900 truncate">{r.originalFilename}</p>
                    {r.isActive && (
                      <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-emerald-100 text-emerald-700">
                        Active
                      </span>
                    )}
                  </div>
                  <p className="text-[11px] text-slate-500 mt-1">
                    Score: {r.qualityScore ?? 0}/100 • {r.skills?.length || 0} skills
                  </p>
                </button>
              ))}
            </div>
          </div>
        </div>
      )}
    </AppLayout>
  );
}
