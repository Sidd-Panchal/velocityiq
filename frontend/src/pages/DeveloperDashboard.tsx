import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import api from '../services/api';
import { DeveloperDashboardData } from '../types';
import { KPICard } from '../components/KPICard';
import { HealthGauge } from '../components/HealthGauge';
import { TimelineWidget } from '../components/TimelineWidget';
import { 
  AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  BarChart, Bar, Legend
} from 'recharts';
import { 
  Cpu, AlertTriangle, Play, Sparkles, CheckCircle, RefreshCw, FileText,
  Activity, Zap, ShieldAlert
} from 'lucide-react';
import { motion } from 'framer-motion';

export const DeveloperDashboard: React.FC = () => {
  const { developerId } = useParams<{ developerId: string }>();
  const [data, setData] = useState<DeveloperDashboardData | null>(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchDashboardData = async (showRefreshIndicator = false) => {
    if (showRefreshIndicator) setRefreshing(true);
    else setLoading(true);
    setError(null);
    try {
      const id = developerId || '1';
      const response = await api.get(`/api/dashboard/${id}`);
      setData(response.data);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to fetch dashboard metrics.');
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  useEffect(() => {
    fetchDashboardData();
  }, [developerId]);

  const handleRefreshAI = async () => {
    setRefreshing(true);
    try {
      const id = developerId || '1';
      const response = await api.post('/api/ai/analyze', { developerId: parseInt(id) });
      // Update local AI Insight state
      if (data) {
        setData({
          ...data,
          aiInsight: response.data
        });
      }
    } catch (err) {
      console.error('Failed to trigger AI insight analysis', err);
    } finally {
      setRefreshing(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[500px]">
        <div className="w-10 h-10 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin" />
      </div>
    );
  }

  if (error || !data) {
    return (
      <div className="glass-panel max-w-xl mx-auto rounded-3xl p-8 text-center mt-12 border-rose-500/20">
        <ShieldAlert className="w-12 h-12 text-rose-500 mx-auto mb-4" />
        <h3 className="text-lg font-bold text-slate-800 dark:text-white">Dashboard Error</h3>
        <p className="text-sm text-slate-500 mt-2">{error || 'Unable to connect to the database metrics server.'}</p>
        <button
          onClick={() => fetchDashboardData()}
          className="mt-6 px-5 py-2.5 bg-indigo-600 text-white rounded-xl font-semibold hover:bg-indigo-500 transition-colors"
        >
          Retry Connection
        </button>
      </div>
    );
  }

  const { metrics, recommendations, aiInsight, trends, rootCauseTimeline } = data;

  // Determine KPI statuses based on Java rule targets
  const getLeadTimeStatus = (v: number) => (v > 10 ? 'danger' : v > 5 ? 'warning' : 'success');
  const getCycleTimeStatus = (v: number) => (v > 14 ? 'danger' : v > 7 ? 'warning' : 'success');
  const getBugRateStatus = (v: number) => (v > 15 ? 'danger' : v > 8 ? 'warning' : 'success');
  const getDeployFreqStatus = (v: number) => (v < 4 ? 'warning' : 'success');
  const getPRThroughputStatus = (v: number) => (v < 10 ? 'warning' : 'success');

  const getPriorityColor = (p: string) => {
    switch (p.toUpperCase()) {
      case 'HIGH': return 'text-rose-500 bg-rose-500/10 border-rose-500/20';
      case 'MEDIUM': return 'text-amber-500 bg-amber-500/10 border-amber-500/20';
      default: return 'text-emerald-500 bg-emerald-500/10 border-emerald-500/20';
    }
  };

  return (
    <div className="space-y-6">
      
      {/* Upper Title Panel */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 border-b border-slate-200 dark:border-dark-border pb-5">
        <div>
          <div className="flex items-center gap-2">
            <h1 className="text-2xl font-extrabold font-display text-slate-800 dark:text-white tracking-tight">
              Developer Insights
            </h1>
            <span className="px-2 py-0.5 text-[10px] font-bold bg-indigo-500/10 text-indigo-500 dark:text-indigo-400 border border-indigo-500/20 rounded-md capitalize">
              {data.developerTeam}
            </span>
          </div>
          <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
            Tracking metrics for <span className="font-semibold text-slate-700 dark:text-slate-300">{data.developerName}</span> ({data.developerRole})
          </p>
        </div>

        <div className="flex items-center gap-3 shrink-0">
          <button
            onClick={() => fetchDashboardData(true)}
            disabled={refreshing}
            className="p-2.5 bg-white dark:bg-dark-card border border-slate-200 dark:border-dark-border rounded-xl text-slate-600 dark:text-slate-400 hover:bg-slate-50 dark:hover:bg-dark-hover transition-colors disabled:opacity-50"
            title="Refresh Data"
          >
            <RefreshCw className={`w-4 h-4 ${refreshing ? 'animate-spin' : ''}`} />
          </button>
          <button
            onClick={handleRefreshAI}
            disabled={refreshing}
            className="flex items-center gap-2 px-4 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white rounded-xl text-xs font-bold shadow-lg shadow-indigo-600/15 transition-all disabled:opacity-50"
          >
            <Sparkles className="w-4 h-4" />
            Analyze with AI
          </button>
        </div>
      </div>

      {/* KPI Panel Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-5">
        <KPICard
          title="Lead Time for Changes"
          value={metrics.leadTimeDays}
          unit="days"
          targetText="Target SLA: < 10 days"
          status={getLeadTimeStatus(metrics.leadTimeDays)}
          iconName="Clock"
        />
        <KPICard
          title="Cycle Time"
          value={metrics.cycleTimeDays}
          unit="days"
          targetText="Target SLA: < 14 days"
          status={getCycleTimeStatus(metrics.cycleTimeDays)}
          iconName="Zap"
        />
        <KPICard
          title="Bug Rate"
          value={`${metrics.bugRatePercent}%`}
          unit=""
          targetText="Target SLA: < 15%"
          status={getBugRateStatus(metrics.bugRatePercent)}
          iconName="AlertTriangle"
        />
        <KPICard
          title="Deployment Frequency"
          value={metrics.deploymentFrequencyPerMonth}
          unit="/ mo"
          targetText="Target SLA: >= 4/mo"
          status={getDeployFreqStatus(metrics.deploymentFrequencyPerMonth)}
          iconName="Activity"
        />
        <KPICard
          title="PR Throughput"
          value={metrics.prThroughputPerMonth}
          unit="PRs"
          targetText="Target SLA: >= 10/mo"
          status={getPRThroughputStatus(metrics.prThroughputPerMonth)}
          iconName="GitMerge"
        />
      </div>

      {/* Middle row: Health Index & AI Insights */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        
        {/* Productivity Health Panel */}
        <div className="glass-panel rounded-2xl p-6 flex flex-col justify-between">
          <div className="flex items-center justify-between border-b border-slate-200 dark:border-dark-border pb-3.5">
            <h3 className="text-sm font-bold text-slate-800 dark:text-white uppercase tracking-wider">
              Health Index
            </h3>
            <Activity className="w-4 h-4 text-indigo-500" />
          </div>
          <div className="flex-1 flex items-center justify-center py-6">
            <HealthGauge score={metrics.healthScore} />
          </div>
          <div className="bg-slate-100/50 dark:bg-dark-card/30 rounded-xl p-3 border border-slate-200/50 dark:border-dark-border/50 text-center">
            <p className="text-xs text-slate-500 dark:text-slate-400">
              Composite index computed from Lead Time, Cycle Time, defect escape rates, and deployment frequencies.
            </p>
          </div>
        </div>

        {/* AI Analysis Panel */}
        <div className="lg:col-span-2 glass-panel rounded-2xl p-6 flex flex-col">
          <div className="flex items-center justify-between border-b border-slate-200 dark:border-dark-border pb-3.5">
            <div className="flex items-center gap-2">
              <Sparkles className="w-5 h-5 text-indigo-500" />
              <h3 className="text-sm font-bold text-slate-800 dark:text-white uppercase tracking-wider">
                AI Productivity Insights (DeepSeek-r1)
              </h3>
            </div>
            <span className={`px-2 py-0.5 text-[10px] font-bold rounded border ${getPriorityColor(aiInsight.priority)}`}>
              Priority: {aiInsight.priority}
            </span>
          </div>

          <div className="flex-1 space-y-4 mt-4 overflow-y-auto max-h-[300px] pr-1">
            <div>
              <h4 className="text-xs font-bold text-slate-400 dark:text-slate-500 uppercase tracking-wider">
                Executive Summary
              </h4>
              <p className="text-sm text-slate-700 dark:text-slate-300 mt-1.5 leading-relaxed font-normal">
                {aiInsight.summary}
              </p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <h4 className="text-xs font-bold text-rose-500 dark:text-rose-400 uppercase tracking-wider flex items-center gap-1.5">
                  <AlertTriangle className="w-3.5 h-3.5" />
                  Likely Root Causes
                </h4>
                <ul className="mt-2 space-y-1">
                  {aiInsight.rootCauses.map((cause, idx) => (
                    <li key={idx} className="text-xs text-slate-600 dark:text-slate-400 flex items-start gap-2 leading-relaxed">
                      <span className="text-indigo-500 mt-1">•</span>
                      {cause}
                    </li>
                  ))}
                </ul>
              </div>

              <div>
                <h4 className="text-xs font-bold text-amber-500 uppercase tracking-wider flex items-center gap-1.5">
                  <ShieldAlert className="w-3.5 h-3.5" />
                  Identified Risks
                </h4>
                <ul className="mt-2 space-y-1">
                  {aiInsight.risks.map((risk, idx) => (
                    <li key={idx} className="text-xs text-slate-600 dark:text-slate-400 flex items-start gap-2 leading-relaxed">
                      <span className="text-indigo-500 mt-1">•</span>
                      {risk}
                    </li>
                  ))}
                </ul>
              </div>
            </div>

            <div>
              <h4 className="text-xs font-bold text-indigo-500 dark:text-indigo-400 uppercase tracking-wider flex items-center gap-1.5">
                <CheckCircle className="w-3.5 h-3.5" />
                Actionable AI Suggestions
              </h4>
              <ul className="mt-2 space-y-1">
                {aiInsight.recommendations.map((rec, idx) => (
                  <li key={idx} className="text-xs text-slate-600 dark:text-slate-400 flex items-start gap-2 leading-relaxed font-medium">
                    <span className="text-emerald-500 mt-1">✔</span>
                    {rec}
                  </li>
                ))}
              </ul>
            </div>
          </div>
        </div>

      </div>

      {/* Historical charts & timeline */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        
        {/* Trend chart Panel */}
        <div className="lg:col-span-2 glass-panel rounded-2xl p-6">
          <h3 className="text-sm font-bold text-slate-800 dark:text-white uppercase tracking-wider border-b border-slate-200 dark:border-dark-border pb-3.5">
            Historical Performance Trends (6 Months)
          </h3>
          <div className="w-full h-80 mt-6">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={trends} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
                <defs>
                  <linearGradient id="colorLead" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#6366F1" stopOpacity={0.2}/>
                    <stop offset="95%" stopColor="#6366F1" stopOpacity={0}/>
                  </linearGradient>
                  <linearGradient id="colorCycle" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#3B82F6" stopOpacity={0.2}/>
                    <stop offset="95%" stopColor="#3B82F6" stopOpacity={0}/>
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#E2E8F0" className="dark:stroke-dark-border" />
                <XAxis dataKey="month" stroke="#94A3B8" fontSize={11} tickLine={false} axisLine={false} />
                <YAxis stroke="#94A3B8" fontSize={11} tickLine={false} axisLine={false} />
                <Tooltip
                  contentStyle={{
                    backgroundColor: '#1E293B',
                    borderColor: '#334155',
                    borderRadius: '12px',
                    color: '#FFF',
                  }}
                />
                <Legend iconType="circle" wrapperStyle={{ fontSize: '12px', paddingTop: '10px' }} />
                <Area type="monotone" name="Lead Time (Days)" dataKey="leadTimeDays" stroke="#6366F1" strokeWidth={2} fillOpacity={1} fill="url(#colorLead)" />
                <Area type="monotone" name="Cycle Time (Days)" dataKey="cycleTimeDays" stroke="#3B82F6" strokeWidth={2} fillOpacity={1} fill="url(#colorCycle)" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Root Cause Timeline Panel */}
        <div className="glass-panel rounded-2xl p-6">
          <h3 className="text-sm font-bold text-slate-800 dark:text-white uppercase tracking-wider border-b border-slate-200 dark:border-dark-border pb-3.5 mb-4">
            Root Cause Timeline
          </h3>
          <TimelineWidget timeline={rootCauseTimeline} />
        </div>

      </div>

    </div>
  );
};
