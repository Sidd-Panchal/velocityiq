import React from 'react';
import { motion } from 'framer-motion';
import * as Icons from 'lucide-react';

interface KPICardProps {
  title: string;
  value: string | number;
  unit: string;
  targetText: string;
  status: 'success' | 'warning' | 'danger' | 'info';
  iconName: keyof typeof Icons;
}

export const KPICard: React.FC<KPICardProps> = ({
  title,
  value,
  unit,
  targetText,
  status,
  iconName,
}) => {
  const Icon = Icons[iconName] as React.ComponentType<{ className?: string }>;

  const statusColors = {
    success: {
      text: 'text-emerald-500',
      bg: 'bg-emerald-500/10',
      border: 'border-emerald-500/20',
      glow: 'glow-emerald',
    },
    warning: {
      text: 'text-amber-500',
      bg: 'bg-amber-500/10',
      border: 'border-amber-500/20',
      glow: '',
    },
    danger: {
      text: 'text-rose-500',
      bg: 'bg-rose-500/10',
      border: 'border-rose-500/20',
      glow: '',
    },
    info: {
      text: 'text-blue-500',
      bg: 'bg-blue-500/10',
      border: 'border-blue-500/20',
      glow: 'glow-indigo',
    },
  };

  const currentColors = statusColors[status];

  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.4 }}
      className={`glass-panel rounded-2xl p-6 hover-card-trigger ${currentColors.border}`}
    >
      <div className="flex items-center justify-between">
        <span className="text-sm font-medium text-slate-400 dark:text-slate-400">
          {title}
        </span>
        <div className={`p-2.5 rounded-xl ${currentColors.bg} ${currentColors.text}`}>
          <Icon className="w-5 h-5" />
        </div>
      </div>

      <div className="mt-4 flex items-baseline">
        <span className="text-3xl font-bold font-display tracking-tight text-slate-900 dark:text-white">
          {value}
        </span>
        <span className="ml-1 text-sm font-semibold text-slate-400 dark:text-slate-500">
          {unit}
        </span>
      </div>

      <div className="mt-2 flex items-center gap-1.5">
        <div className={`w-1.5 h-1.5 rounded-full ${currentColors.text} fill-current`} />
        <span className="text-xs text-slate-400 dark:text-slate-400 font-medium">
          {targetText}
        </span>
      </div>
    </motion.div>
  );
};
