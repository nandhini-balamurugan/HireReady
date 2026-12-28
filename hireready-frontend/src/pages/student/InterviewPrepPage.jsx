import React, { useEffect, useState } from 'react';
import { Sparkles, CheckCircle2, XCircle, Loader2, Eye, EyeOff } from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/axiosClient';

const TOPICS = ['Java', 'Python', 'SQL', 'React.js', 'Spring Boot', 'DBMS', 'OOP', 'Data Structures'];

export default function InterviewPrepPage() {
  const [questions, setQuestions] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [generating, setGenerating] = useState(false);
  const [error, setError] = useState('');
  const [expanded, setExpanded] = useState({});
  const [mcqResults, setMcqResults] = useState({});

  const [form, setForm] = useState({
    category: 'TECHNICAL',
    topic: 'Java',
    difficulty: 'MEDIUM',
    companyName: '',
    count: 2,
  });

  const load = async () => {
    try {
      const [qs, st] = await Promise.all([
        studentApi.getInterviewQuestions({}),
        studentApi.getInterviewStats(),
      ]);
      setQuestions(qs);
      setStats(st);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleGenerate = async (e) => {
    e.preventDefault();
    setError('');
    setGenerating(true);
    try {
      await studentApi.generateInterviewQuestions({
        category: form.category,
        topic: form.topic,
        difficulty: form.difficulty,
        companyName: form.companyName || null,
        count: Number(form.count),
      });
      await load();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setGenerating(false);
    }
  };

  const handleMcqAnswer = async (questionId, optionIndex) => {
    const letter = ['A', 'B', 'C', 'D'][optionIndex];
    try {
      const result = await studentApi.submitInterviewAttempt({
        questionId,
        studentAnswer: letter,
      });
      setMcqResults((prev) => ({ ...prev, [questionId]: result }));
      const st = await studentApi.getInterviewStats();
      setStats(st);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleConfidence = async (questionId, selfConfidence) => {
    try {
      const result = await studentApi.submitInterviewAttempt({
        questionId,
        selfConfidence,
      });
      setMcqResults((prev) => ({ ...prev, [questionId]: result }));
      const st = await studentApi.getInterviewStats();
      setStats(st);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  return (
    <AppLayout
      title="AI Interview & Aptitude Prep"
      subtitle="Generate technical, resume-based, company-specific, and aptitude practice questions"
    >
      {/* Stats bar */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 mb-6">
        <div className="bg-white rounded-2xl border border-slate-200 p-4">
          <p className="text-[11px] font-semibold uppercase text-slate-500">Total Attempts</p>
          <p className="text-2xl font-bold text-slate-900 mt-1">{stats?.totalAttempts ?? 0}</p>
        </div>
        <div className="bg-white rounded-2xl border border-slate-200 p-4">
          <p className="text-[11px] font-semibold uppercase text-slate-500">MCQ Accuracy</p>
          <p className="text-2xl font-bold text-emerald-600 mt-1">{stats?.mcqAccuracyPercent ?? 0}%</p>
        </div>
        <div className="bg-white rounded-2xl border border-slate-200 p-4">
          <p className="text-[11px] font-semibold uppercase text-slate-500">Average Score</p>
          <p className="text-2xl font-bold text-indigo-600 mt-1">{stats?.averageScore ?? 0}%</p>
        </div>
        <div className="bg-white rounded-2xl border border-slate-200 p-4">
          <p className="text-[11px] font-semibold uppercase text-slate-500">Question Bank</p>
          <p className="text-2xl font-bold text-slate-900 mt-1">{questions.length}</p>
        </div>
      </div>

      {/* Generator panel */}
      <form
        onSubmit={handleGenerate}
        className="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm mb-6 grid sm:grid-cols-5 gap-3 items-end"
      >
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Category</label>
          <select
            value={form.category}
            onChange={(e) => setForm({ ...form, category: e.target.value })}
            className="w-full px-3 py-2 rounded-xl border border-slate-300 text-sm bg-white"
          >
            <option value="TECHNICAL">Technical</option>
            <option value="RESUME_BASED">Resume Based</option>
            <option value="COMPANY_SPECIFIC">Company Specific</option>
            <option value="APTITUDE">Aptitude (MCQ)</option>
            <option value="LOGICAL_REASONING">Logical Reasoning</option>
          </select>
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Topic / Language</label>
          <select
            value={form.topic}
            onChange={(e) => setForm({ ...form, topic: e.target.value })}
            className="w-full px-3 py-2 rounded-xl border border-slate-300 text-sm bg-white"
          >
            {TOPICS.map((t) => (
              <option key={t} value={t}>{t}</option>
            ))}
          </select>
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Difficulty</label>
          <select
            value={form.difficulty}
            onChange={(e) => setForm({ ...form, difficulty: e.target.value })}
            className="w-full px-3 py-2 rounded-xl border border-slate-300 text-sm bg-white"
          >
            <option value="EASY">Easy</option>
            <option value="MEDIUM">Medium</option>
            <option value="HARD">Hard</option>
          </select>
        </div>
        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1">Company (optional)</label>
          <input
            type="text"
            placeholder="e.g. TechCorp"
            value={form.companyName}
            onChange={(e) => setForm({ ...form, companyName: e.target.value })}
            className="w-full px-3 py-2 rounded-xl border border-slate-300 text-sm"
          />
        </div>
        <button
          type="submit"
          disabled={generating}
          className="py-2.5 px-4 rounded-xl bg-indigo-600 text-white text-sm font-semibold hover:bg-indigo-700 disabled:opacity-60 flex items-center justify-center gap-2"
        >
          {generating ? <Loader2 className="w-4 h-4 animate-spin" /> : <Sparkles className="w-4 h-4" />}
          Generate AI
        </button>
      </form>

      {error && (
        <div className="mb-5 rounded-xl bg-rose-50 border border-rose-200 p-3.5 text-sm text-rose-700">{error}</div>
      )}

      {loading ? (
        <LoadingSpinner label="Loading question bank..." />
      ) : (
        <div className="space-y-4">
          {questions.map((q) => {
            const isOpen = !!expanded[q.id];
            const res = mcqResults[q.id];
            return (
              <div key={q.id} className="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
                <div className="flex flex-wrap items-center gap-2 mb-2">
                  <StatusBadge value={q.difficulty} />
                  <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-slate-100 text-slate-700">
                    {q.topic}
                  </span>
                  <span className="px-2.5 py-0.5 rounded-full text-xs font-medium bg-indigo-50 text-indigo-700">
                    {q.category.replace(/_/g, ' ')}
                  </span>
                  {q.companyName && (
                    <span className="px-2.5 py-0.5 rounded-full text-xs font-medium bg-amber-50 text-amber-800">
                      {q.companyName}
                    </span>
                  )}
                  <span className="ml-auto text-[10px] font-semibold uppercase text-slate-400">
                    {q.source}
                  </span>
                </div>

                <p className="text-sm font-semibold text-slate-900">{q.questionText}</p>

                {q.options?.length > 0 && (
                  <div className="grid sm:grid-cols-2 gap-2 mt-3">
                    {q.options.map((opt, idx) => {
                      const letter = ['A', 'B', 'C', 'D'][idx];
                      return (
                        <button
                          key={letter}
                          type="button"
                          onClick={() => handleMcqAnswer(q.id, idx)}
                          className="text-left px-3.5 py-2 rounded-xl border border-slate-200 hover:border-indigo-400 hover:bg-indigo-50/40 text-xs font-medium transition"
                        >
                          <strong className="text-indigo-600 mr-1.5">{letter}.</strong>
                          {opt}
                        </button>
                      );
                    })}
                  </div>
                )}

                {res && (
                  <div
                    className={`mt-3 rounded-xl p-3 text-xs flex items-start gap-2 ${
                      res.isCorrect === false
                        ? 'bg-rose-50 border border-rose-200 text-rose-800'
                        : 'bg-emerald-50 border border-emerald-200 text-emerald-800'
                    }`}
                  >
                    {res.isCorrect === false ? (
                      <XCircle className="w-4 h-4 shrink-0 mt-0.5" />
                    ) : (
                      <CheckCircle2 className="w-4 h-4 shrink-0 mt-0.5" />
                    )}
                    <span>{res.feedback}</span>
                  </div>
                )}

                <div className="mt-4 flex flex-wrap items-center gap-2 pt-3 border-t border-slate-100">
                  <button
                    onClick={() => setExpanded((p) => ({ ...p, [q.id]: !p[q.id] }))}
                    className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold text-indigo-600 hover:bg-indigo-50"
                  >
                    {isOpen ? <EyeOff className="w-3.5 h-3.5" /> : <Eye className="w-3.5 h-3.5" />}
                    {isOpen ? 'Hide Answer' : 'View Answer & Explanation'}
                  </button>
                  {(!q.options || q.options.length === 0) && (
                    <div className="ml-auto flex items-center gap-1.5">
                      <span className="text-[11px] text-slate-500 mr-1">Confidence:</span>
                      {['LOW', 'MEDIUM', 'HIGH'].map((lvl) => (
                        <button
                          key={lvl}
                          onClick={() => handleConfidence(q.id, lvl)}
                          className="px-2 py-1 rounded-md border border-slate-200 text-[10px] font-bold text-slate-600 hover:bg-indigo-50 hover:text-indigo-700"
                        >
                          {lvl}
                        </button>
                      ))}
                    </div>
                  )}
                </div>

                {isOpen && (
                  <div className="mt-3 rounded-xl bg-slate-50 border border-slate-200 p-4 text-xs space-y-1.5">
                    <p className="text-slate-800">
                      <strong>Answer:</strong> {q.sampleAnswer}
                    </p>
                    {q.explanation && (
                      <p className="text-slate-600">
                        <strong>Explanation:</strong> {q.explanation}
                      </p>
                    )}
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}
    </AppLayout>
  );
}
