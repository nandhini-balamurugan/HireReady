import React from 'react';

const STYLES = {
  OPEN: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  APPROVED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  SELECTED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  COMPLETED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  SHORTLISTED: 'bg-indigo-50 text-indigo-700 border-indigo-200',
  INTERVIEW_SCHEDULED: 'bg-violet-50 text-violet-700 border-violet-200',
  IN_PROGRESS: 'bg-sky-50 text-sky-700 border-sky-200',
  UNDER_REVIEW: 'bg-sky-50 text-sky-700 border-sky-200',
  APPLIED: 'bg-slate-100 text-slate-700 border-slate-200',
  PENDING: 'bg-amber-50 text-amber-700 border-amber-200',
  MEDIUM: 'bg-amber-50 text-amber-700 border-amber-200',
  EASY: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  HARD: 'bg-rose-50 text-rose-700 border-rose-200',
  HIGH: 'bg-rose-50 text-rose-700 border-rose-200',
  LOW: 'bg-slate-100 text-slate-600 border-slate-200',
  REJECTED: 'bg-rose-50 text-rose-700 border-rose-200',
  CLOSED: 'bg-slate-100 text-slate-600 border-slate-200',
  REMOVED: 'bg-rose-50 text-rose-700 border-rose-200',
  DRAFT: 'bg-amber-50 text-amber-700 border-amber-200',
};

export default function StatusBadge({ value }) {
  if (!value) return null;
  const label = String(value).replace(/_/g, ' ');
  return (
    <span
      className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold border whitespace-nowrap ${
        STYLES[value] || 'bg-slate-100 text-slate-700 border-slate-200'
      }`}
    >
      {label}
    </span>
  );
}
