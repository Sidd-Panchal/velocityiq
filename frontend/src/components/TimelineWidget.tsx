import React from 'react';
import { TimelineItem } from '../types';
import { Bug, GitMerge, AlertCircle, Clock, CheckCircle2 } from 'lucide-react';

interface TimelineWidgetProps {
  timeline: TimelineItem[];
}

export const TimelineWidget: React.FC<TimelineWidgetProps> = ({ timeline }) => {
  const getEventConfig = (type: string) => {
    switch (type) {
      case 'BUG':
        return {
          icon: Bug,
          color: 'text-rose-500 bg-rose-500/10 border-rose-500/20',
          lineColor: 'bg-rose-500/20',
        };
      case 'SLOW_PR':
        return {
          icon: GitMerge,
          color: 'text-amber-500 bg-amber-500/10 border-amber-500/20',
          lineColor: 'bg-amber-500/20',
        };
      case 'SLOW_ISSUE':
        return {
          icon: Clock,
          color: 'text-blue-500 bg-blue-500/10 border-blue-500/20',
          lineColor: 'bg-blue-500/20',
        };
      default:
        return {
          icon: AlertCircle,
          color: 'text-slate-500 bg-slate-500/10 border-slate-500/20',
          lineColor: 'bg-slate-500/20',
        };
    }
  };

  const formatEventDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  if (!timeline || timeline.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center p-8 text-center">
        <div className="p-3 bg-emerald-500/10 rounded-full text-emerald-500 mb-3">
          <CheckCircle2 className="w-6 h-6" />
        </div>
        <p className="text-sm font-medium text-slate-500 dark:text-slate-400">
          No critical timeline alerts recorded. All systems green!
        </p>
      </div>
    );
  }

  return (
    <div className="flow-root max-h-[420px] overflow-y-auto pr-2">
      <ul className="-mb-8">
        {timeline.map((item, itemIdx) => {
          const config = getEventConfig(item.eventType);
          const Icon = config.icon;
          return (
            <li key={itemIdx}>
              <div className="relative pb-8">
                {itemIdx !== timeline.length - 1 ? (
                  <span
                    className={`absolute top-4 left-4 -ml-px h-full w-0.5 ${config.lineColor}`}
                    aria-hidden="true"
                  />
                ) : null}
                <div className="relative flex space-x-3">
                  <div>
                    <span
                      className={`h-8.5 w-8.5 rounded-full flex items-center justify-center border ${config.color}`}
                    >
                      <Icon className="w-4 h-4" />
                    </span>
                  </div>
                  <div className="flex-1 min-w-0 pt-0.5">
                    <div className="flex items-center justify-between gap-2">
                      <p className="text-sm font-semibold text-slate-800 dark:text-slate-200">
                        {item.title}
                      </p>
                      <span className="text-[10px] font-medium text-slate-400 whitespace-nowrap">
                        {formatEventDate(item.timestamp)}
                      </span>
                    </div>
                    <p className="text-xs text-slate-500 dark:text-slate-400 mt-1 font-normal leading-relaxed">
                      {item.description}
                    </p>
                  </div>
                </div>
              </div>
            </li>
          );
        })}
      </ul>
    </div>
  );
};
