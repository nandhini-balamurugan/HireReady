import React from 'react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
  Cell,
} from 'recharts';

const COLORS = ['#4f46e5', '#6366f1', '#0ea5e9', '#10b981', '#f59e0b', '#f43f5e'];

export function SimpleBarChart({ data, dataKey = 'value', nameKey = 'name', height = 250 }) {
  if (!data || data.length === 0) {
    return (
      <div className="h-[220px] flex items-center justify-center text-sm text-slate-400">
        No chart data yet
      </div>
    );
  }
  return (
    <ResponsiveContainer width="100%" height={height}>
      <BarChart data={data} margin={{ top: 8, right: 8, left: -20, bottom: 4 }}>
        <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" vertical={false} />
        <XAxis dataKey={nameKey} tick={{ fontSize: 11, fill: '#64748b' }} axisLine={false} tickLine={false} />
        <YAxis allowDecimals={false} tick={{ fontSize: 11, fill: '#64748b' }} axisLine={false} tickLine={false} />
        <Tooltip
          contentStyle={{ borderRadius: 12, border: '1px solid #e2e8f0', fontSize: 12 }}
        />
        <Bar dataKey={dataKey} radius={[8, 8, 0, 0]} maxBarSize={48}>
          {data.map((_, idx) => (
            <Cell key={idx} fill={COLORS[idx % COLORS.length]} />
          ))}
        </Bar>
      </BarChart>
    </ResponsiveContainer>
  );
}

export function ScoreProgressBar({ score = 0, label }) {
  const num = Math.max(0, Math.min(100, Math.round(Number(score) || 0)));
  const color =
    num >= 75 ? 'bg-emerald-500' : num >= 50 ? 'bg-indigo-500' : num >= 30 ? 'bg-amber-500' : 'bg-rose-500';
  return (
    <div>
      {label && (
        <div className="flex justify-between text-xs font-medium text-slate-600 mb-1">
          <span>{label}</span>
          <span className="font-bold text-slate-900">{num}%</span>
        </div>
      )}
      <div className="w-full h-2.5 bg-slate-100 rounded-full overflow-hidden">
        <div className={`h-full rounded-full transition-all duration-500 ${color}`} style={{ width: `${num}%` }} />
      </div>
    </div>
  );
}
