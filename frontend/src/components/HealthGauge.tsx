import React from 'react';
import { motion } from 'framer-motion';

interface HealthGaugeProps {
  score: number;
  label?: string;
  size?: number;
}

export const HealthGauge: React.FC<HealthGaugeProps> = ({
  score,
  label = 'Health Index',
  size = 180,
}) => {
  const radius = size * 0.4;
  const strokeWidth = size * 0.08;
  const circumference = 2 * Math.PI * radius;
  const strokeDashoffset = circumference - (score / 100) * circumference;

  let scoreColor = 'text-emerald-500 stroke-emerald-500';
  let scoreBg = 'stroke-emerald-500/10';
  let labelText = 'Excellent';

  if (score < 60.0) {
    scoreColor = 'text-rose-500 stroke-rose-500';
    scoreBg = 'stroke-rose-500/10';
    labelText = 'Critical';
  } else if (score < 80.0) {
    scoreColor = 'text-amber-500 stroke-amber-500';
    scoreBg = 'stroke-amber-500/10';
    labelText = 'Fair';
  }

  return (
    <div className="flex flex-col items-center justify-center p-4">
      <div className="relative" style={{ width: size, height: size }}>
        {/* SVG Gauge */}
        <svg className="w-full h-full transform -rotate-90" viewBox={`0 0 ${size} ${size}`}>
          {/* Background circle */}
          <circle
            cx={size / 2}
            cy={size / 2}
            r={radius}
            className={`fill-none ${scoreBg}`}
            strokeWidth={strokeWidth}
          />
          {/* Progress circle */}
          <motion.circle
            cx={size / 2}
            cy={size / 2}
            r={radius}
            className={`fill-none transition-all duration-1000 ease-out ${scoreColor}`}
            strokeWidth={strokeWidth}
            strokeDasharray={circumference}
            initial={{ strokeDashoffset: circumference }}
            animate={{ strokeDashoffset }}
            strokeLinecap="round"
          />
        </svg>

        {/* Center label */}
        <div className="absolute inset-0 flex flex-col items-center justify-center">
          <span className="text-4xl font-extrabold font-display tracking-tight text-slate-900 dark:text-white">
            {score}
          </span>
          <span className="text-xs font-bold uppercase tracking-wider text-slate-400 dark:text-slate-500 mt-1">
            / 100
          </span>
        </div>
      </div>
      <div className="mt-4 text-center">
        <h4 className="text-sm font-semibold text-slate-400 dark:text-slate-500 uppercase tracking-wider">
          {label}
        </h4>
        <p className="text-base font-bold text-slate-700 dark:text-slate-300 mt-1">
          Status: <span className={scoreColor.split(' ')[0]}>{labelText}</span>
        </p>
      </div>
    </div>
  );
};
