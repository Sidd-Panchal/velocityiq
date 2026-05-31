import React, { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import { Recommendation } from '../types';
import { 
  Sparkles, CheckCircle2, PlayCircle, ClipboardList, Clock, 
  ArrowUpRight, RefreshCw, AlertTriangle, ShieldAlert
} from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';

export const RecommendationsPage: React.FC = () => {
  const { user } = useAuth();
  const [recommendations, setRecommendations] = useState<Recommendation[]>([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchRecommendations = async (showSync = false) => {
    if (showSync) setRefreshing(true);
    else setLoading(true);
    setError(null);
    try {
      const devId = user?.developerId || 1;
      const response = await api.get(`/api/recommendations/${devId}`);
      setRecommendations(response.data);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to fetch recommendations.');
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  useEffect(() => {
    fetchRecommendations();
  }, [user]);

  const handleUpdateStatus = async (id: number, newStatus: string) => {
    try {
      const response = await api.put(`/api/recommendations/${id}/status?status=${newStatus}`);
      // Update local state
      setRecommendations((prev) => 
        prev.map((rec) => rec.id === id ? response.data : rec)
      );
    } catch (err) {
      console.error('Failed to update recommendation status', err);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[500px]">
        <div className="w-10 h-10 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin" />
      </div>
    );
  }

  if (error) {
    return (
      <div className="glass-panel max-w-xl mx-auto rounded-3xl p-8 text-center mt-12 border-rose-500/20">
        <ShieldAlert className="w-12 h-12 text-rose-500 mx-auto mb-4" />
        <h3 className="text-lg font-bold text-slate-800 dark:text-white">Recommendations Page Error</h3>
        <p className="text-sm text-slate-500 mt-2">{error}</p>
        <button
          onClick={() => fetchRecommendations()}
          className="mt-6 px-5 py-2.5 bg-indigo-600 text-white rounded-xl font-semibold hover:bg-indigo-500 transition-colors"
        >
          Retry Connection
        </button>
      </div>
    );
  }

  // Sort recommendations by Priority (High -> Medium -> Low)
  const sortedRecs = [...recommendations].sort((a, b) => {
    const priorityWeights = { HIGH: 3, MEDIUM: 2, LOW: 1 };
    return priorityWeights[b.priority] - priorityWeights[a.priority];
  });

  const getPriorityStyle = (priority: string) => {
    switch (priority.toUpperCase()) {
      case 'HIGH':
        return 'bg-rose-500/10 text-rose-500 border-rose-500/20';
      case 'MEDIUM':
        return 'bg-amber-500/10 text-amber-500 border-amber-500/20';
      default:
        return 'bg-blue-500/10 text-blue-500 border-blue-500/20';
    }
  };

  const getStatusIcon = (status: string) => {
    switch (status.toUpperCase()) {
      case 'RESOLVED':
        return <CheckCircle2 className="w-5 h-5 text-emerald-500" />;
      case 'IN_PROGRESS':
        return <PlayCircle className="w-5 h-5 text-indigo-500 animate-pulse" />;
      default:
        return <Clock className="w-5 h-5 text-slate-400 dark:text-slate-500" />;
    }
  };

  const getStatusLabel = (status: string) => {
    switch (status.toUpperCase()) {
      case 'RESOLVED':
        return 'Resolved';
      case 'IN_PROGRESS':
        return 'In Progress';
      default:
        return 'Pending';
    }
  };

  return (
    <div className="space-y-6">
      
      {/* Header Panel */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 border-b border-slate-200 dark:border-dark-border pb-5">
        <div>
          <h1 className="text-2xl font-extrabold font-display text-slate-800 dark:text-white tracking-tight">
            Personal SLA Recommendations
          </h1>
          <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
            Improvement tasks generated from Java Rule Engine analysis of metrics against SLAs.
          </p>
        </div>

        <button
          onClick={() => fetchRecommendations(true)}
          disabled={refreshing}
          className="self-start sm:self-center flex items-center gap-2 px-4 py-2.5 bg-white dark:bg-dark-card border border-slate-200 dark:border-dark-border hover:bg-slate-50 dark:hover:bg-dark-hover rounded-xl text-xs font-semibold text-slate-600 dark:text-slate-400 transition-colors disabled:opacity-50"
        >
          <RefreshCw className={`w-4 h-4 ${refreshing ? 'animate-spin' : ''}`} />
          Sync Rules Recommendations
        </button>
      </div>

      {/* Main recommendations grid */}
      <div className="grid grid-cols-1 gap-5">
        {sortedRecs.length === 0 ? (
          <div className="glass-panel rounded-3xl p-12 text-center max-w-xl mx-auto border-emerald-500/10">
            <div className="w-12 h-12 bg-emerald-500/10 rounded-full text-emerald-500 flex items-center justify-center mx-auto mb-4">
              <CheckCircle2 className="w-6 h-6" />
            </div>
            <h3 className="text-lg font-bold text-slate-800 dark:text-white">Zero Violations Found</h3>
            <p className="text-sm text-slate-500 dark:text-slate-400 mt-2">
              Outstanding! Your performance numbers satisfy all SLA parameters (Lead Time, Cycle Time, defect escape rates). Keep up the excellent work!
            </p>
          </div>
        ) : (
          <AnimatePresence>
            {sortedRecs.map((rec) => (
              <motion.div
                key={rec.id}
                layout
                initial={{ opacity: 0, y: 15 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, scale: 0.95 }}
                className={`glass-panel rounded-2xl p-6 border-slate-200/70 flex flex-col md:flex-row md:items-center justify-between gap-6 transition-all ${
                  rec.status === 'RESOLVED' ? 'opacity-60 saturate-50' : ''
                }`}
              >
                <div className="flex items-start gap-4">
                  <div className="mt-1">
                    {getStatusIcon(rec.status)}
                  </div>
                  <div className="space-y-2">
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="text-xs font-bold text-slate-800 dark:text-slate-200 capitalize">
                        {rec.ruleName.replace('_', ' ').toLowerCase()}
                      </span>
                      <span className={`px-2 py-0.5 text-[9px] font-bold rounded border ${getPriorityStyle(rec.priority)}`}>
                        {rec.priority}
                      </span>
                      <span className="text-[10px] text-slate-400 dark:text-slate-500">
                        • {getStatusLabel(rec.status)}
                      </span>
                    </div>
                    <p className="text-sm text-slate-700 dark:text-slate-300 leading-relaxed font-normal">
                      {rec.description}
                    </p>
                  </div>
                </div>

                {/* Status action buttons */}
                <div className="flex items-center gap-2 shrink-0 self-end md:self-center">
                  {rec.status === 'PENDING' && (
                    <button
                      onClick={() => handleUpdateStatus(rec.id, 'IN_PROGRESS')}
                      className="flex items-center gap-1.5 px-3.5 py-2 bg-indigo-500/10 text-indigo-500 hover:bg-indigo-500/20 border border-indigo-500/20 rounded-xl text-xs font-bold transition-all"
                    >
                      <PlayCircle className="w-4 h-4" />
                      Start Tracking
                    </button>
                  )}
                  {rec.status === 'IN_PROGRESS' && (
                    <button
                      onClick={() => handleUpdateStatus(rec.id, 'RESOLVED')}
                      className="flex items-center gap-1.5 px-3.5 py-2 bg-emerald-500/10 text-emerald-500 hover:bg-emerald-500/20 border border-emerald-500/20 rounded-xl text-xs font-bold transition-all"
                    >
                      <CheckCircle2 className="w-4 h-4" />
                      Mark Resolved
                    </button>
                  )}
                  {rec.status === 'RESOLVED' && (
                    <button
                      onClick={() => handleUpdateStatus(rec.id, 'PENDING')}
                      className="flex items-center gap-1.5 px-3.5 py-2 bg-slate-100 hover:bg-slate-200 dark:bg-dark-hover dark:hover:bg-dark-border text-slate-600 dark:text-slate-400 border border-slate-200 dark:border-dark-border rounded-xl text-xs font-bold transition-all"
                    >
                      <Clock className="w-4 h-4" />
                      Re-open Item
                    </button>
                  )}
                </div>
              </motion.div>
            ))}
          </AnimatePresence>
        )}
      </div>

    </div>
  );
};
