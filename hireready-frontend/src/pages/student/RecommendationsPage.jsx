import React, { useEffect, useState } from 'react';
import { BookOpen } from 'lucide-react';
import AppLayout from '../../components/common/AppLayout';
import StatusBadge from '../../components/common/StatusBadge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import { studentApi } from '../../api/studentApi';

export default function RecommendationsPage() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = () => studentApi.getRecommendations().then(setItems).finally(() => setLoading(false));
  useEffect(() => {
    load();
  }, []);

  const updateStatus = async (id, status) => {
    await studentApi.updateRecommendationStatus(id, status);
    load();
  };

  return (
    <AppLayout title="Skill Roadmap" subtitle="Personalized technologies to learn based on your target job skill gaps">
      {loading ? (
        <LoadingSpinner />
      ) : items.length === 0 ? (
        <EmptyState
          icon={BookOpen}
          title="No recommendations yet"
          description="Open Matched Jobs and click 'Add Gaps to Roadmap' on any job card to generate a personalized learning plan."
        />
      ) : (
        <div className="grid md:grid-cols-2 gap-4">
          {items.map((r) => (
            <div key={r.id} className="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm">
              <div className="flex items-start justify-between gap-2 mb-2">
                <div>
                  <h3 className="text-base font-bold text-slate-900">{r.skillName}</h3>
                  <p className="text-xs text-slate-500">{r.reason}</p>
                </div>
                <StatusBadge value={r.priority} />
              </div>
              <p className="text-xs text-slate-600 bg-slate-50 rounded-xl p-3 mt-3">{r.learningPlan}</p>
              <div className="mt-4 flex items-center justify-between gap-2">
                <StatusBadge value={r.status} />
                <div className="flex gap-1.5">
                  {['PENDING', 'IN_PROGRESS', 'COMPLETED'].map((st) => (
                    <button
                      key={st}
                      onClick={() => updateStatus(r.id, st)}
                      className={`px-2.5 py-1 rounded-lg text-[10px] font-bold border transition ${
                        r.status === st
                          ? 'bg-indigo-600 text-white border-indigo-600'
                          : 'bg-white text-slate-600 border-slate-200 hover:bg-slate-50'
                      }`}
                    >
                      {st.replace('_', ' ')}
                    </button>
                  ))}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </AppLayout>
  );
}
