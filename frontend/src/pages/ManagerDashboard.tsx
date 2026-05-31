import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import { TeamSummary } from '../types';
import { HealthGauge } from '../components/HealthGauge';
import { 
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  Legend, LineChart, Line
} from 'recharts';
import { 
  Users, Activity, Bug, CloudLightning, ArrowRight, ShieldAlert,
  AlertOctagon, CheckCircle2, RefreshCw, BarChart3, TrendingUp
} from 'lucide-react';
import { motion } from 'framer-motion';

export const ManagerDashboard: React.FC = () => {
  const [data, setData] = useState<TeamSummary | null>(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const navigate = useNavigate();

  const fetchTeamSummary = async (showRefresh = false) => {
    if (showRefresh) setRefreshing(true);
    else setLoading(true);
    setError(null);
    try {
      const response = await api.get('/api/team/summary');
      setData(response.data);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to fetch team operations data.');
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  useEffect(() => {
    fetchTeamSummary();
  }, []);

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
        <h3 className="text-lg font-bold text-slate-800 dark:text-white">Manager Dashboard Error</h3>
        <p className="text-sm text-slate-500 mt-2">{error || 'Unable to connect to the database metrics server.'}</p>
        <button
          onClick={() => fetchTeamSummary()}
          className="mt-6 px-5 py-2.5 bg-indigo-600 text-white rounded-xl font-semibold hover:bg-indigo-500 transition-colors"
        >
          Retry Connection
        </button>
      </div>
    );
  }

  const {
    teamName,
    teamHealthScore,
    averageLeadTimeDays,
    averageCycleTimeDays,
    averageBugRatePercent,
    totalCompletedIssues,
    totalMergedPRs,
    totalProductionBugs,
    developers,
    healthTrends,
    bottlenecks,
    aiTeamSummary
  } = data;

  const getHealthColor = (score: number) => {
    if (score >= 80) return 'text-emerald-500';
    if (score >= 60) return 'text-amber-500';
    return 'text-rose-500';
  };

  const getHealthBg = (score: number) => {
    if (score >= 80) return 'bg-emerald-500/10 text-emerald-500 border-emerald-500/20';
    if (score >= 60) return 'bg-amber-500/10 text-amber-500 border-amber-500/20';
    return 'bg-rose-500/10 text-rose-500 border-rose-500/20';
  };

  return (
    <div className="space-y-6">
      
      {/* Title Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 border-b border-slate-200 dark:border-dark-border pb-5">
        <div>
          <div className="flex items-center gap-2">
            <h1 className="text-2xl font-extrabold font-display text-slate-800 dark:text-white tracking-tight">
              Manager Health Insights
            </h1>
            <span className="px-2.5 py-0.5 text-xs font-semibold bg-indigo-500/10 text-indigo-500 dark:text-indigo-400 border border-indigo-500/20 rounded-md">
              Engineering Hub
            </span>
          </div>
          <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
            Aggregated diagnostics report for <span className="font-semibold text-slate-700 dark:text-slate-300">{teamName}</span>
          </p>
        </div>

        <button
          onClick={() => fetchTeamSummary(true)}
          disabled={refreshing}
          className="self-start sm:self-center flex items-center gap-2 px-4 py-2.5 bg-white dark:bg-dark-card border border-slate-200 dark:border-dark-border hover:bg-slate-50 dark:hover:bg-dark-hover rounded-xl text-xs font-semibold text-slate-600 dark:text-slate-400 transition-colors disabled:opacity-50"
        >
          <RefreshCw className={`w-4 h-4 ${refreshing ? 'animate-spin' : ''}`} />
          Sync Team Metrics
        </button>
      </div>

      {/* Team Aggregated Count Row */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-5">
        <div className="glass-panel rounded-2xl p-5 border-slate-200/60">
          <div className="flex items-center justify-between text-slate-400">
            <span className="text-xs font-medium uppercase tracking-wider">Completed Work</span>
            <CheckCircle2 className="w-5 h-5 text-indigo-500" />
          </div>
          <p className="text-2xl font-bold font-display text-slate-900 dark:text-white mt-3">
            {totalCompletedIssues} <span className="text-xs text-slate-400 font-semibold">Issues</span>
          </p>
          <p className="text-[10px] text-slate-400 mt-1.5">Across all sprint cycles</p>
        </div>

        <div className="glass-panel rounded-2xl p-5 border-slate-200/60">
          <div className="flex items-center justify-between text-slate-400">
            <span className="text-xs font-medium uppercase tracking-wider">Merged Changes</span>
            <Users className="w-5 h-5 text-indigo-500" />
          </div>
          <p className="text-2xl font-bold font-display text-slate-900 dark:text-white mt-3">
            {totalMergedPRs} <span className="text-xs text-slate-400 font-semibold">PRs</span>
          </p>
          <p className="text-[10px] text-slate-400 mt-1.5">Integrated changesets</p>
        </div>

        <div className="glass-panel rounded-2xl p-5 border-slate-200/60">
          <div className="flex items-center justify-between text-slate-400">
            <span className="text-xs font-medium uppercase tracking-wider">Escaped Defects</span>
            <Bug className="w-5 h-5 text-rose-500" />
          </div>
          <p className="text-2xl font-bold font-display text-rose-500 mt-3">
            {totalProductionBugs} <span className="text-xs text-slate-400 font-semibold">Bugs</span>
          </p>
          <p className="text-[10px] text-slate-400 mt-1.5">Reported from production</p>
        </div>

        <div className="glass-panel rounded-2xl p-5 border-slate-200/60">
          <div className="flex items-center justify-between text-slate-400">
            <span className="text-xs font-medium uppercase tracking-wider">Cycle Average</span>
            <Activity className="w-5 h-5 text-emerald-500" />
          </div>
          <p className="text-2xl font-bold font-display text-slate-900 dark:text-white mt-3">
            {averageCycleTimeDays} <span className="text-xs text-slate-400 font-semibold">days</span>
          </p>
          <p className="text-[10px] text-slate-400 mt-1.5">SLA limit: &lt; 14 days</p>
        </div>
      </div>

      {/* Middle row: Team Score & AI Operations summary */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        
        {/* Circle Score */}
        <div className="glass-panel rounded-2xl p-6 flex flex-col justify-between">
          <h3 className="text-xs font-bold text-slate-800 dark:text-white uppercase tracking-wider border-b border-slate-200 dark:border-dark-border pb-3.5">
            Team Health index
          </h3>
          <div className="flex-1 flex items-center justify-center py-4">
            <HealthGauge score={teamHealthScore} size={170} />
          </div>
          <div className="bg-slate-100/50 dark:bg-dark-card/30 rounded-xl p-3 border border-slate-200/50 dark:border-dark-border/50 text-center">
            <p className="text-xs text-slate-400">
              Aggregated operational benchmark scoring metrics across all developer registries.
            </p>
          </div>
        </div>

        {/* AI Operations Summary */}
        <div className="lg:col-span-2 glass-panel rounded-2xl p-6 flex flex-col justify-between">
          <div>
            <div className="flex items-center gap-2 border-b border-slate-200 dark:border-dark-border pb-3.5">
              <TrendingUp className="w-5 h-5 text-indigo-500" />
              <h3 className="text-sm font-bold text-slate-800 dark:text-white uppercase tracking-wider">
                AI Executive Summary (Ops Analyst)
              </h3>
            </div>
            <p className="text-sm text-slate-700 dark:text-slate-300 mt-5 leading-relaxed font-normal">
              {aiTeamSummary}
            </p>
          </div>
          
          <div className="grid grid-cols-3 gap-4 mt-6 border-t border-slate-200 dark:border-dark-border pt-4">
            <div className="text-center">
              <span className="text-[10px] text-slate-400 uppercase font-semibold">Lead Time</span>
              <p className="text-lg font-bold text-slate-800 dark:text-white mt-0.5">{averageLeadTimeDays} d</p>
            </div>
            <div className="text-center border-x border-slate-200 dark:border-dark-border">
              <span className="text-[10px] text-slate-400 uppercase font-semibold">Avg Bug Rate</span>
              <p className="text-lg font-bold text-slate-800 dark:text-white mt-0.5">{averageBugRatePercent}%</p>
            </div>
            <div className="text-center">
              <span className="text-[10px] text-slate-400 uppercase font-semibold">FTE Engaged</span>
              <p className="text-lg font-bold text-slate-800 dark:text-white mt-0.5">{developers.length} Devs</p>
            </div>
          </div>
        </div>

      </div>

      {/* Contributor Matrix & Bottlenecks */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        
        {/* Contributors list */}
        <div className="lg:col-span-2 glass-panel rounded-2xl p-6">
          <h3 className="text-sm font-bold text-slate-800 dark:text-white uppercase tracking-wider border-b border-slate-200 dark:border-dark-border pb-3.5 mb-4">
            Contributor Breakdown Matrix
          </h3>
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse text-xs">
              <thead>
                <tr className="border-b border-slate-200 dark:border-dark-border text-slate-400 font-semibold">
                  <th className="py-3 px-2">Developer</th>
                  <th className="py-3 px-2">Role</th>
                  <th className="py-3 px-2 text-center">Health</th>
                  <th className="py-3 px-2 text-center">Cycle Time</th>
                  <th className="py-3 px-2 text-center">Bug Rate</th>
                  <th className="py-3 px-2 text-center">Issues</th>
                  <th className="py-3 px-2 text-center">Actions</th>
                </tr>
              </thead>
              <tbody>
                {developers.map((dev) => (
                  <tr 
                    key={dev.developerId} 
                    className="border-b border-slate-100 dark:border-dark-border/40 hover:bg-slate-100/50 dark:hover:bg-dark-hover/50 transition-colors"
                  >
                    <td className="py-3 px-2 font-semibold text-slate-800 dark:text-slate-200">{dev.name}</td>
                    <td className="py-3 px-2 text-slate-400">{dev.role}</td>
                    <td className="py-3 px-2 text-center">
                      <span className={`px-2 py-0.5 rounded-full border text-[10px] font-bold ${getHealthBg(dev.healthScore)}`}>
                        {dev.healthScore}
                      </span>
                    </td>
                    <td className="py-3 px-2 text-center text-slate-700 dark:text-slate-300 font-medium">{dev.cycleTimeDays} d</td>
                    <td className="py-3 px-2 text-center text-slate-700 dark:text-slate-300 font-medium">{dev.bugRatePercent}%</td>
                    <td className="py-3 px-2 text-center text-slate-700 dark:text-slate-300 font-medium">{dev.completedIssuesCount}</td>
                    <td className="py-3 px-2 text-center">
                      <button
                        onClick={() => navigate(`/dashboard/${dev.developerId}`)}
                        className="p-1 hover:text-indigo-500 rounded-lg hover:bg-indigo-500/10 transition-colors inline-flex items-center"
                        title="View Detailed Dashboard"
                      >
                        <ArrowRight className="w-4 h-4" />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        {/* Bottleneck Alerts */}
        <div className="glass-panel rounded-2xl p-6">
          <div className="flex items-center gap-2 border-b border-slate-200 dark:border-dark-border pb-3.5 mb-4">
            <AlertOctagon className="w-5 h-5 text-rose-500" />
            <h3 className="text-sm font-bold text-slate-800 dark:text-white uppercase tracking-wider">
              Workflow Bottlenecks
            </h3>
          </div>
          <div className="space-y-4 max-h-[300px] overflow-y-auto pr-1">
            {bottlenecks.map((item, idx) => (
              <div 
                key={idx}
                className="flex gap-3 bg-slate-100/50 dark:bg-dark-card/30 rounded-xl p-3 border border-slate-200/50 dark:border-dark-border/50"
              >
                <div className="p-1 rounded bg-rose-500/10 text-rose-500 shrink-0 self-start">
                  <AlertOctagon className="w-4 h-4" />
                </div>
                <p className="text-xs text-slate-600 dark:text-slate-400 font-normal leading-relaxed">
                  {item}
                </p>
              </div>
            ))}
          </div>
        </div>

      </div>

      {/* Double Trend Graph: Bug escape vs Releases */}
      <div className="glass-panel rounded-2xl p-6">
        <div className="flex items-center justify-between border-b border-slate-200 dark:border-dark-border pb-3.5">
          <div className="flex items-center gap-2">
            <BarChart3 className="w-5 h-5 text-indigo-500" />
            <h3 className="text-sm font-bold text-slate-800 dark:text-white uppercase tracking-wider">
              Team Bug escapes vs Production Releases
            </h3>
          </div>
        </div>
        <div className="w-full h-80 mt-6">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={healthTrends} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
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
              <Bar name="Escaped Bugs" dataKey="bugCount" fill="#EF4444" radius={[4, 4, 0, 0]} />
              <Bar name="Deployments" dataKey="deploymentCount" fill="#10B981" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

    </div>
  );
};
